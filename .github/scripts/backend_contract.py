#!/usr/bin/env python3
"""Serve app.py over the packaged transpiler and send it the request chakra-backend's generate_html sends.

Usage: backend_contract.py   (run ./pack.sh first; exits 1 unless the response is the golden HTML)
"""

import base64
import glob
import json
import os
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
PORT = 5099
SERVER_URL = 'http://127.0.0.1:%d/' % PORT
SECRET_FLASK = 'contract-test-secret'
CODEBASE_PATH = os.path.join(ROOT, 'src', 'test', 'resources')
INPUT_PATH = 'component-tests/new_menu.xml'
GOLDEN = os.path.join(CODEBASE_PATH, 'component-tests', 'expected', 'new_menu.html')
TRANSPILER_COMPONENTS_PATH = os.path.join(ROOT, 'components.json')
HEADER_URL = 'https://example.org/header.html'  # Header.header_url; the fixture has no <Header>, so it is never fetched
MENU = json.dumps([  # same payload ComponentGoldenSpec renders new_menu.html with
    {'Institute': {'link': '#', 'hidden': 'False', 'sub_menu': [
        {'Newsroom': {'link': '/institute/pages/newsroom.html'}},
        {'Gallery': {'link': '/institute/pages/Gallery.html'}},
    ]}},
    {'Academics': {'link': '/academics.html', 'hidden': 'False'}},
    {'Hidden Entry': {'link': '/hidden.html', 'hidden': 'True'}},
])
FOOTER_CONFIG = {'contact_name': '', 'contact_phone': '+91-1332-285311', 'contact_email': 'registrar@iitr.ac.in'}


def backend_params(transpiler_path):
    # Mirrors generate_html in chakra-backend generator/utils/transpiler.py; keep the two in step.
    base64_json = MENU.encode()
    header_url = HEADER_URL
    footer_config = base64.b64encode(json.dumps(FOOTER_CONFIG).encode()).decode()
    input_path = INPUT_PATH
    output_path = None
    write_stdout = True

    params = {
        'write_stdout': write_stdout,
        'input_path': input_path,
        'output_path': output_path if output_path is not None else '',
        'transpiler_components_path': urllib.parse.quote_plus(TRANSPILER_COMPONENTS_PATH),
        'transpiler_path': urllib.parse.quote_plus(transpiler_path),
        'menu': base64.b64encode(base64_json),
        'header': header_url,
        'footer': footer_config,
        'secret_token': SECRET_FLASK,
    }

    json_params = {}
    for key, value in params.items():
        if isinstance(value, bytes):
            json_params[key] = value.decode('utf-8')
        else:
            json_params[key] = value
    return json_params


def start_server():
    env = dict(os.environ, FLASK_APP='app.py', SECRET_FLASK=SECRET_FLASK, CODEBASE_PATH=CODEBASE_PATH)
    server = subprocess.Popen(
        [sys.executable, '-m', 'flask', 'run', '--port', str(PORT)], cwd=ROOT, env=env)
    for _ in range(60):
        try:
            urllib.request.urlopen(SERVER_URL + 'health')
            return server
        except OSError:
            time.sleep(0.5)
    server.terminate()
    sys.exit('app.py did not answer /health')


def post(params):
    request = urllib.request.Request(
        SERVER_URL, data=json.dumps(params).encode(), headers={'Content-Type': 'application/json'})
    try:
        with urllib.request.urlopen(request, timeout=120) as response:
            return response.status, response.read().decode('utf-8')
    except urllib.error.HTTPError as error:
        return error.code, error.read().decode('utf-8', 'replace')


def main():
    bins = glob.glob(os.path.join(ROOT, 'target', 'universal', 'chakra-core-*', 'bin'))
    if len(bins) != 1:
        sys.exit('expected one packaged transpiler under target/universal, found %r; run ./pack.sh' % bins)

    server = start_server()
    try:
        status, body = post(backend_params(bins[0]))
    finally:
        server.terminate()
        server.wait()

    with open(GOLDEN, encoding='utf-8') as f:
        golden = f.read()
    if status != 200 or body.strip() != golden.strip():
        print('status %d, body:\n%s' % (status, body[:2000]))
        sys.exit('response is not the golden %s' % os.path.relpath(GOLDEN, ROOT))
    print('200 and the golden HTML for %s' % INPUT_PATH)


if __name__ == '__main__':
    main()
