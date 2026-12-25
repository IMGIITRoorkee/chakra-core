package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import transpiler.format.specs.{Body, HTML, Head}
import transpiler.format.utils.{JSONConfig, SpecUtils, StringLanguageOutputWriter => ioWriter}
import transplier.format.types.MenuType

class AccessibilityToolbarSpec extends AnyFlatSpec with Matchers {
  JSONConfig.createConfig("components.json")

  "A generated page" should "restore the toolbar once before styles and avoid a conflicting body theme" in {
    ioWriter.clear()
    SpecUtils.reset()
    val page = new HTML(Seq(new Head(Seq.empty, "", "Test"), new Body(Seq.empty, "")), "", "en")
    page.rawType.get.write(page)
    val html = ioWriter.result
    val header = html.indexOf("header.js")
    header should be > html.indexOf("<head")
    header should be < html.indexOf("index.css")
    html.lastIndexOf("header.js") shouldBe header
    html should not include """<body class="light"""
    html should include("color_change.js")
  }

  "The mobile menu" should "expose named native controls with initial selection states" in {
    ioWriter.clear()
    new MenuType(Nil).writeAccessibility()
    val buttons = scala.xml.XML.loadString(ioWriter.result) \\ "button"
    buttons.map(_ \@ "aria-label") shouldBe Seq(
      "Light mode", "Dark mode", "Smaller text", "Default text size", "Larger text"
    )
    buttons.map(_ \@ "aria-pressed") shouldBe Seq("true", "false", "false", "true", "false")
    buttons.forall(_ \@ "type" == "button") shouldBe true
  }
}
