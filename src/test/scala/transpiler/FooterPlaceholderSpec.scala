package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.types.FooterType.replacePlaceholder

class FooterPlaceholderSpec extends AnyFlatSpec with Matchers {

  private val template =
    """<a class="footer-text" href="tel:{{CONTACT_PHONE|+91-1332-285311}}">{{CONTACT_NAME|Registrar}}</a>"""

  "A footer contact name" should "be written as text, not markup" in {
    val html = replacePlaceholder(template, "CONTACT_NAME", "<img src=x onerror=alert(1)>")
    html should not include "<img"
    html should include(">&lt;img src=x onerror=alert(1)&gt;</a>")
  }

  "A footer contact phone" should "not leave the href attribute" in {
    val html = replacePlaceholder(template, "CONTACT_PHONE", "1\" onmouseover=\"alert(1)")
    html should include("href=\"tel:1&quot; onmouseover=&quot;alert(1)\"")
  }

  it should "keep dollar signs and backslashes literally" in {
    replacePlaceholder(template, "CONTACT_PHONE", "$1 \\ $0") should include("href=\"tel:$1 \\ $0\"")
  }

  "Ordinary footer values" should "render as before" in {
    replacePlaceholder(template, "CONTACT_PHONE", "+91-1332-284000") should include(
      "href=\"tel:+91-1332-284000\""
    )
    replacePlaceholder(template, "CONTACT_NAME", "कुलसचिव कार्यालय") should include(">कुलसचिव कार्यालय</a>")
    replacePlaceholder(template, "CONTACT_NAME", "") should include(">Registrar</a>")
    replacePlaceholder(template, "CONTACT_NAME", "null") should include(">Registrar</a>")
  }

  "An ampersand in a contact name" should "be written as an entity" in {
    replacePlaceholder(template, "CONTACT_NAME", "R&D Cell") should include(">R&amp;D Cell</a>")
  }
}
