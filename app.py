from flask import Flask, request
from flask_api import FlaskAPI
import subprocess
import urllib.parse
import os
from dotenv import load_dotenv

app = FlaskAPI(__name__)
load_dotenv()

SECRET_FLASK = os.environ.get("SECRET_FLASK", None)
CODEBASE_PATH = os.environ.get("CODEBASE_PATH", None)
TRANSPILER_PATH = os.environ.get("TRANSPILER_PATH", None)
TRANSPILER_BINARY_PATH = os.environ.get("TRANSPILER_BINARY_PATH", None)


@app.route("/health", methods=["GET"], strict_slashes=False)
def health_check():
    # Keep this endpoint unauthenticated for orchestrator/load balancer checks.
    return {"status": "ok", "service": "chakra-core"}, 200


@app.route("/health/ready", methods=["GET"], strict_slashes=False)
def readiness_check():
    # Readiness checks runtime prerequisites required by the transpiler workflow.
    errors = []

    checks = {
        "codebase_path": False,
        "transpiler_path": None,
        "transpiler_binary": False,
    }

    if not CODEBASE_PATH:
        errors.append({"code": "CBS", "message": "CODEBASE_PATH is not set"})
    else:
        checks["codebase_path"] = os.path.isdir(CODEBASE_PATH)
        if not checks["codebase_path"]:
            errors.append({
                "code": "CBD",
                "message": f"CODEBASE_PATH does not exist: {CODEBASE_PATH}",
            })

    if TRANSPILER_PATH:
        checks["transpiler_path"] = os.path.isdir(TRANSPILER_PATH)
        if not checks["transpiler_path"]:
            errors.append({
                "code": "TPD",
                "message": f"TRANSPILER_PATH does not exist: {TRANSPILER_PATH}",
            })

    binary_path = TRANSPILER_BINARY_PATH
    if not binary_path and TRANSPILER_PATH:
        binary_path = os.path.join(TRANSPILER_PATH, "chakra-core")
    if not binary_path:
        # Fallback to local project dir for deployments that place the binary here.
        binary_path = os.path.join(os.path.dirname(__file__), "chakra-core")

    checks["transpiler_binary"] = os.path.isfile(binary_path) and os.access(binary_path, os.X_OK)
    if not checks["transpiler_binary"]:
        errors.append({
            "code": "TBN",
            "message": f"Transpiler binary not found or not executable: {binary_path}",
        })

    if errors:
        return {
            "status": "not_ready",
            "service": "chakra-core",
            "errors": errors,
            "checks": checks,
        }, 503

    return {
        "status": "ok",
        "service": "chakra-core",
        "checks": checks,
    }, 200


@app.route("/", methods=["GET", "POST"], strict_slashes=False)
def transpiler_view():
    # Support both GET (query params) and POST (JSON body) for backward compatibility
    # POST is preferred to avoid URL length limits on production (Nginx ~8KB limit)
    if request.method == "POST":
        raw_params = request.json or {}
        # URL-decode all POST parameters (they may come URL-encoded from the client)
        params = {}
        for key, value in raw_params.items():
            if isinstance(value, str):
                params[key] = urllib.parse.unquote(value)
            else:
                params[key] = value
    else:
        params = {}
        for key in request.args:
            params[key] = urllib.parse.unquote(request.args.get(key))

    if params.get('secret_token', None) != SECRET_FLASK:
        raise Exception("Invalid token")

    # Build optional CLI args safely. If we pass `--header` with an empty value,
    # scopt will consume the *next* token (often `--footer`) as the header value,
    # making footer appear empty in Scala.
    header_args = []
    header_param = params.get('header', '')
    if header_param:
        header_args = ["--header", header_param]

    footer_args = []
    footer_param = params.get('footer', '')
    if footer_param:
        footer_args = ["--footer", footer_param]

    # Handle write_stdout as either boolean True or string "True"
    write_stdout = params.get('write_stdout', False)
    if write_stdout is True or write_stdout == "True":
        cmd = [
            "./chakra-core",
            "--write-stdout",
            "-i",
            f"{CODEBASE_PATH}{params['input_path']}",
            "-c",
            params["transpiler_components_path"],
            "-m",
            params["menu"],
        ] + header_args + footer_args

        _process = subprocess.Popen(
            cmd,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            cwd=params["transpiler_path"],
        )
        stdoutdata, stderrdata = _process.communicate()

        if _process.returncode != 0:
            raise Exception(f"Error in generating html, {stderrdata}")

        return stdoutdata.decode('utf-8')

    else:
        cmd = [
            "./chakra-core",
            "-i",
            f"{CODEBASE_PATH}{params['input_path']}",
            "-o",
            f"{CODEBASE_PATH}{params['output_path']}",
            "-c",
            params["transpiler_components_path"],
            "-m",
            params["menu"],
        ] + header_args + footer_args

        _process = subprocess.Popen(
            cmd,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            cwd=params["transpiler_path"],
        )

        stdoutdata, stderrdata = _process.communicate()

        if _process.returncode != 0:
            raise Exception("Error in generating html")

        return "published"
