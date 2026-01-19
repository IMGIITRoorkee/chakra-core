from asyncore import write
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


@app.route("/", methods=["GET"])
def transpiler_view():
    params = {}
    for key in request.args:
        params[key] = urllib.parse.unquote(request.args.get(key))

    if params.get('secret_token', None) != SECRET_FLASK:
        raise "Invalid token"

    # Build optional footer argument
    footer_arg = ""
    footer_param = params.get('footer', '')
    if footer_param:
        footer_arg = f"--footer '{footer_param}'"

    if params.get('write_stdout', "False") == "True":
        _process = subprocess.Popen(f"./chakra-core \
            --write-stdout \
            -i \'{CODEBASE_PATH}{params['input_path']}\' \
            -c \'{params['transpiler_components_path']}\' \
               -m \'{params['menu']}\' --header {params['header']} {footer_arg}",
                                    stdout=subprocess.PIPE, shell=True,
                                    cwd=params['transpiler_path']
                                    )
        stdoutdata, stderrdata = _process.communicate()

        if _process.returncode != 0:
            raise Exception(f"Error in generating html, {stderrdata}")

        return stdoutdata.decode('utf-8')

    else:
        _process = subprocess.Popen(f"./chakra-core \
            -i \'{CODEBASE_PATH}{params['input_path']}\' \
            -o \'{CODEBASE_PATH}{params['output_path']}\' \
            -c \'{params['transpiler_components_path']}\' \
                 -m \'{params['menu']}\' --header {params['header']} {footer_arg}",
                                    stdout=subprocess.PIPE, shell=True,
                                    cwd=params['transpiler_path']
                                    )

        _process.communicate()
        if _process.returncode != 0:
            raise Exception("Error in generating html")
        return "published"
