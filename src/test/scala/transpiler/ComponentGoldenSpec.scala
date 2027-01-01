package transpiler

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Paths}
import java.util.Base64

import scala.io.Source

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.utils.{
  StringLanguageOutputWriter => ioWriter,
  JSONConfig,
  SpecUtils
}

// Locks in the HTML each fixture transpiles to today. Regenerate with sbt -Dgolden.update=true test
class ComponentGoldenSpec extends AnyFlatSpec with Matchers {

  private val goldenDir =
    Paths.get("src/test/resources/component-tests/expected")

  private val update = sys.props.get("golden.update").contains("true")

  // Git may check golden files out with CRLF on Windows; renderer output uses LF.
  private def normalizeLineEndings(value: String): String =
    value.replace("\r\n", "\n").replace("\r", "\n")

  // Menu discards its XML children and renders this payload instead.
  private val menuArg = Base64.getEncoder.encodeToString(
    """[
      {"Institute": {"link": "#", "hidden": "False", "sub_menu": [
        {"Newsroom": {"link": "/institute/pages/newsroom.html"}},
        {"Gallery": {"link": "/institute/pages/Gallery.html"}}
      ]}},
      {"Academics": {"link": "/academics.html", "hidden": "False"}},
      {"Hidden Entry": {"link": "/hidden.html", "hidden": "True"}}
    ]""".getBytes(UTF_8)
  )

  private val fixtures: Seq[(String, String)] = Seq(
    "basic_list" -> "",
    "blue_basic_list" -> "",
    "bulleted_list" -> "",
    "cards" -> "",
    "container" -> "",
    "iconCard" -> "",
    "iframe" -> "",
    "iframe_pdf" -> "",
    "image-accordion" -> "",
    "images" -> "",
    "link" -> "",
    "new_menu" -> menuArg,
    "stats_card" -> ""
  )

  JSONConfig.createConfig("components.json")

  private def transpile(fixture: String, menu: String): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val stream = getClass.getResourceAsStream(s"/component-tests/${fixture}.xml")
    val source = Source.fromInputStream(stream, "UTF-8")
    val xmlString =
      try source.mkString
      finally source.close()
    val spec = XMLTree.fromString(xmlString).generateCompleteSpec(menu)
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  fixtures.foreach { case (fixture, menu) =>
    s"The $fixture fixture" should "transpile to its golden HTML" in {
      val actual = transpile(fixture, menu)
      val golden = goldenDir.resolve(s"${fixture}.html")
      if (update) {
        Files.createDirectories(goldenDir)
        Files.write(golden, normalizeLineEndings(actual).getBytes(UTF_8))
      } else {
        withClue(s"missing golden $golden; ") { Files.exists(golden) shouldBe true }
        normalizeLineEndings(actual) shouldEqual normalizeLineEndings(
          new String(Files.readAllBytes(golden), UTF_8)
        )
      }
    }
  }
}
