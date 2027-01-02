package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class TypographyHeadingSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  private def render(typographyType: String, attributes: String = ""): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val xml = s"""<TitleBar><TypographyText type="$typographyType"$attributes>Admissions</TypographyText></TitleBar>"""
    val spec = XMLTree.fromString(xml).generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  private def tagOf(html: String): String =
    """<(\w+) class="ui [^"]*(?:heading|text|captions)""".r.findFirstMatchIn(html).get.group(1)

  "TypographyText" should "be an h2 for the section heading styles" in {
    tagOf(render("section-heading")) shouldBe "h2"
    tagOf(render("section-heading-blue")) shouldBe "h2"
    render("section-heading") should include("</h2>")
  }

  it should "be an h3 for the sub heading styles" in {
    tagOf(render("sub-heading")) shouldBe "h3"
    tagOf(render("sub-heading-blue")) shouldBe "h3"
    render("sub-heading") should include("</h3>")
  }

  it should "stay a div for the body text styles" in {
    Seq("intro-text", "intro-text-light", "one-liner-captions").foreach { style =>
      tagOf(render(style)) shouldBe "div"
    }
  }

  it should "keep its classes, id and link on a heading" in {
    val html = render("section-heading", """ id="admissions" link="https://example.org"""")
    html should include("""<h2 class="ui section-heading">""")
    html should include("""<a href="https://example.org" target="_blank" rel="noopener"""")
    render("sub-heading", """ id="admissions"""") should include(
      """<h3 class="ui sub-heading " id="admissions">"""
    )
  }
}
