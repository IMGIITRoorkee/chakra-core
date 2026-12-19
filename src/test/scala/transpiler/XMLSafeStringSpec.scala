package transpiler

import scala.xml.XML

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.utils.SpecUtils.getXMLSafeString

class XMLSafeStringSpec extends AnyFlatSpec with Matchers {

  // Parses the escaped value as text and in both kinds of quoted attribute, as the specs that use it do.
  private def roundTrip(value: String): Seq[String] = {
    val safe = getXMLSafeString(value)
    val node = XML.loadString(s"""<a double="$safe" single='$safe'>$safe</a>""")
    Seq(node.text, (node \ "@double").text, (node \ "@single").text)
  }

  "getXMLSafeString" should "escape a quote even when it is followed by word;" in {
    val safe = getXMLSafeString("""x"a; onerror=alert(1) z="""")
    safe should not include "\""
    roundTrip("""x"a; onerror=alert(1) z="""").distinct shouldEqual Seq("""x"a; onerror=alert(1) z="""")
  }

  it should "escape every markup character that is followed by something entity-like" in {
    Seq("<a;", ">a;", "\"a;", "'a;", "<#1;", "'#x41;").foreach { value =>
      getXMLSafeString(value) should not include value.take(1)
      roundTrip(value).distinct shouldEqual Seq(value)
    }
  }

  it should "keep XML entities and numeric references as the characters they stand for" in {
    roundTrip("R&amp;D &lt;b&gt; &quot;q&quot; &apos;a&apos; caf&#233; &#x2013;").distinct shouldEqual
      Seq("R&D <b> \"q\" 'a' café \u2013")
  }

  it should "not break the XML on an HTML-only entity or an invalid character reference" in {
    roundTrip("A&nbsp;B &#0; &#xFFFF;").distinct shouldEqual Seq("A&nbsp;B  ")
  }

  it should "be idempotent" in {
    Seq("a & b", "x\"a; z='", "R&amp;D", "&lt;tag&gt;", "caf&#233;").foreach { value =>
      getXMLSafeString(getXMLSafeString(value)) shouldEqual getXMLSafeString(value)
    }
  }

  it should "leave plain text alone" in {
    getXMLSafeString("Prof. Ä Kumar, IIT Roorkee") shouldEqual "Prof. Ä Kumar, IIT Roorkee"
  }
}
