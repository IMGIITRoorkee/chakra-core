package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class LinkedComponentSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  // Tags only, without the line breaks and indentation between them.
  private def render(xml: String): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val spec = XMLTree.fromString(xml).generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.indentLevel shouldBe 0
    ioWriter.result.replaceAll("\\s*\\n\\s*", "")
  }

  private val newTab = """target="_blank" rel="noopener""""
  private val caption = """<TypographyText type="one-liner-captions">Text</TypographyText>"""
  private val captionHtml = """<div class="ui one-liner-captions ">Text</div>"""

  private def listItem(link: String) =
    render(s"""<BasicList><ListItem$link>$caption</ListItem></BasicList>""")
  private def noticeItem(link: String, extra: String = "") =
    render(s"""<BlueBasicList><NoticeItem$link>$extra$caption</NoticeItem></BlueBasicList>""")
  private def eventItem(link: String, extra: String = "") =
    render(s"""<BasicList><EventItem$link day="23" month="Sept"><Info>$caption$extra</Info></EventItem></BasicList>""")
  private def profilePlaceholder(link: String, extra: String = "") =
    render(s"""<FlexBox><ProfilePlaceholder$link><Info>$caption$extra</Info></ProfilePlaceholder></FlexBox>""")
  private def spotlightCard(link: String) =
    render(s"""<Slider><SpotlightCard$link caption="Cap"><Image src="/a.png" alt="A"/></SpotlightCard></Slider>""")
  private def typographyText(link: String, style: String = "intro-text") =
    render(s"""<FlexBox><TypographyText type="$style"$link>Text</TypographyText></FlexBox>""")

  private val link = """ link="/a.html?x=1&amp;y=2""""
  private val href = """href="/a.html?x=1&amp;y=2""""

  "ListItem" should "hold a link in the same tab around its content" in {
    listItem(link) should include(
      s"""<div class="listItem"><a $href class="listItem-link">$captionHtml</a></div>"""
    )
  }

  "NoticeItem" should "be a link to a new tab" in {
    noticeItem(link) should include(
      s"""<a $href class="listItem notice-item" $newTab style="display:block;text-decoration:none;color:inherit">$captionHtml</a>"""
    )
  }

  "EventItem" should "be a link to a new tab around its date and info" in {
    val html = eventItem(link)
    html should include(
      s"""<div class="listItem"><a $href class="event-item" $newTab style="text-decoration:none;color:inherit"><div class="date">"""
    )
    html should include(s"""<div class="info">$captionHtml</div></a></div>""")
  }

  "ProfilePlaceholder" should "be a link to a new tab" in {
    profilePlaceholder(link) should include(
      s"""<a $href class="ui profile-placeholder" $newTab style="text-decoration:none;color:inherit"><div class="info">$captionHtml</div></a>"""
    )
  }

  "SpotlightCard" should "be a link in the same tab" in {
    val html = spotlightCard(link)
    html should include(
      s"""<a $href class="ui mini-image-card" style="display:block;text-decoration:none">"""
    )
    html should include("""<div class="caption">Cap</div></a>""")
  }

  "TypographyText" should "be a link to a new tab" in {
    typographyText(link) should include(
      s"""<a $href class="ui intro-text" $newTab style="display:block;text-decoration:none">Text</a>"""
    )
  }

  it should "keep its heading around the link" in {
    val anchor =
      s"""<a $href $newTab style="display:block;text-decoration:none;color:inherit">Text</a>"""
    typographyText(link, "section-heading") should include(
      s"""<h2 class="ui section-heading">$anchor</h2>"""
    )
    typographyText(link, "sub-heading") should include(
      s"""<h3 class="ui sub-heading">$anchor</h3>"""
    )
  }

  "No linked component" should "write an onclick handler, or a link without a URL" in {
    Seq[String => String](
      listItem,
      noticeItem(_),
      eventItem(_),
      profilePlaceholder(_),
      spotlightCard,
      typographyText(_),
      typographyText(_, "section-heading")
    ).foreach { component =>
      component(link) should not include "onclick"
      Seq("", """ link=""""").foreach { noLink =>
        component(noLink) should not include "onclick"
        component(noLink) should not include "<a "
      }
    }
  }

  "A component holding its own link" should "not be wrapped in a second one" in {
    val inner = """<ArrowLink link="/inner.html">More</ArrowLink>"""
    val titleBar = """<TitleBar><TextLink link="/inner.html">More</TextLink></TitleBar>"""
    Seq(
      noticeItem(link, titleBar) -> """<div class="listItem notice-item">""",
      eventItem(link, inner) -> """<div class="event-item">""",
      profilePlaceholder(link, inner) -> """<div class="ui profile-placeholder">"""
    ).foreach { case (html, plain) =>
      html should include(plain)
      html should include("""href="/inner.html"""")
      html should not include href
    }
  }
}
