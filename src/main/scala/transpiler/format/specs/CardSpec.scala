package transpiler.format.specs

import scala.xml
import transpiler.format.specs.LeafNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}
import transpiler.format.CustomException

abstract class CardSpec(
    children: Seq[Component],
    innerText: String
) extends ParentNodeComponent(children, innerText) {}

class TextCard(children: Seq[Component]) extends CardSpec(children, "") {
  override def componentName: String = "TextCard"

  override def rawType: Option[RawType] = Some(
    new TextCardType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq("Typography", "ArrowLink")
}

object TextCard {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      inverted: Boolean = false
  ): TextCard = {

    return new TextCard(
      children
    )

  }

}
class NumberedCard(
    children: Seq[Component],
    inverted: Boolean = false,
    val title: String
) extends ParentNodeComponent(children, "", inverted) {

  override def componentName = "NumberedCard"

  override def rawType = Some(
    new NumberedCardType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq("Description")

}

object NumberedCard {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      inverted: Boolean = false
  ): NumberedCard = {

    return new NumberedCard(
      children,
      utils.getInverted(xmlNode),
      utils.getAttrib(xmlNode, "title")
    )

  }

}

class IconCard(children: Seq[Component]) extends CardSpec(children, "") {

  def componentName: String = "IconCard"

  def rawType: Option[RawType] = Some(
    new IconCardType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  def validChildren: Seq[String] = Seq("Icon", "TypographyText")

}

object IconCard {

  def parseNode(xmlNode: xml.Node, children: Seq[Component]): IconCard = {

    return new IconCard(children)

  }

}

// Here we'll add an Info Spec which is used by multiple cards such as Stats Card,
// Complete Info Card as well as the Quotes Card

class Info(children: Seq[Component], inverted: Boolean = false)
    extends ParentNodeComponent(children, "", inverted) {

  def componentName: String = "Info"

  def rawType: Option[RawType] = Some(
    new InfoType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  def validChildren: Seq[String] = Seq("TypographyText")

}

object Info {

  def parseNode(xmlNode: xml.Node, children: Seq[Component]): Info = {

    return new Info(children, utils.getInverted(xmlNode))

  }

}

// STATS CARD

class StatsCard(children: Seq[Component]) extends CardSpec(children, "") {

  override def componentName: String = "StatsCard"

  override def rawType: Option[RawType] = Some(
    new StatsCardType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq("Icon", "Info")

}

object StatsCard {

  def parseNode(xmlNode: xml.Node, children: Seq[Component]): StatsCard = {

    return new StatsCard(children)

  }

}

// IMAGE CARD
// This card has ContentSpec from the Tabs Spec file as a valid child

class ImageCard(children: Seq[Component]) extends CardSpec(children, "") {

  override def componentName: String = "ImageCard"

  override def rawType: Option[RawType] = Some(
    new ImageCardType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq("Image", "Content")

}

object ImageCard {

  def parseNode(xmlNode: xml.Node, children: Seq[Component]): ImageCard = {

    return new ImageCard(children)

  }

}

// DESCRIPTION CARD

class DescriptionCard(children: Seq[Component], inverted: Boolean)
    extends CardSpec(children, "") {

  override def componentName: String = "DescriptionCard"

  override def rawType: Option[RawType] = Some(
    new DescriptionCardType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq("Image", "Content")

}

object DescriptionCard {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): DescriptionCard = {

    return new DescriptionCard(children, utils.getInverted(xmlNode))

  }

}

// MiniImageCard or Spotlight

class SpotlightCard(
    children: Seq[Component],
    val caption: String,
    val link: String
) extends CardSpec(children, "") {

  override def componentName: String = "MiniImageCard"

  override def rawType: Option[RawType] = Some(
    new SpotlightCardType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq("Image", "Content")

}

object SpotlightCard {
  def parseNode(xmlNode: xml.Node, children: Seq[Component]): SpotlightCard = {
    val caption = utils.getAttrib(xmlNode, "caption")
    val link = utils.getAttrib(xmlNode, "link")
    return new SpotlightCard(children, caption, link)
  }
}

// CompleteInfoCard

class CompleteInfoCard(children: Seq[Component])
    extends CardSpec(children, "") {

  override def componentName: String = "CompleteInfoCard"

  override def rawType: Option[RawType] = Some(
    new CompleteInfoCardType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] =
    Seq("Image", "Info", "TypographyText")

}

object CompleteInfoCard {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): CompleteInfoCard = {
    return new CompleteInfoCard(children)
  }
}

// FacultyCard

class FacultyCard(children: Seq[Component]) extends CardSpec(children, "") {

  override def componentName: String = "FacultyCard"

  override def rawType: Option[RawType] = Some(
    new FacultyCardType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] =
    Seq("Image", "Info", "Description", "TextLink")

}

object FacultyCard {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): FacultyCard = {
    return new FacultyCard(children)
  }
}

class FacultyProfCard(children: Seq[Component]) extends FacultyCard(children) {

  override def componentName: String = "FacultyProfCard"

  override def rawType: Option[RawType] = Some(
    new FacultyProfCardType(getCSSClasses(config.getCSSClasses(componentName)))
  )
}

object FacultyProfCard {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): FacultyProfCard = {
    return new FacultyProfCard(children)
  }
}

class QuoteCard(children: Seq[Component]) extends CardSpec(children, "") {

  override def componentName: String = "QuoteCard"

  override def rawType: Option[RawType] = Some(
    new QuoteCardType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq("Icon", "Info", "Image", "Link")

}

object QuoteCard {

  def parseNode(xmlNode: xml.Node, children: Seq[Component]): QuoteCard = {

    return new QuoteCard(children)

  }

}

// Contact Card
class ContactCard(children: Seq[Component]) extends CardSpec(children, "") {

  override def componentName: String = "ContactCard"

  override def rawType: Option[RawType] = Some(
    new ContactCardType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] =
    Seq("SocialIcon", "Info", "TypographyText")

}

object ContactCard {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): ContactCard = {
    return new ContactCard(children)
  }
}

class ImageDescCard(children: Seq[Component]) extends CardSpec(children, "") {

  override def componentName: String = "ImageDescCard"

  override def rawType: Option[RawType] = Some(
    new ImageDescCardType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] =
    Seq("Image", "Info")

}

object ImageDescCard {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): ImageDescCard = {
    return new ImageDescCard(children)
  }
}
