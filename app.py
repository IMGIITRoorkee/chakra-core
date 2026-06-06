from flask import Flask, request
from flask_api import FlaskAPI
import hmac
import subprocess
import urllib.parse
import os
from dotenv import load_dotenv

app = FlaskAPI(__name__)
load_dotenv()

SECRET_FLASK = os.environ.get("SECRET_FLASK", None)
CODEBASE_PATH = os.environ.get("CODEBASE_PATH", None)


def _safe_path(relative: str, base: str):
    """Return the full absolute path only if it stays within base. Returns None on traversal attempt."""
    if not relative or not base:
        return None
    full = os.path.realpath(os.path.join(base, relative.lstrip('/')))
    base_real = os.path.realpath(base)
    if full != base_real and not full.startswith(base_real + os.sep):
        return None
    return full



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

    if not SECRET_FLASK or not hmac.compare_digest(params.get('secret_token', ''), SECRET_FLASK):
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
    transpiler_path = params.get("transpiler_path", "")
    if not transpiler_path or not os.path.isdir(transpiler_path):
        raise Exception("Invalid transpiler_path")
    transpiler_path = os.path.realpath(transpiler_path)

    if write_stdout is True or write_stdout == "True":
        input_full = _safe_path(params.get('input_path', ''), CODEBASE_PATH)
        if not input_full:
            raise Exception("Invalid input_path")

        cmd = [
            "./chakra-core",
            "--write-stdout",
            "-i",
            input_full,
            "-c",
            params["transpiler_components_path"],
            "-m",
            params["menu"],
        ] + header_args + footer_args

        _process = subprocess.Popen(
            cmd,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            cwd=transpiler_path,
        )
        stdoutdata, stderrdata = _process.communicate()

        if _process.returncode != 0:
            raise Exception(f"Error in generating html, {stderrdata}")

        return stdoutdata.decode('utf-8')

    else:
        input_full = _safe_path(params.get('input_path', ''), CODEBASE_PATH)
        output_full = _safe_path(params.get('output_path', ''), CODEBASE_PATH)
        if not input_full or not output_full:
            raise Exception("Invalid input_path or output_path")

        cmd = [
            "./chakra-core",
            "-i",
            input_full,
            "-o",
            output_full,
            "-c",
            params["transpiler_components_path"],
            "-m",
            params["menu"],
        ] + header_args + footer_args

        _process = subprocess.Popen(
            cmd,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            cwd=transpiler_path,
        )

        stdoutdata, stderrdata = _process.communicate()

        if _process.returncode != 0:
            raise Exception("Error in generating html")

        return "published"
