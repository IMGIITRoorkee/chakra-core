package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

abstract class ContainerSpec(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ParentNodeComponent(children, innerText, inverted) {

  override def componentName: String = "Component"

  override def validChildren = Seq(
    "Title",
    "Description",
    "Flex Box",
    "Link",
    "List",
    "Slider",
    "Table",
    "Image",
    "Tab",
    "Divider"
  )
}

class FullWidthContainer(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ContainerSpec(children, innerText, inverted) {
  override def componentName = "FullWidthContainer"

  override def rawType = Some(
    new FullWidthContainerType(
      getCSSClasses(config.getCSSClasses(componentName))
    )
  )

  override def validChildren =
    super.validChildren ++ Seq("Header", "Footer", "Container")

}

object FullWidthContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): FullWidthContainer = {
    return new FullWidthContainer(
      children,
      innerText,
      utils.getInverted(xmlNode)
    )

  }

}

class HalfWidthContainer(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ContainerSpec(children, innerText, inverted) {
  override def componentName = "HalfWidthContainer"

  override def rawType = Some(
    new HalfWidthContainerType(
      getCSSClasses(config.getCSSClasses(componentName))
    )
  )

  override def validChildren = super.validChildren ++ Seq("Card", "I-Frame")

}

object HalfWidthContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): HalfWidthContainer = {

    return new HalfWidthContainer(
      children,
      innerText,
      utils.getInverted(xmlNode)
    )

  }

}

class SixtyFortyContainer(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ContainerSpec(children, innerText, inverted) {
  override def componentName = "SixtyFortyContainer"

  override def rawType = Some(
    new SixtyFortyContainerType(
      getCSSClasses(config.getCSSClasses(componentName))
    )
  )

  override def validChildren =
    super.validChildren ++ Seq("Header", "Footer", "Container")

}

object SixtyFortyContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): SixtyFortyContainer = {

    return new SixtyFortyContainer(
      children,
      innerText,
      utils.getInverted(xmlNode)
    )

  }

}

class FortySixtyContainer(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ContainerSpec(children, innerText, inverted) {
  override def componentName = "FortySixtyContainer"

  override def rawType = Some(
    new FortySixtyContainerType(
      getCSSClasses(config.getCSSClasses(componentName))
    )
  )

  override def validChildren =
    super.validChildren ++ Seq("Header", "Footer", "Container")

}

object FortySixtyContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): FortySixtyContainer = {

    return new FortySixtyContainer(
      children,
      innerText,
      utils.getInverted(xmlNode)
    )

  }

}

class EightyTwentyContainer(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ContainerSpec(children, innerText, inverted) {
  override def componentName = "EightyTwentyContainer"

  override def rawType = Some(
    new EightyTwentyContainerType(
      getCSSClasses(config.getCSSClasses(componentName))
    )
  )

  override def validChildren =
    super.validChildren ++ Seq("Header", "Footer", "Container")

}

object EightyTwentyContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): EightyTwentyContainer = {

    return new EightyTwentyContainer(
      children,
      innerText,
      utils.getInverted(xmlNode)
    )

  }

}

class TwentyEightyContainer(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ContainerSpec(children, innerText, inverted) {
  override def componentName = "TwentyEightyContainer"

  override def rawType = Some(
    new TwentyEightyContainerType(
      getCSSClasses(config.getCSSClasses(componentName))
    )
  )

  override def validChildren =
    super.validChildren ++ Seq("Header", "Footer", "Container")

}

object TwentyEightyContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): TwentyEightyContainer = {

    return new TwentyEightyContainer(
      children,
      innerText,
      utils.getInverted(xmlNode)
    )

  }

}

class TabsContainer(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false,
    tabType: String = "primary"
) extends ContainerSpec(children, innerText, inverted) {
  override def componentName = "TabsContainer"

  override def getCSSClasses(confCSSClasses: List[String]): List[String] = {
    super.getCSSClasses(confCSSClasses) ++ List(tabType)
  }
  override def rawType = Some(
    new TabsContainerType(
      getCSSClasses(config.getCSSClasses(componentName))
    )
  )

  override def validChildren =
    super.validChildren ++ Seq("Tabs", "Contents")

}

object TabsContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): TabsContainer = {
    var tabType = utils.getAttrib(xmlNode, "tab-type") match {
      case "primary"   => "primary"
      case "secondary" => "secondary"
      case _           => "primary"
    }

    return new TabsContainer(
      children,
      innerText,
      utils.getInverted(xmlNode),
      tabType
    )

  }

}

class NumberedCardContainer(
    children: Seq[Component],
    innerText: String
) extends ParentNodeComponent(children, innerText) {

  override def componentName = "NumberedCardContainer"

  override def rawType = Some(
    new NumberedCardContainerType(
      getCSSClasses(config.getCSSClasses(componentName))
    )
  )

  override def validChildren = Seq("NumberedCard")

}

object NumberedCardContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): NumberedCardContainer = {

    return new NumberedCardContainer(children, innerText)

  }

}

class DescriptionCardContainer(
    children: Seq[Component]
) extends ParentNodeComponent(children, "") {

  override def componentName = "DescriptionCardContainer"

  override def rawType = Some(
    new DescriptionCardContainerType(
      getCSSClasses(config.getCSSClasses(componentName))
    )
  )

  override def validChildren = Seq("DescriptionCard")

}

object DescriptionCardContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): DescriptionCardContainer = {

    return new DescriptionCardContainer(children)

  }

}

// Used in contact card as well as footer
class SocialIconContainer(
    children: Seq[Component]
) extends ParentNodeComponent(children, "") {

  override def componentName = "SocialIconContainer"

  override def rawType = Some(
    new SocialIconContainerType(
      getCSSClasses(config.getCSSClasses(componentName))
    )
  )

  override def validChildren = Seq("SocialIcon")

}

object SocialIconContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): SocialIconContainer = {

    return new SocialIconContainer(children)

  }

}
