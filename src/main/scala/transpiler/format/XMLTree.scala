package transpiler.format

import transpiler.format.specs._
import transpiler.format.specs.dynamicComponents._

import transpiler.format.utils.{SpecUtils => utils, JSONConfig}
import transpiler.format.specs.dynamicComponents._

final case class CustomException(
    private val message: String = "",
    private val cause: Throwable = None.orNull,
    location: Option[PageLocation] = None
) extends Exception(message, cause) {

  def oneLine: String =
    PageLocation.singleLine(location.fold(message)(place => s"$place: $message"))
}

object CustomException {

  /* Adds the location to an error from body. The innermost component is kept, except when it is in
  XML that a component such as FacultyList builds itself: the editor only sees that component. */
  def locate[T](location: Option[PageLocation])(body: => T): T =
    try body
    catch {
      case error: CustomException
          if location.exists(place => !error.location.exists(_.root eq place.root)) =>
        val located = error.copy(location = location)
        located.setStackTrace(error.getStackTrace)
        throw located
    }
}

case class XMLTree(rootDocumentNode: xml.Node, numComponents: Int) {

  /*
  This method takes a node of the tree and performs Bottom-up parsing on it to
  generate the XML Tree.
   */
  def generateComponentSpec(
      xmlNode: xml.Node,
      menu: String = "",
      header: String = "",
      footer: String = "",
      parent: Option[PageLocation] = None
  ): Component = {

    val location = Some(parent.fold(new PageLocation(xmlNode))(_.child(xmlNode)))
    var children: Seq[Component] = Seq()
    var innerText: String = ""
    xmlNode.child.foreach { child =>
      {
        if (child.label == "#PCDATA") {
          innerText = child.toString()
        } else {
          children =
            children :+ generateComponentSpec(child, menu, header, footer, location)
        }

      }
    }
    val parts = XMLTree.Parts(xmlNode, children, innerText, menu, header, footer)
    var component: Component = CustomException.locate(location)(
      XMLTree.parsers.get(xmlNode.label) match {
        case Some(parse) => parse(parts)
        case None =>
          throw CustomException(
            s"Component Not implemented in the transpiler! ${xmlNode.label}"
          )
      }
    ).locatedAt(location)
    // Check the XML children even when a parser replaces or discards them.
    children.foreach { child =>
      if (!component.isChildValid(child)) reportInvalidChild(component, child)
    }
    // We append js files to the start of the set, because fixed JS Files (color change)
    // etc have to be added last
    utils.js ++= JSONConfig.getJsFiles(component.componentName)
    component

  }

  private def reportInvalidChild(parent: Component, child: Component): Unit = {
    val path = child.location.map(_.path).getOrElse(child.componentName)
    val allowed = parent.validChildren.mkString(", ")
    Console.err.println(
      s"Warning: $path: <${child.componentName}> is not allowed in <${parent.componentName}>. " +
        s"Allowed children: ${if (allowed.isEmpty) "none" else allowed}"
    )
  }

  def generateCompleteSpec(
      menu: String = "",
      header: String = "",
      footer: String = ""
  ): ParentNodeComponent = {
    generateComponentSpec(rootDocumentNode, menu, header, footer) match {

      case rootComponent: ParentNodeComponent => rootComponent

      case _ =>
        throw CustomException(
          "XML base didnt have a proper parent component",
          location = Some(new PageLocation(rootDocumentNode))
        )

    }

  }

}

object XMLTree {

  // What a tag's parser may read: the node, its parsed children and text, and the page's shared parts.
  final case class Parts(
      node: xml.Node,
      children: Seq[Component],
      innerText: String,
      menu: String,
      header: String,
      footer: String
  )

  private def tag(name: String)(parse: Parts => Component): (String, Parts => Component) =
    name -> parse

  // Every tag a page may use. components.json needs an entry for the component each one builds.
  val parsers: Map[String, Parts => Component] = Map(
    tag("FullWidthContainer")(parts =>
      FullWidthContainer.parseNode(parts.node, parts.children, parts.innerText)
    ),
    tag("HalfWidthContainer")(parts =>
      HalfWidthContainer.parseNode(parts.node, parts.children, parts.innerText)
    ),
    tag("FirstContainer")(parts =>
      FirstContainer.parseNode(parts.node, parts.children, parts.innerText)
    ),
    tag("SecondContainer")(parts =>
      SecondContainer.parseNode(parts.node, parts.children, parts.innerText)
    ),
    tag("SixtyFortyContainer")(parts =>
      SixtyFortyContainer.parseNode(parts.node, parts.children, parts.innerText)
    ),
    tag("FortySixtyContainer")(parts =>
      FortySixtyContainer.parseNode(parts.node, parts.children, parts.innerText)
    ),
    tag("EightyTwentyContainer")(parts =>
      EightyTwentyContainer.parseNode(parts.node, parts.children, parts.innerText)
    ),
    tag("TwentyEightyContainer")(parts =>
      TwentyEightyContainer.parseNode(parts.node, parts.children, parts.innerText)
    ),
    tag("DescriptionCardContainer")(parts =>
      DescriptionCardContainer.parseNode(parts.node, parts.children)
    ),
    tag("ListItem")(parts => ListItem.parseNode(parts.node, parts.children)),
    tag("PublicationListItem")(parts => PublicationListItem.parseNode(parts.node, parts.children)),
    tag("NoticeItem")(parts => NoticeItem.parseNode(parts.node, parts.children)),
    tag("EventItem")(parts => EventItem.parseNode(parts.node, parts.children)),
    tag("BasicList")(parts => BasicList.parseNode(parts.node, parts.children, parts.innerText)),
    tag("BlueBasicList")(parts =>
      BlueBasicList.parseNode(parts.node, parts.children, parts.innerText)
    ),
    tag("NoticeList")(parts => NoticeList.parseNode(parts.node)),
    tag("StudentList")(parts => StudentList.parseNode(parts.node)),
    tag("AlumniList")(parts => AlumniList.parseNode(parts.node)),
    tag("BulletedList")(parts =>
      BulletedList.parseNode(parts.node, parts.children, parts.innerText)
    ),
    tag("NumberedList")(parts => NumberedList.parseNode(parts.node, parts.children)),
    tag("PublicationList")(parts => PublicationList.parseNode(parts.node, parts.children)),
    tag("FacultyList")(parts => FacultyList.parseNode(parts.node)),
    tag("FacultyProfile")(parts => FacultyProfile.parseNode(parts.node)),
    tag("FlexBox")(parts => FlexBox.parseNode(parts.node, parts.children, parts.innerText)),
    tag("HTML")(parts => HTML.parseNode(parts.node, parts.children, parts.innerText)),
    tag("FloatingButton")(parts =>
      FloatingButton.parseNode(parts.node, parts.children, parts.innerText)
    ),
    tag("Table")(parts => Table.parseNode(parts.node, parts.children)),
    tag("TableRow")(parts => TableRow.parseNode(parts.node, parts.children)),
    tag("TableHeadCell")(parts => TableHeadCell.parseNode(parts.node, parts.innerText)),
    tag("TableValueCell")(parts =>
      TableValueCell.parseNode(parts.node, parts.children, parts.innerText)
    ),
    tag("Description")(parts => Description.parseNode(parts.node, parts.innerText)),
    tag("Slider")(parts => Slider.parseNode(parts.node, parts.children)),
    tag("Button")(parts => Button.parseNode(parts.node, parts.innerText)),
    tag("TextLink")(parts => TextLink.parseNode(parts.node, parts.innerText)),
    tag("ArrowLink")(parts => ArrowLink.parseNode(parts.node, parts.innerText)),
    tag("MultiButton")(parts => MultiButton.parseNode(parts.node, parts.children)),
    tag("NumberedCard")(parts => NumberedCard.parseNode(parts.node, parts.children)),
    tag("NumberedCardContainer")(parts =>
      NumberedCardContainer.parseNode(parts.node, parts.children, parts.innerText)
    ),
    tag("Info")(parts => Info.parseNode(parts.node, parts.children)),
    tag("StatsCard")(parts => StatsCard.parseNode(parts.node, parts.children)),
    tag("ImageCard")(parts => ImageCard.parseNode(parts.node, parts.children)),
    tag("DescriptionCard")(parts => DescriptionCard.parseNode(parts.node, parts.children)),
    tag("SpotlightCard")(parts => SpotlightCard.parseNode(parts.node, parts.children)),
    tag("CompleteInfoCard")(parts => CompleteInfoCard.parseNode(parts.node, parts.children)),
    tag("FacultyCard")(parts => FacultyCard.parseNode(parts.node, parts.children)),
    tag("FacultyProfCard")(parts => FacultyProfCard.parseNode(parts.node, parts.children)),
    tag("QuoteCard")(parts => QuoteCard.parseNode(parts.node, parts.children)),
    tag("ContactCard")(parts => ContactCard.parseNode(parts.node, parts.children)),
    tag("IconCard")(parts => IconCard.parseNode(parts.node, parts.children)),
    tag("TextCard")(parts => TextCard.parseNode(parts.node, parts.children)),
    tag("ImageDescCard")(parts => ImageDescCard.parseNode(parts.node, parts.children)),
    tag("TabContainer")(parts =>
      TabContainer.parseNode(parts.node, parts.children, parts.innerText)
    ),
    tag("Content")(parts => Content.parseNode(parts.node, parts.children, parts.innerText)),
    tag("Tab")(parts => Tab.parseNode(parts.node, parts.children, parts.innerText)),
    tag("TypographyText")(parts => TypographyText.parseNode(parts.node, parts.innerText)),
    tag("TypographyLink")(parts => TypographyLink.parseNode(parts.node, parts.innerText)),
    tag("IconTypography")(parts => IconTypography.parseNode(parts.node, parts.children)),
    tag("Body")(parts => Body.parseNode(parts.node, parts.children, parts.innerText)),
    tag("Image")(parts => Image.parseNode(parts.node)),
    tag("FluidImage")(parts => FluidImage.parseNode(parts.node, parts.children)),
    tag("Icon")(parts => Icon.parseNode(parts.node)),
    tag("SocialIcon")(parts => SocialIcon.parseNode(parts.node)),
    tag("SocialIconContainer")(parts => SocialIconContainer.parseNode(parts.node, parts.children)),
    tag("Meta")(parts => Meta.parseNode(parts.node, parts.innerText)),
    tag("Head")(parts => Head.parseNode(parts.node, parts.children, parts.innerText)),
    tag("NormalAccordion")(parts => NormalAccordion.parseNode(parts.node, parts.children)),
    tag("Item")(parts => Item.parseNode(parts.node, parts.children)),
    tag("ImageAccordion")(parts => ImageAccordion.parseNode(parts.node, parts.children)),
    tag("Carousel")(parts => Carousel.parseNode(parts.node, parts.children)),
    tag("Gallery")(parts => Gallery.parseNode(parts.node, parts.children)),
    tag("TitleBar")(parts => TitleBar.parseNode(parts.node, parts.children)),
    tag("Iframe")(parts => Iframe.parseNode(parts.node)),
    tag("ProfilePlaceholder")(parts => ProfilePlaceholder.parseNode(parts.node, parts.children)),
    tag("Footer")(parts => Footer.parseNode(parts.node, parts.footer)),
    tag("Header")(parts => Header.parseNode(parts.node, parts.header)),
    tag("Breadcrumb")(parts => Breadcrumb.parseNode(parts.node, parts.children)),
    tag("TitleBox")(parts => TitleBox.parseNode(parts.node, parts.children)),
    tag("Menu")(parts => Menu.parseNode(parts.node, parts.children, parts.menu)),
    tag("MenuItem")(parts => MenuItem.parseNode(parts.node, parts.children))
  )

  def fromFile(xmlFilename: String): XMLTree = {

    var xmlFile = xml.XML.loadFile(xmlFilename)
    // Scala XML treats every newline as a Text Node So we trim it
    var xmlNode = withPageLang(xml.Utility.trim(xmlFile), HTML.langForPath(xmlFilename))
    return new XMLTree(xmlNode, xmlNode.child.length)
  }

  // A lang set in the page XML wins over the one the file's folder implies.
  def withPageLang(root: xml.Node, lang: String): xml.Node = root match {
    case html: xml.Elem if html.label == "HTML" && utils.getAttrib(html, "lang").trim.isEmpty =>
      html % new xml.UnprefixedAttribute("lang", lang, xml.Null)
    case other => other
  }

  def fromString(xmlString: String): XMLTree = {

    var xmlFile = xml.XML.loadString(xmlString)
    // Scala XML treats every newline as a Text Node So we trim it
    var xmlNode = xml.Utility.trim(xmlFile)
    return new XMLTree(xmlNode, xmlNode.child.length)
  }
}
