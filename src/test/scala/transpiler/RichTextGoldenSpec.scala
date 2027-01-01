package transpiler

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Paths}
import java.util.Base64

import scala.io.Source

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.specs.dynamicComponents.FacultyProfile
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

// Locks in what pasted rich text from Channel-i renders to. Regenerate with sbt -Dgolden.update=true test
class RichTextGoldenSpec extends AnyFlatSpec with Matchers {

  private val goldenDir = Paths.get("src/test/resources/rich-text-tests/expected")

  private val update = sys.props.get("golden.update").contains("true")

  private val fixtures: Seq[String] = Seq("word_paste")

  JSONConfig.createConfig("components.json")

  // Git may check golden files out with CRLF on Windows; renderer output uses LF.
  private def normalizeLineEndings(value: String): String =
    value.replace("\r\n", "\n").replace("\r", "\n")

  private def read(resource: String): String = {
    val source = Source.fromInputStream(getClass.getResourceAsStream(resource), "UTF-8")
    try source.mkString
    finally source.close()
  }

  // Same path as a Channel-i miscellaneous description on a faculty profile.
  private def render(description: String): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val encoded = Base64.getEncoder.encodeToString(SpecUtils.getXMLSafeString(description).getBytes(UTF_8))
    val spec = XMLTree
      .fromString(s"<FlexBox>${FacultyProfile.getBase64edContent("Publications", encoded)}</FlexBox>")
      .generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  fixtures.foreach { fixture =>
    s"Rich text fixture $fixture" should "render to its golden HTML" in {
      val html = render(read(s"/rich-text-tests/$fixture.html"))
      val golden = goldenDir.resolve(s"$fixture.html")
      if (update) Files.write(golden, normalizeLineEndings(html).getBytes(UTF_8))
      normalizeLineEndings(html) shouldBe normalizeLineEndings(
        new String(Files.readAllBytes(golden), UTF_8)
      )
    }

    it should "show no entity name as text" in {
      val html = render(read(s"/rich-text-tests/$fixture.html"))
      "&amp;[a-zA-Z]+[0-9]*;".r.findFirstIn(html.replace("&amp;lt;", "").replace("&amp;gt;", "")) shouldBe None
    }
  }
}
