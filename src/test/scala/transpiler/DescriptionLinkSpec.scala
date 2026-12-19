package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class DescriptionLinkSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  private def render(description: String): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val spec = XMLTree.fromString(s"<FlexBox><Description>$description</Description></FlexBox>").generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  private def link(href: String, text: String): String =
    s"""<span class="ui link inline blue"><a class="link-content" href="$href">$text</a></span>"""

  "A markdown link in a Description" should "not publish a script scheme" in {
    Seq(
      "[click me](javascript:alert(1))",
      "[click me](JaVaScRiPt:alert(1))",
      "[click me]( javascript:alert(1))",
      "[click me](data:text/html;base64,PHNjcmlwdD4=)",
      "[click me](vbscript:msgbox(1))"
    ).foreach { markdown =>
      val html = render(markdown)
      html.toLowerCase should not include "script:"
      html should not include "data:"
      html should include(link("#", "click me"))
    }
  }

  it should "not leave the href attribute" in {
    val html = render("[x](/a&quot; onmouseover=&quot;alert(1))")
    html should not include "onmouseover=\"alert"
    html should include(link("/a&quot; onmouseover=&quot;alert(1", "x"))
  }

  it should "write markup in the link text as text" in {
    render("[&lt;img src=x onerror=alert(1)&gt;](/a)") should include(
      link("/a", "&lt;img src=x onerror=alert(1)&gt;")
    )
  }

  "Ordinary Description markdown" should "render as before" in {
    val html = render(
      "See [News](/institute/pages/newsroom.html), [Search](https://iitr.ac.in/s?a=1&amp;b=2), " +
        "[Mail](mailto:registrar@iitr.ac.in) and [Top](#top). **R&amp;D** and *संस्थान* \\\\ next"
    )
    html should include(link("/institute/pages/newsroom.html", "News"))
    html should include(link("https://iitr.ac.in/s?a=1&amp;b=2", "Search"))
    html should include(link("mailto:registrar@iitr.ac.in", "Mail"))
    html should include(link("#top", "Top"))
    html should include("<strong>R&amp;D</strong>")
    html should include("<em>संस्थान</em>")
    html should include("<br />")
  }
}
