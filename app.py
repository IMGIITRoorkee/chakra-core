from flask import Flask, request
import hmac
import re
import subprocess
import urllib.parse
import os
import signal
import uuid
from dotenv import load_dotenv

app = Flask(__name__)
load_dotenv()

APP_DIR = os.path.dirname(os.path.abspath(__file__))

SECRET_FLASK = os.environ.get("SECRET_FLASK", None)
CODEBASE_PATH = os.environ.get("CODEBASE_PATH", None)
# Read from server config only; transpiler_path and transpiler_components_path in a request are ignored.
TRANSPILER_PATH = os.environ.get("TRANSPILER_PATH") or os.path.join(
    APP_DIR, "target", "universal", "chakra-core-0.2.0-SNAPSHOT", "bin")
TRANSPILER_COMPONENTS_PATH = os.environ.get("TRANSPILER_COMPONENTS_PATH") or os.path.join(
    APP_DIR, "components.json")
TRANSPILER_TIMEOUT = int(os.environ.get("TRANSPILER_TIMEOUT") or 60)
STDERR_LOG_LIMIT = 8000
TOKEN_HEADER = "X-Transpiler-Token"
WEB_URL_PREFIX = re.compile(r"https?://[^/?#\s]", re.IGNORECASE)


def _safe_path(relative: str, base: str):
    """Return the full absolute path only if it stays within base. Returns None on traversal attempt."""
    if not relative or not base:
        return None
    full = os.path.realpath(os.path.join(base, relative.lstrip('/')))
    base_real = os.path.realpath(base)
    if full != base_real and not full.startswith(base_real + os.sep):
        return None
    return full


def _request_token(params):
    """Return the token from the request headers, else from a POST body (deprecated)."""
    token = request.headers.get(TOKEN_HEADER)
    if token is not None:
        return token
    authorization = request.headers.get("Authorization", "")
    if authorization[:7].lower() == "bearer ":
        return authorization[7:].strip()
    if request.method == "POST" and params.get('secret_token') is not None:
        app.logger.warning(
            "secret_token in the request body is deprecated; send the %s header instead", TOKEN_HEADER)
        return params.get('secret_token')
    return None


def _token_matches(token):
    if not SECRET_FLASK or not isinstance(token, str):
        return False
    return hmac.compare_digest(token.encode("utf-8"), SECRET_FLASK.encode("utf-8"))


def _is_web_url(value):
    """True only for an absolute http or https URL with a host."""
    if not isinstance(value, str) or not WEB_URL_PREFIX.match(value):
        return False
    try:
        return bool(urllib.parse.urlsplit(value).hostname)
    except ValueError:
        return False


def _transpiler_binary():
    return os.path.join(os.path.realpath(TRANSPILER_PATH), "chakra-core")


def _run_transpiler(args):
    """Run the transpiler; return (stdout, None) or (None, error response) with stderr logged under a reference."""
    binary = _transpiler_binary()
    process = subprocess.Popen(
        [binary] + args,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        cwd=os.path.dirname(binary),
        start_new_session=True,
    )
    reference = uuid.uuid4().hex[:12]
    try:
        stdoutdata, stderrdata = process.communicate(timeout=TRANSPILER_TIMEOUT)
    except subprocess.TimeoutExpired:
        # Kill the whole group: the launcher script may have forked the JVM.
        os.killpg(process.pid, signal.SIGKILL)
        _, stderrdata = process.communicate()
        app.logger.error(
            "Transpile %s timed out after %ss: %s",
            reference, TRANSPILER_TIMEOUT, _stderr_tail(stderrdata))
        return None, (f"Transpiler timed out (reference {reference})", 504)

    if process.returncode != 0:
        app.logger.error(
            "Transpile %s exited %s: %s", reference, process.returncode, _stderr_tail(stderrdata))
        return None, (f"Error in generating html (reference {reference})", 500)

    return stdoutdata, None


def _stderr_tail(stderrdata):
    return (stderrdata or b"").decode("utf-8", "replace")[-STDERR_LOG_LIMIT:]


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
        "transpiler": False,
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

    checks["transpiler"] = os.access(_transpiler_binary(), os.X_OK) and os.path.isfile(
        TRANSPILER_COMPONENTS_PATH)
    if not checks["transpiler"]:
        errors.append({
            "code": "TRN",
            "message": "Transpiler binary or components file not found; check TRANSPILER_PATH and TRANSPILER_COMPONENTS_PATH",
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
        # silent: a body that is not JSON means no params (Flask 3 would answer 415), as under Flask-API
        raw_params = request.get_json(silent=True) or {}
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

    if not _token_matches(_request_token(params)):
        raise Exception("Invalid token")

    # Omit --header entirely when empty; scopt would otherwise eat the next token as its value.
    header_args = []
    header_param = params.get('header', '')
    if header_param:
        if not _is_web_url(header_param):
            return "header must be an http or https URL", 400
        header_args = ["--header", header_param]

    footer_args = []
    footer_param = params.get('footer', '')
    if footer_param:
        footer_args = ["--footer", footer_param]

    # Handle write_stdout as either boolean True or string "True"
    write_stdout = params.get('write_stdout', False)

    if write_stdout is True or write_stdout == "True":
        input_full = _safe_path(params.get('input_path', ''), CODEBASE_PATH)
        if not input_full:
            raise Exception("Invalid input_path")

        args = [
            "--write-stdout",
            "-i",
            input_full,
            "-c",
            TRANSPILER_COMPONENTS_PATH,
            "-m",
            params["menu"],
        ] + header_args + footer_args

        stdoutdata, error = _run_transpiler(args)
        if error:
            return error

        return stdoutdata.decode('utf-8')

    else:
        input_full = _safe_path(params.get('input_path', ''), CODEBASE_PATH)
        output_full = _safe_path(params.get('output_path', ''), CODEBASE_PATH)
        if not input_full or not output_full:
            raise Exception("Invalid input_path or output_path")

        args = [
            "-i",
            input_full,
            "-o",
            output_full,
            "-c",
            TRANSPILER_COMPONENTS_PATH,
            "-m",
            params["menu"],
        ] + header_args + footer_args

        _, error = _run_transpiler(args)
        if error:
            return error

        return "published"
