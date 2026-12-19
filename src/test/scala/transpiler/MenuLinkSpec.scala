package transpiler

import java.nio.charset.StandardCharsets.UTF_8
import java.util.Base64

import org.json4s.DefaultFormats
import org.json4s.jackson.Serialization
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class MenuLinkSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  private def renderMenu(links: Seq[String]): String = {
    val items = links.zipWithIndex.map { case (link, i) =>
      Map(s"Item $i" -> Map("link" -> link, "hidden" -> "False"))
    }
    val menu = Base64.getEncoder.encodeToString(
      Serialization.write(items)(DefaultFormats).getBytes(UTF_8)
    )
    ioWriter.clear()
    SpecUtils.reset()
    val spec = XMLTree.fromString("<Menu></Menu>").generateCompleteSpec(menu)
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  private def hrefs(html: String): Seq[String] =
    "href=\"([^\"]*)\"".r.findAllMatchIn(html).map(_.group(1)).toSeq

  "A menu link" should "not carry a script scheme into the navigation" in {
    val html = renderMenu(
      Seq("javascript:alert(1)", " JavaScript:alert(1)", "data:text/html,x", "vbscript:x")
    )
    html.toLowerCase should not include "script:"
    html should not include "data:"
    hrefs(html) shouldEqual Seq("#", "#", "#", "#")
  }

  it should "not break out of the href attribute" in {
    val html = renderMenu(Seq("/a\" onmouseover=\"alert(1)"))
    html should not include "onmouseover=\"alert(1)"
    hrefs(html) shouldEqual Seq("/a&quot; onmouseover=&quot;alert(1)")
  }

  it should "keep relative, fragment, absolute, mailto and tel links as they are" in {
    val links = Seq(
      "#",
      "/institute/pages/newsroom.html",
      "pages/Gallery.html",
      "../academics.html",
      "#contact",
      "https://iitr.ac.in/institute/newsroom.html",
      "mailto:registrar@iitr.ac.in",
      "tel:+91-1332-285311"
    )
    hrefs(renderMenu(links)) shouldEqual links
  }
}
