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

  it should "keep named entities as characters instead of showing their names" in {
    val html = renderOmniport(
      "<p>Line&nbsp;one &ndash; &ldquo;two&rdquo; caf&eacute; R&amp;D</p><p>&nbsp;</p>"
    )
    html should not include "&amp;nbsp;"
    html should not include "&amp;ndash;"
    html should not include "&amp;ldquo;"
    html should not include "&amp;eacute;"
    html should include("Line\u00a0one \u2013 \u201ctwo\u201d caf\u00e9 R&amp;D")
  }

  it should "keep text that spells out a tag as text" in {
    val html = renderOmniport("<p>Use &amp;lt;script&amp;gt; carefully, 2 &lt; 3</p>")
    html should not include "<script"
    html should include("&lt;script&gt;")
  }

  it should "keep merged cells, table borders and new-tab links" in {
    val html = renderOmniport(
      """<table border="1" cellpadding="5" cellspacing="0" width="100%"><tr><th colspan="2">H</th></tr>""" +
        """<tr><td rowspan="2" width="50%">A</td><td>B</td></tr></table>""" +
        """<a href="https://example.org/paper" target="_blank">Paper</a>"""
    )
    html should include("""colspan="2"""")
    html should include("""rowspan="2"""")
    html should include("""border="1"""")
    html should include("""cellpadding="5"""")
    html should include("""target="_blank"""")
    html should include("noopener")
  }

  it should "refuse table and link attribute values that are not plain layout" in {
    val html = renderOmniport(
      """<table border="1 onmouseover=alert(1)"><tr><td colspan="javascript:alert(1)">A</td></tr></table>""" +
        """<a href="https://example.org" target="evil">x</a>"""
    )
    html should not include "alert(1)"
    html should not include "onmouseover"
    html should not include "target=\"evil\""
  }
}
