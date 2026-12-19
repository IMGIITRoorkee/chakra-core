package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.utils.HtmlSafe

class HtmlSafeSpec extends AnyFlatSpec with Matchers {

  "HtmlSafe.attr" should "escape the characters that end an attribute or open a tag" in {
    HtmlSafe.attr("\" onmouseover=\"alert(1)") shouldEqual "&quot; onmouseover=&quot;alert(1)"
    HtmlSafe.attr("<script>") shouldEqual "&lt;script&gt;"
    HtmlSafe.attr("R&D") shouldEqual "R&amp;D"
  }

  it should "leave ordinary and Hindi text unchanged" in {
    HtmlSafe.attr("Director's Office") shouldEqual "Director's Office"
    HtmlSafe.attr("भारतीय प्रौद्योगिकी संस्थान रुड़की") shouldEqual "भारतीय प्रौद्योगिकी संस्थान रुड़की"
    HtmlSafe.attr("/institute/pages/newsroom.html") shouldEqual "/institute/pages/newsroom.html"
  }

  "HtmlSafe.safeUrl" should "keep relative links, fragments and the allowed schemes" in {
    Seq(
      "",
      "#",
      "#contact",
      "/institute/pages/newsroom.html",
      "pages/Gallery.html",
      "../academics.html",
      "?tab=2",
      "//cdn.example.org/a.pdf",
      "page.html?time=10:30",
      "https://iitr.ac.in/institute/newsroom.html",
      "HTTP://iitr.ac.in",
      "mailto:registrar@iitr.ac.in",
      "tel:+91-1332-285311"
    ).foreach(url => HtmlSafe.safeUrl(url) shouldEqual url)
  }

  it should "replace script-running and unknown schemes with #" in {
    Seq(
      "javascript:alert(1)",
      "JavaScript:alert(1)",
      "  javascript:alert(1)",
      "\u0001javascript:alert(1)",
      "java\tscript:alert(1)",
      "java\nscript:alert(1)",
      "data:text/html;base64,PHNjcmlwdD4=",
      "vbscript:msgbox(1)",
      "file:///etc/passwd"
    ).foreach(url => HtmlSafe.safeUrl(url) shouldEqual "#")
  }

  "HtmlSafe.urlAttr" should "check the scheme and escape the result" in {
    HtmlSafe.urlAttr("/search?a=1&b=2") shouldEqual "/search?a=1&amp;b=2"
    HtmlSafe.urlAttr("/a\"onclick=\"alert(1)") shouldEqual "/a&quot;onclick=&quot;alert(1)"
    HtmlSafe.urlAttr("javascript:alert(1)") shouldEqual "#"
  }

  "HtmlSafe.scriptUrlAttr" should "keep a URL inside its JavaScript string" in {
    HtmlSafe.scriptUrlAttr("/institute/pages/x.html") shouldEqual "/institute/pages/x.html"
    HtmlSafe.scriptUrlAttr("/x');alert(1);//") shouldEqual "/x\\');alert(1);//"
    HtmlSafe.scriptUrlAttr("/x\\');alert(1);//") shouldEqual "/x\\\\\\');alert(1);//"
    HtmlSafe.scriptUrlAttr("/x\"><img>") shouldEqual "/x\\x22\\x3E\\x3Cimg\\x3E"
    HtmlSafe.scriptUrlAttr("javascript:alert(1)") shouldEqual "#"
  }

  "HtmlSafe.cssKeywordAttr" should "keep a keyword and drop anything that adds CSS" in {
    HtmlSafe.cssKeywordAttr("flex-start") shouldEqual "flex-start"
    HtmlSafe.cssKeywordAttr("") shouldEqual ""
    HtmlSafe.cssKeywordAttr("center;background:url(x)") shouldEqual ""
    HtmlSafe.cssKeywordAttr("center\" onmouseover=\"alert(1)") shouldEqual ""
  }

  "HtmlSafe.classAttr" should "drop empty classes and escape the rest" in {
    HtmlSafe.classAttr(Seq("ui", "", null, "blue")) shouldEqual "ui blue"
    HtmlSafe.classAttr(Seq("ui", "x\" onclick=\"alert(1)")) shouldEqual "ui x&quot; onclick=&quot;alert(1)"
  }
}
