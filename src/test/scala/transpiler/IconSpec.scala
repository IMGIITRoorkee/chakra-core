package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class IconSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  private def render(xml: String): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val spec = XMLTree.fromString(xml).generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  private def iconCard(icon: String): String =
    render(s"""<IconCard>$icon<TypographyText type="intro-text">Email</TypographyText></IconCard>""")

  "An Icon" should "be marked decorative with an empty alt when the XML gives none" in {
    iconCard("""<Icon data-icon="email" data-icon-size="2rem"/>""") should include(
      """<img data-icon="email" height="2rem" width="2rem" alt="" class="ui icon" >"""
    )
  }

  it should "carry the alt text the XML gives" in {
    iconCard("""<Icon data-icon="email" alt="Email the department"/>""") should include(
      """alt="Email the department""""
    )
  }

  it should "escape markup in the alt text" in {
    val html = iconCard("""<Icon data-icon="email" alt="&quot; onerror=&quot;x &lt;b&gt;"/>""")
    html should include("""alt="&quot; onerror=&quot;x &lt;b&gt;"""")
    html should not include "onerror=\""
  }

  it should "not close the void img element" in {
    iconCard("""<Icon data-icon="email"/>""") should not include "</img>"
  }
}
