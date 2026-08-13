package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class MainSpec extends AnyFlatSpec with Matchers {

  // scopt prints usage to stderr on a parse failure.
  private def parse(args: String*): Option[Main.ExecConfig] =
    Console.withErr(new java.io.ByteArrayOutputStream) {
      Main.parseCommandLine(args.toArray)
    }

  "parseCommandLine" should "parse the required flags plus an outfile" in {
    parse("-i", "a.xml", "-c", "components.json", "-m", "bWVudQ==", "-o", "a.html") shouldEqual
      Some(
        Main.ExecConfig(
          xmlFilename = "a.xml",
          outFilename = "a.html",
          configFile = "components.json",
          menu = "bWVudQ=="
        )
      )
  }

  it should "parse the optional header and footer flags" in {
    parse(
      "-i",
      "a.xml",
      "-c",
      "components.json",
      "-m",
      "bWVudQ==",
      "--write-stdout",
      "-h",
      "https://example.org/header",
      "-f",
      "Zm9vdGVy"
    ) shouldEqual Some(
      Main.ExecConfig(
        xmlFilename = "a.xml",
        configFile = "components.json",
        writeToStdout = true,
        menu = "bWVudQ==",
        header = "https://example.org/header",
        footer = "Zm9vdGVy"
      )
    )
  }

  it should "reject a command line that omits a required flag" in {
    parse("-c", "components.json", "-m", "bWVudQ==", "-o", "a.html") shouldEqual None
  }

  it should "reject an outfile combined with write-stdout" in {
    parse(
      "-i",
      "a.xml",
      "-c",
      "components.json",
      "-m",
      "bWVudQ==",
      "-o",
      "a.html",
      "--write-stdout"
    ) shouldEqual None
  }

  it should "reject a command line with neither outfile nor write-stdout" in {
    parse("-i", "a.xml", "-c", "components.json", "-m", "bWVudQ==") shouldEqual None
  }
}
