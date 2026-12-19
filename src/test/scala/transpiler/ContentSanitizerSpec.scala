package transpiler

import java.nio.charset.StandardCharsets.UTF_8
import java.util.Base64

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.specs.dynamicComponents.FacultyProfile
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class ContentSanitizerSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  // Same path as a Channel-i miscellaneous description on a faculty profile.
  private def renderOmniport(description: String): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val encoded = Base64.getEncoder.encodeToString(SpecUtils.getXMLSafeString(description).getBytes(UTF_8))
    val spec = XMLTree
      .fromString(s"<FlexBox>${FacultyProfile.getBase64edContent("Patents", encoded)}</FlexBox>")
      .generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  "Rich text from Channel-i" should "lose scripts, event handlers and script links" in {
    val html = renderOmniport(
      """<p>Patent<script>alert(1)</script></p><img src="x.png" onerror="alert(1)">""" +
        """<a href="javascript:alert(1)">bad</a><iframe src="https://example.org"></iframe>""" +
        """<p onclick="alert(1)" style="color:red;background:url(javascript:alert(1))">x</p><svg onload="alert(1)"></svg>"""
    )
    html should not include "<script"
    html should not include "alert(1)"
    html should not include "<iframe"
    html should not include "<svg"
    html.toLowerCase should not include "javascript:"
  }

  it should "keep its formatting, lists, tables and safe links" in {
    val html = renderOmniport(
      "<p>Granted <b>2</b> patents, <i>R&amp;D</i> and <u>जल संसाधन</u>.</p>" +
        "<ul><li>One</li><li>Two</li></ul><table><tbody><tr><td>Cell</td></tr></tbody></table>" +
        """<a href="https://patents.google.com/patent/IN123">IN123</a><br>"""
    )
    html should include("<p>Granted <b>2</b> patents, <i>R&amp;D</i> and <u>जल संसाधन</u>.</p>")
    html should include("<ul><li>One</li><li>Two</li></ul>")
    html should include("<td>Cell</td>")
    html should include("""<a href="https://patents.google.com/patent/IN123" rel="nofollow">IN123</a>""")
    html should include("<br />")
  }
}
