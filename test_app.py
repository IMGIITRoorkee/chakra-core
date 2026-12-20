import os
import re
import stat
import tempfile
import time
import unittest
from unittest import mock

import app as shim

TOKEN = "test-secret"
STUB_HTML = "<html><body>stub</body></html>"
# Prints known HTML, then one argv entry per line so tests can assert the exact command.
STUB_SCRIPT = "#!/bin/sh\nprintf '%s\\n' '" + STUB_HTML + "' \"$@\"\n"


class AppTestCase(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.codebase = os.path.join(self.tmp.name, "codebase")
        self.transpiler = os.path.join(self.tmp.name, "transpiler")
        os.makedirs(self.codebase)
        os.makedirs(self.transpiler)
        self.write_stub(self.transpiler, STUB_SCRIPT)
        self.components = os.path.join(self.tmp.name, "components.json")
        with open(self.components, "w") as f:
            f.write("{}")

        for name, value in (
            ("SECRET_FLASK", TOKEN),
            ("CODEBASE_PATH", self.codebase),
            ("TRANSPILER_PATH", self.transpiler),
            ("TRANSPILER_COMPONENTS_PATH", self.components),
        ):
            patcher = mock.patch.object(shim, name, value, create=True)
            patcher.start()
            self.addCleanup(patcher.stop)

        shim.app.config["TESTING"] = True
        self.client = shim.app.test_client()

    def write_stub(self, directory, script):
        stub = os.path.join(directory, "chakra-core")
        with open(stub, "w") as f:
            f.write(script)
        os.chmod(stub, os.stat(stub).st_mode | stat.S_IXUSR)

    def params(self, **overrides):
        params = {
            "secret_token": TOKEN,
            "write_stdout": True,
            "input_path": "XML/index.xml",
            "output_path": "",
            "transpiler_components_path": "components.json",
            "transpiler_path": "/srv/chakra-core/bin",
            "menu": "bWVudQ==",
            "header": "aGVhZGVy",
            "footer": "Zm9vdGVy",
        }
        params.update(overrides)
        return params

    def post(self, **overrides):
        return self.client.post("/", json=self.params(**overrides))

    def stub_argv(self, response):
        self.assertEqual(response.status_code, 200)
        lines = response.get_data(as_text=True).splitlines()
        self.assertEqual(lines[0], STUB_HTML)
        return lines[1:]


class HealthTest(AppTestCase):
    def test_health_is_unauthenticated(self):
        response = self.client.get("/health")
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.get_json()["status"], "ok")

    def test_ready_when_codebase_exists(self):
        response = self.client.get("/health/ready")
        self.assertEqual(response.status_code, 200)
        self.assertTrue(response.get_json()["checks"]["codebase_path"])

    def test_not_ready_when_codebase_missing(self):
        with mock.patch.object(shim, "CODEBASE_PATH", os.path.join(self.tmp.name, "absent")):
            response = self.client.get("/health/ready")
        self.assertEqual(response.status_code, 503)
        self.assertEqual(response.get_json()["errors"][0]["code"], "CBD")

    def test_not_ready_when_transpiler_missing(self):
        with mock.patch.object(shim, "TRANSPILER_PATH", os.path.join(self.tmp.name, "absent")):
            response = self.client.get("/health/ready")
        self.assertEqual(response.status_code, 503)
        self.assertFalse(response.get_json()["checks"]["transpiler"])
        self.assertEqual(response.get_json()["errors"][0]["code"], "TRN")

    def test_not_ready_when_codebase_unset(self):
        with mock.patch.object(shim, "CODEBASE_PATH", None):
            response = self.client.get("/health/ready")
        self.assertEqual(response.status_code, 503)
        self.assertEqual(response.get_json()["errors"][0]["code"], "CBS")


class TokenTest(AppTestCase):
    def test_wrong_token_rejected(self):
        with self.assertRaisesRegex(Exception, "Invalid token"):
            self.post(secret_token="wrong")

    def test_missing_token_rejected(self):
        params = self.params()
        del params["secret_token"]
        with self.assertRaisesRegex(Exception, "Invalid token"):
            self.client.post("/", json=params)

    def test_unset_server_secret_rejects_empty_token(self):
        with mock.patch.object(shim, "SECRET_FLASK", None):
            with self.assertRaisesRegex(Exception, "Invalid token"):
                self.post(secret_token="")

    def test_wrong_token_rejected_over_get(self):
        with self.assertRaisesRegex(Exception, "Invalid token"):
            self.client.get("/", query_string=self.params(secret_token="wrong"))

    def test_non_json_post_has_no_token(self):
        # A body that is not JSON carries no params, so it fails the token check rather than answering 415
        with self.assertRaisesRegex(Exception, "Invalid token"):
            self.client.post("/", data="secret_token=" + TOKEN, content_type="text/plain")


class PathValidationTest(AppTestCase):
    def test_input_path_traversal_rejected(self):
        with self.assertRaisesRegex(Exception, "Invalid input_path"):
            self.post(input_path="../../etc/passwd")

    def test_output_path_traversal_rejected(self):
        with self.assertRaisesRegex(Exception, "Invalid input_path or output_path"):
            self.post(write_stdout=False, output_path="../outside.html")

    def test_request_transpiler_path_is_ignored(self):
        other = os.path.join(self.tmp.name, "other")
        os.makedirs(other)
        self.write_stub(other, "#!/bin/sh\necho other\n")
        self.stub_argv(self.post(transpiler_path=other))

    def test_request_components_path_is_ignored(self):
        argv = self.stub_argv(self.post(transpiler_components_path="/etc/hostname"))
        self.assertEqual(argv[argv.index("-c") + 1], self.components)


class TranspileTest(AppTestCase):
    def test_write_stdout_returns_transpiler_html(self):
        argv = self.stub_argv(self.post())
        self.assertEqual(argv, [
            "--write-stdout",
            "-i", os.path.join(os.path.realpath(self.codebase), "XML/index.xml"),
            "-c", self.components,
            "-m", "bWVudQ==",
            "--header", "aGVhZGVy",
            "--footer", "Zm9vdGVy",
        ])

    def test_url_encoded_params_are_decoded(self):
        argv = self.stub_argv(self.post(header="https%3A%2F%2Fexample.org%2Fheader"))
        self.assertEqual(argv[argv.index("--header") + 1], "https://example.org/header")

    def test_string_true_write_stdout(self):
        self.stub_argv(self.post(write_stdout="True"))

    def test_empty_header_and_footer_omitted(self):
        argv = self.stub_argv(self.post(header="", footer=""))
        self.assertNotIn("--header", argv)
        self.assertNotIn("--footer", argv)
        self.assertEqual(argv[-2:], ["-m", "bWVudQ=="])

    def test_publish_mode_writes_to_output_path(self):
        response = self.post(write_stdout=False, output_path="HTML/index.html")
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.get_data(as_text=True), "published")


class TranspilerFailureTest(AppTestCase):
    def assert_logged_failure(self, **overrides):
        self.write_stub(self.transpiler, "#!/bin/sh\necho boom-stderr >&2\nexit 1\n")
        with self.assertLogs(shim.app.logger, "ERROR") as logs:
            response = self.post(**overrides)
        self.assertEqual(response.status_code, 500)
        body = response.get_data(as_text=True)
        self.assertNotIn("boom-stderr", body)
        reference = re.search(r"reference ([0-9a-f]{12})", body).group(1)
        self.assertIn(reference, logs.output[0])
        self.assertIn("boom-stderr", logs.output[0])

    def test_preview_failure_logs_stderr_under_a_reference(self):
        self.assert_logged_failure()

    def test_publish_failure_logs_stderr_under_a_reference(self):
        self.assert_logged_failure(write_stdout=False, output_path="HTML/index.html")

    @unittest.skipUnless(os.path.isdir("/proc/self"), "needs /proc to see the child")
    def test_hung_transpiler_is_killed_with_a_504(self):
        pidfile = os.path.join(self.tmp.name, "child.pid")
        # The sleep runs as a grandchild, as a JVM forked by a launcher script would.
        self.write_stub(self.transpiler, "#!/bin/sh\nsleep 30 &\necho $! > %s\nwait\n" % pidfile)
        started = time.monotonic()
        with mock.patch.object(shim, "TRANSPILER_TIMEOUT", 1, create=True):
            with self.assertLogs(shim.app.logger, "ERROR"):
                response = self.post()
        self.assertLess(time.monotonic() - started, 10)
        self.assertEqual(response.status_code, 504)
        self.assertRegex(response.get_data(as_text=True), r"reference [0-9a-f]{12}")
        with open(pidfile) as f:
            pid = int(f.read())
        # SIGKILL is not instant: the child can still be exiting when the response returns.
        deadline = time.monotonic() + 5
        while running(pid) and time.monotonic() < deadline:
            time.sleep(0.05)
        self.assertFalse(running(pid))


def running(pid):
    # A killed child whose parent is gone may linger as a zombie until init reaps it.
    try:
        with open("/proc/%d/stat" % pid) as f:
            return f.read().rsplit(")", 1)[1].split()[0] != "Z"
    except FileNotFoundError:
        return False


if __name__ == "__main__":
    unittest.main()
