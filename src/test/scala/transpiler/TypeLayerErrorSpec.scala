package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.{CustomException, XMLTree}
import transpiler.format.specs.{Component, LeafNodeComponent}
import transpiler.format.types._
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class TypeLayerErrorSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  private object Stray extends LeafNodeComponent("") {
    def componentName = "Stray"
    def rawType = None
  }

  private val text = """<TypographyText type="intro-text">t</TypographyText>"""

  private def render(xml: String): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val spec = XMLTree.fromString(xml).generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  private def renderError(xml: String): String =
    (the[CustomException] thrownBy render(xml)).getMessage

  "A positional renderer" should "name the component and the children it needs" in {
    renderError(s"<ContactCard>$text</ContactCard>") shouldEqual
      "<ContactCard> needs at least 8 children, found 1"
    renderError(s"<QuoteCard>$text$text</QuoteCard>") shouldEqual
      "<QuoteCard> needs at least 5 children, found 2"
    renderError(s"<CompleteInfoCard>$text</CompleteInfoCard>") shouldEqual
      "<CompleteInfoCard> needs at least 3 children, found 1"
    renderError(s"<HalfWidthContainer>$text</HalfWidthContainer>") shouldEqual
      "<HalfWidthContainer> needs at least 2 children, found 1"
    renderError("""<MenuItem link="/a.html"/>""") shouldEqual
      "<MenuItem> needs at least 1 child, found 0"
  }

  it should "still render when every child is there" in {
    render(s"<QuoteCard>${text * 5}</QuoteCard>") should include("class=\"quote\"")
  }

  "A MenuItem" should "say what its first child must be" in {
    renderError("""<MenuItem link="/a.html"><Icon data-icon="arrow"/></MenuItem>""") shouldEqual
      "<MenuItem> must start with <TypographyText> or <IconTypography>, found <Icon>"
  }

  "A TabContainer" should "name a child that is not a Tab" in {
    renderError(s"<TabContainer>$text</TabContainer>") shouldEqual
      "<TabContainer> only takes <Tab> children, found <TypographyText>"
  }

  private val renderers: Seq[(String, Component => Unit)] = Seq(
    "HalfWidthContainerType" -> new HalfWidthContainerType(List()).write,
    "FirstContainerType" -> new FirstContainerType(List()).writeHeader,
    "SecondContainerType" -> new SecondContainerType(List()).writeHeader,
    "TabContainerType" -> new TabContainerType(List()).writeBody,
    "NumberedCardType" -> new NumberedCardType(List()).write,
    "SpotlightCardType" -> new SpotlightCardType(List()).writeHeader,
    "ListItemType" -> new ListItemType(List()).writeHeader,
    "NoticeItemType" -> new NoticeItemType(List()).writeHeader,
    "EventItemType" -> new EventItemType(List()).writeHeader,
    "BulletedListType" -> new BulletedListType(List()).writeHeader,
    "HTMLType" -> new HTMLType(List()).writeHeader,
    "MetaType" -> new MetaType(List()).writeHeader,
    "ImageType" -> new ImageType(List()).writeHeader,
    "IconType" -> new IconType(List()).writeHeader,
    "SocialIconType" -> new SocialIconType(List()).writeHeader,
    "TypographyTextType" -> new TypographyTextType(List()).writeHeader,
    "TypographyLinkType" -> new TypographyLinkType(List()).writeHeader,
    "ButtonType" -> new ButtonType(List()).writeHeader,
    "IframeType" -> new IframeType(List()).writeHeader,
    "ProfilePlaceholderType" -> new ProfilePlaceholderType(List()).writeHeader
  )

  renderers.foreach { case (name, write) =>
    s"$name" should "throw a CustomException naming a component it cannot render" in {
      ioWriter.clear()
      val thrown = the[CustomException] thrownBy write(Stray)
      thrown.getMessage should include("<Stray>")
    }
  }
}
