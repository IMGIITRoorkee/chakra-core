from asyncore import write
from flask import Flask, request
from flask_api import FlaskAPI
import subprocess
import urllib.parse
import os
import sys
from dotenv import load_dotenv

app = FlaskAPI(__name__)
load_dotenv()

SECRET_FLASK = os.environ.get("SECRET_FLASK", None)
CODEBASE_PATH = os.environ.get("CODEBASE_PATH", None)


def log_debug(msg):
    """Log to stderr so it doesn't interfere with HTML output"""
    print(f"[FLASK DEBUG] {msg}", file=sys.stderr, flush=True)


@app.route("/", methods=["GET", "POST"], strict_slashes=False)
def transpiler_view():
    log_debug(f"=== Incoming Request ===")
    log_debug(f"Method: {request.method}")
    log_debug(f"URL length: {len(request.url)}")
    log_debug(f"Content-Type: {request.content_type}")
    
    # Support both GET (query params) and POST (JSON body) for backward compatibility
    # POST is preferred to avoid URL length limits on production (Nginx ~8KB limit)
    if request.method == "POST":
        raw_params = request.json or {}
        log_debug(f"Using POST JSON body, keys: {list(raw_params.keys())}")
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
        log_debug(f"Using GET query params, keys: {list(params.keys())}")
        log_debug(f"Query string length: {len(request.query_string)}")
    
    # Log all received parameters (except secrets)
    for key, value in params.items():
        if key == 'secret_token':
            log_debug(f"  {key}: **** (hidden)")
        elif key == 'menu':
            log_debug(f"  {key}: {len(str(value))} chars (base64)")
        elif key == 'footer':
            log_debug(f"  {key}: '{value[:50]}...' (length={len(str(value))})" if value else f"  {key}: EMPTY!")
        elif key == 'header':
            log_debug(f"  {key}: '{value}' (length={len(str(value)) if value else 0})")
        else:
            val_str = str(value)
            if len(val_str) > 100:
                log_debug(f"  {key}: {val_str[:100]}... (truncated)")
            else:
                log_debug(f"  {key}: {val_str}")
    
    # Critical check: is footer present?
    if 'footer' not in params or not params.get('footer'):
        log_debug(f"⚠️  WARNING: 'footer' param is MISSING or EMPTY!")
    else:
        log_debug(f"✓ footer param present, length={len(params.get('footer', ''))}")

    if params.get('secret_token', None) != SECRET_FLASK:
        log_debug(f"ERROR: Invalid token")
        raise Exception("Invalid token")

    # Build optional CLI args safely. If we pass `--header` with an empty value,
    # scopt will consume the *next* token (often `--footer`) as the header value,
    # making footer appear empty in Scala.
    header_args = []
    header_param = params.get('header', '')
    if header_param:
        header_args = ["--header", header_param]
        log_debug(f"Including --header arg: {header_param}")
    else:
        log_debug(f"Skipping --header (empty)")

    footer_args = []
    footer_param = params.get('footer', '')
    if footer_param:
        footer_args = ["--footer", footer_param]
        log_debug(f"Including --footer arg: length={len(footer_param)}")
    else:
        log_debug(f"⚠️  Skipping --footer (EMPTY - this is the bug!)")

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

        log_debug(f"=== Executing Command ===")
        log_debug(f"CWD: {params['transpiler_path']}")
        log_debug(f"Command args count: {len(cmd)}")
        # Log command without menu (too long)
        cmd_display = [c if c != params["menu"] else f"<menu:{len(params['menu'])}chars>" for c in cmd]
        log_debug(f"Command: {' '.join(cmd_display)}")
        
        _process = subprocess.Popen(
            cmd,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            cwd=params["transpiler_path"],
        )
        stdoutdata, stderrdata = _process.communicate()

        if stderrdata:
            log_debug(f"STDERR from chakra-core: {stderrdata.decode('utf-8', errors='replace')}")

        if _process.returncode != 0:
            log_debug(f"ERROR: chakra-core returned {_process.returncode}")
            raise Exception(f"Error in generating html, {stderrdata}")

        log_debug(f"SUCCESS: Generated {len(stdoutdata)} bytes of HTML")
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

        log_debug(f"=== Executing Command (file output) ===")
        log_debug(f"CWD: {params['transpiler_path']}")
        log_debug(f"Command args count: {len(cmd)}")
        
        _process = subprocess.Popen(
            cmd,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            cwd=params["transpiler_path"],
        )

        stdoutdata, stderrdata = _process.communicate()
        
        if stderrdata:
            log_debug(f"STDERR from chakra-core: {stderrdata.decode('utf-8', errors='replace')}")
            
        if _process.returncode != 0:
            log_debug(f"ERROR: chakra-core returned {_process.returncode}")
            raise Exception("Error in generating html")
        
        log_debug(f"SUCCESS: Published to file")
        return "published"
