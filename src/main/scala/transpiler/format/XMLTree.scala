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
    var parts: Seq[ContentPart] = Seq()
    xmlNode.child.foreach { child =>
      if (child.label == "#PCDATA") {
        val text = child.toString()
        if (text.nonEmpty) {
          parts = parts :+ TextPart(text)
        }
      } else {
        val childComponent =
          generateComponentSpec(child, menu, header, footer, location)
        children = children :+ childComponent
        parts = parts :+ ComponentPart(childComponent)
      }
    }
    val innerText: String =
      parts.collect { case TextPart(text) => text }.mkString(" ")
    // Big Switch Coming up!!
    var component: Component = CustomException.locate(location)(xmlNode.label match {
      case "FullWidthContainer" =>
        FullWidthContainer.parseNode(xmlNode, children, innerText)
      case "HalfWidthContainer" =>
        HalfWidthContainer.parseNode(xmlNode, children, innerText)
      case "FirstContainer" =>
        FirstContainer.parseNode(xmlNode, children, innerText)
      case "SecondContainer" =>
        SecondContainer.parseNode(xmlNode, children, innerText)
      case "SixtyFortyContainer" =>
        SixtyFortyContainer.parseNode(xmlNode, children, innerText)
      case "FortySixtyContainer" =>
        FortySixtyContainer.parseNode(xmlNode, children, innerText)
      case "EightyTwentyContainer" =>
        EightyTwentyContainer.parseNode(xmlNode, children, innerText)
      case "TwentyEightyContainer" =>
        TwentyEightyContainer.parseNode(xmlNode, children, innerText)
      case "DescriptionCardContainer" =>
        DescriptionCardContainer.parseNode(xmlNode, children)
      case "ListItem" => ListItem.parseNode(xmlNode, children)
      case "PublicationListItem" =>
        PublicationListItem.parseNode(xmlNode, children)
      case "NoticeItem" => NoticeItem.parseNode(xmlNode, children)
      case "EventItem"  => EventItem.parseNode(xmlNode, children)
      case "BasicList"  => BasicList.parseNode(xmlNode, children, innerText)
      case "BlueBasicList" =>
        BlueBasicList.parseNode(xmlNode, children, innerText)
      case "NoticeList"  => NoticeList.parseNode(xmlNode)
      case "StudentList" => StudentList.parseNode(xmlNode)
      case "AlumniList"  => AlumniList.parseNode(xmlNode)
      case "BulletedList" =>
        BulletedList.parseNode(xmlNode, children, innerText)
      case "NumberedList" =>
        NumberedList.parseNode(xmlNode, children)
      case "PublicationList" =>
        PublicationList.parseNode(xmlNode, children)
      //Dynamic Lists
      case "FacultyList" =>
        FacultyList.parseNode(xmlNode)
      case "FacultyProfile" =>
        FacultyProfile.parseNode(xmlNode)
      case "FlexBox" => FlexBox.parseNode(xmlNode, children, innerText)
      case "HTML"    => HTML.parseNode(xmlNode, children, innerText)
      case "FloatingButton" =>
        FloatingButton.parseNode(xmlNode, children, innerText)
      case "Table"         => Table.parseNode(xmlNode, children)
      case "TableRow"      => TableRow.parseNode(xmlNode, children)
      case "TableHeadCell" => TableHeadCell.parseNode(xmlNode, innerText)
      case "TableValueCell" =>
        TableValueCell.parseNode(xmlNode, children, innerText)
      case "Description" => Description.parseNode(xmlNode, innerText)
      case "Slider"      => Slider.parseNode(xmlNode, children)
      case "Button"      => Button.parseNode(xmlNode, innerText)
      case "TextLink"    => TextLink.parseNode(xmlNode, innerText)
      case "ArrowLink"   => ArrowLink.parseNode(xmlNode, innerText)
      case "MultiButton" => MultiButton.parseNode(xmlNode, children)
      case "NumberedCard" =>
        NumberedCard.parseNode(xmlNode, children)
      case "NumberedCardContainer" =>
        NumberedCardContainer.parseNode(xmlNode, children, innerText)
      case "Info"             => Info.parseNode(xmlNode, children)
      case "StatsCard"        => StatsCard.parseNode(xmlNode, children)
      case "ImageCard"        => ImageCard.parseNode(xmlNode, children)
      case "DescriptionCard"  => DescriptionCard.parseNode(xmlNode, children)
      case "SpotlightCard"    => SpotlightCard.parseNode(xmlNode, children)
      case "CompleteInfoCard" => CompleteInfoCard.parseNode(xmlNode, children)
      case "FacultyCard"      => FacultyCard.parseNode(xmlNode, children)
      case "FacultyProfCard"  => FacultyProfCard.parseNode(xmlNode, children)
      case "QuoteCard"        => QuoteCard.parseNode(xmlNode, children)
      case "ContactCard"      => ContactCard.parseNode(xmlNode, children)
      case "IconCard" =>
        IconCard.parseNode(xmlNode, children)
      case "TextCard" =>
        TextCard.parseNode(xmlNode, children)
      case "ImageDescCard" => ImageDescCard.parseNode(xmlNode, children)
      case "TabContainer" =>
        TabContainer.parseNode(xmlNode, children, innerText)
      case "Content"        => Content.parseNode(xmlNode, children, innerText)
      case "Tab"            => Tab.parseNode(xmlNode, children, innerText)
      case "TypographyText" => TypographyText.parseNode(xmlNode, innerText)
      case "TypographyLink" => TypographyLink.parseNode(xmlNode, innerText)
      case "IconTypography" => IconTypography.parseNode(xmlNode, children)
      case "Body" =>
        Body.parseNode(xmlNode, children, innerText)
      case "Image" => Image.parseNode(xmlNode)
      case "FluidImage" =>
        FluidImage.parseNode(xmlNode, children)
      case "Icon"       => Icon.parseNode(xmlNode)
      case "SocialIcon" => SocialIcon.parseNode(xmlNode)
      case "SocialIconContainer" =>
        SocialIconContainer.parseNode(xmlNode, children)
      case "Meta" => Meta.parseNode(xmlNode, innerText)
      case "Head" =>
        Head.parseNode(xmlNode, children, innerText)
      case "NormalAccordion" => NormalAccordion.parseNode(xmlNode, children)
      case "Item"            => Item.parseNode(xmlNode, children)
      case "ImageAccordion"  => ImageAccordion.parseNode(xmlNode, children)
      case "Carousel"        => Carousel.parseNode(xmlNode, children)
      case "Gallery"         => Gallery.parseNode(xmlNode, children)
      case "TitleBar"        => TitleBar.parseNode(xmlNode, children)
      case "Iframe"          => Iframe.parseNode(xmlNode)
      case "ProfilePlaceholder" =>
        ProfilePlaceholder.parseNode(xmlNode, children)
      case "Footer"     => Footer.parseNode(xmlNode, footer)
      case "Header"     => Header.parseNode(xmlNode, header)
      case "Breadcrumb" => Breadcrumb.parseNode(xmlNode, children)
      case "TitleBox"   => TitleBox.parseNode(xmlNode, children)
      case "Menu"       => Menu.parseNode(xmlNode, children, menu)
      case "MenuItem"   => MenuItem.parseNode(xmlNode, children)
      case whoa =>
        throw CustomException(
          s"Component Not implemented in the transpiler! ${whoa}"
        )
    }).locatedAt(location)
    component match {
      case parent: ParentNodeComponent
          if parts.nonEmpty && parent.getChildren.length == children.length =>
        val childIter = parent.getChildren.iterator
        val resolvedParts = parts.map {
          case ComponentPart(_) => ComponentPart(childIter.next())
          case textPart         => textPart
        }
        parent.setParts(resolvedParts)
      case _ =>
    }
    // We append js files to the start of the set, because fixed JS Files (color change)
    // etc have to be added last
    utils.js ++= JSONConfig.getJsFiles(component.componentName)
    component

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
