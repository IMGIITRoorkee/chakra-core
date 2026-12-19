import os
import stat
import tempfile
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
        stub = os.path.join(self.transpiler, "chakra-core")
        with open(stub, "w") as f:
            f.write(STUB_SCRIPT)
        os.chmod(stub, os.stat(stub).st_mode | stat.S_IXUSR)

        for name, value in (("SECRET_FLASK", TOKEN), ("CODEBASE_PATH", self.codebase)):
            patcher = mock.patch.object(shim, name, value)
            patcher.start()
            self.addCleanup(patcher.stop)

        shim.app.config["TESTING"] = True
        self.client = shim.app.test_client()

    def params(self, **overrides):
        params = {
            "secret_token": TOKEN,
            "write_stdout": True,
            "input_path": "XML/index.xml",
            "output_path": "",
            "transpiler_components_path": "components.json",
            "transpiler_path": self.transpiler,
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

    def test_missing_transpiler_path_rejected(self):
        with self.assertRaisesRegex(Exception, "Invalid transpiler_path"):
            self.post(transpiler_path=os.path.join(self.tmp.name, "absent"))

    def test_empty_transpiler_path_rejected(self):
        with self.assertRaisesRegex(Exception, "Invalid transpiler_path"):
            self.post(transpiler_path="")


class TranspileTest(AppTestCase):
    def test_write_stdout_returns_transpiler_html(self):
        argv = self.stub_argv(self.post())
        self.assertEqual(argv, [
            "--write-stdout",
            "-i", os.path.join(os.path.realpath(self.codebase), "XML/index.xml"),
            "-c", "components.json",
            "-m", "bWVudQ==",
            "--header", "aGVhZGVy",
            "--footer", "Zm9vdGVy",
        ])

    def test_url_encoded_params_are_decoded(self):
        argv = self.stub_argv(self.post(transpiler_components_path="dir%2Fcomponents.json"))
        self.assertEqual(argv[argv.index("-c") + 1], "dir/components.json")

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

    def test_transpiler_failure_raises(self):
        with open(os.path.join(self.transpiler, "chakra-core"), "w") as f:
            f.write("#!/bin/sh\necho boom >&2\nexit 1\n")
        with self.assertRaisesRegex(Exception, "Error in generating html"):
            self.post()


if __name__ == "__main__":
    unittest.main()
