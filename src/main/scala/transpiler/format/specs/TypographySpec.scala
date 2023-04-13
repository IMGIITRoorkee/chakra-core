package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}
import transpiler.format.CustomException

abstract class TypographySpec(
    innerText: String,
    inverted: Boolean = false,
    typographyType: String
) extends LeafNodeComponent(innerText, inverted) {

  def validTypographyStyles: Seq[String]

  override def getCSSClasses(confCSSClasses: List[String]): List[String] = {

    if (validTypographyStyles.contains(typographyType)) {
      return super.getCSSClasses(confCSSClasses) ++ Seq(typographyType)
    } else {
      throw CustomException(
        s"Invalid typography type found - ${typographyType}"
      )
    }
  }
}

class TypographyText(
    innerText: String,
    inverted: Boolean = false,
    typographyType: String,
    val link: String = "",
    id: String = "",
    val alignment: String = "justify" 
) extends TypographySpec(innerText, inverted, typographyType) {

  override def componentName = "TypographyText"

  override def rawType = Some(
    new TypographyTextType(
      getCSSClasses(config.getCSSClasses(componentName)),
      id
    )
  )

  override def validTypographyStyles: Seq[String] =
    Seq(
      "section-heading",
      "section-heading-blue",
      "sub-heading",
      "sub-heading-blue",
      "intro-text",
      "one-liner-captions",
      "intro-text-light"
    )

}

object TypographyText {

  def parseNode(
      xmlNode: xml.Node,
      innerText: String
  ): TypographyText = {

    return new TypographyText(
      innerText,
      utils.getInverted(xmlNode),
      utils.getAttrib(xmlNode, "type"),
      utils.getAttrib(xmlNode, "link"),
      utils.getAttrib(xmlNode, "id"),
      utils.getAttrib(xmlNode, "alignment")
    )

  }

}

class TypographyLink(
    innerText: String,
    inverted: Boolean = false,
    typographyType: String,
    val href: String
) extends TypographySpec(innerText, inverted, typographyType) {

  override def componentName = "TypographyLink"

  override def rawType = Some(
    new TypographyLinkType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validTypographyStyles: Seq[String] =
    Seq("inactive-section-link", "active-section-link")

}

object TypographyLink {

  def parseNode(
      xmlNode: xml.Node,
      innerText: String
  ): TypographyLink = {

    return new TypographyLink(
      innerText,
      utils.getInverted(xmlNode),
      utils.getAttrib(xmlNode, "type"),
      utils.getAttrib(xmlNode, "href")
    )

  }

}

class IconTypography(
    children: Seq[Component]
) extends ParentNodeComponent(children, "") {

  override def componentName = "IconTypography"

  override def rawType = Some(
    new IconTypographyType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren = Seq("Icon", "TypographyText")

}

object IconTypography {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): IconTypography = {

    return new IconTypography(children)

  }

}
