package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class AttributeEscapingSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  private def render(xml: String): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val spec = XMLTree.fromString(xml).generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  private val breakout = "&quot;&gt;&lt;script&gt;alert(1)&lt;/script&gt;"

  "Meta and title attributes" should "stay inside the head element" in {
    val html = render(
      s"""<HTML lang="en$breakout"><Head title="Home&lt;/title&gt;&lt;script&gt;alert(1)&lt;/script&gt;">
         |<Meta name="description" content="x$breakout"/></Head><Body/></HTML>""".stripMargin
    )
    html should not include "<script>alert(1)"
    html should include("content=\"x&quot;&gt;&lt;script&gt;alert(1)&lt;/script&gt;\"")
    html should include("lang=\"en&quot;&gt;&lt;script&gt;")
    html should include("<title>Home&lt;/title&gt;&lt;script&gt;alert(1)&lt;/script&gt;</title>")
  }

  "Image and Iframe attributes" should "be escaped" in {
    val html = render(
      s"""<FlexBox><Image src="/a.png" alt="x&quot; onerror=&quot;alert(1)" contentLink="javascript:alert(1)"/>
         |<Iframe src="javascript:alert(1)" height="1&quot; onload=&quot;alert(1)" title="t$breakout"/></FlexBox>""".stripMargin
    )
    html should not include "onerror=\"alert(1)"
    html should not include "onload=\"alert(1)"
    html should not include "javascript:"
    html should include("alt=\"x&quot; onerror=&quot;alert(1)\"")
    html should include("contentLink=\"#\"")
    html should include("src=\"#\"")
  }

  "A style attribute" should "only take a CSS keyword" in {
    val html = render(
      """<HalfWidthContainer>
        |<FirstContainer vertical-alignment="center;background:url(https://example.org/x.png)"/>
        |<SecondContainer vertical-alignment="flex-end"/>
        |</HalfWidthContainer>""".stripMargin
    )
    html should not include "background:url"
    html should include("style=\"justify-content:;\"")
    html should include("style=\"justify-content:flex-end;\"")
  }

  "A class attribute built from page XML" should "not let a value close it" in {
    val html = render(
      """<FullWidthContainer background-color="blue&quot; onmouseover=&quot;alert(1)"/>"""
    )
    html should not include "onmouseover=\"alert(1)"
    html should include("blue&quot; onmouseover=&quot;alert(1)")
  }

  "Link attributes" should "reject script schemes and escape the rest" in {
    val html = render(
      """<FlexBox>
        |<TypographyLink type="inactive-section-link" href="javascript:alert(1)">a</TypographyLink>
        |<TypographyLink type="inactive-section-link" href="/x&quot; onclick=&quot;alert(1)">b</TypographyLink>
        |<TextLink link="JavaScript:alert(1)">c</TextLink>
        |<Button link="data:text/html,x">d</Button>
        |<TextLink link="https://iitr.ac.in/search?a=1&amp;b=2">e</TextLink>
        |</FlexBox>""".stripMargin
    )
    html.toLowerCase should not include "javascript:"
    html should not include "data:"
    html should not include "onclick=\"alert(1)"
    html should include("href=\"/x&quot; onclick=&quot;alert(1)\"")
    html should include("href=\"https://iitr.ac.in/search?a=1&amp;b=2\"")
  }

  "A linked component" should "reject script schemes and escape the rest" in {
    val html = render(
      """<FlexBox>
        |<TypographyText type="intro-text" link="/x&quot; onclick=&quot;alert(1)">a</TypographyText>
        |<TypographyText type="intro-text" link="javascript:alert(1)">b</TypographyText>
        |</FlexBox>""".stripMargin
    )
    html should include("href=\"/x&quot; onclick=&quot;alert(1)\"")
    html should include("href=\"#\"")
    html should not include "javascript:"
    html should not include "onclick=\""
  }

  "Ordinary attributes" should "render as before" in {
    val html = render(
      """<FlexBox>
        |<TextLink link="/institute/pages/newsroom.html">News</TextLink>
        |<TextLink link="#">Top</TextLink>
        |<TextLink link="mailto:registrar@iitr.ac.in">Mail</TextLink>
        |<Image src="/a.png" alt="भारतीय प्रौद्योगिकी संस्थान रुड़की"/>
        |<TypographyText type="intro-text" id="about-us" link="pages/about.html">About</TypographyText>
        |</FlexBox>""".stripMargin
    )
    html should include("href=\"/institute/pages/newsroom.html\"")
    html should include("href=\"#\"")
    html should include("href=\"mailto:registrar@iitr.ac.in\"")
    html should include("alt=\"भारतीय प्रौद्योगिकी संस्थान रुड़की\"")
    html should include("<a href=\"pages/about.html\" class=\"ui intro-text\"")
  }
}
