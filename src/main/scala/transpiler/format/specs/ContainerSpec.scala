package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

abstract class ContainerSpec(
    children: Seq[Component]
) extends ParentNodeComponent(children, "", false) {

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
    backgroundColor: String = ""
) extends ContainerSpec(children) {
  override def componentName = "FullWidthContainer"

  override def rawType = Some(
    new FullWidthContainerType(
      getCSSClasses(config.getCSSClasses(componentName) ++ Seq(backgroundColor))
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
      utils.getAttrib(xmlNode, "background-color")
    )

  }

}

abstract class DividedContainerSpec(
    children: Seq[Component]
) extends ContainerSpec(children) {
  override def validChildren = Seq("FirstContainer", "SecondContainer")
}

class FirstContainer(
    children: Seq[Component],
    val backgroundColor: String = "",
    val verticalAlignment: String = ""
) extends ParentNodeComponent(children, "") {
  override def componentName = "FirstContainer"

  override def rawType = Some(
    new FirstContainerType(
      getCSSClasses(config.getCSSClasses(componentName) ++ Seq(backgroundColor))
    )
  )

  override def validChildren = Seq("Header", "Footer", "Container")

}

object FirstContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): FirstContainer = {
    return new FirstContainer(
      children,
      utils.getAttrib(xmlNode, "background-color"),
      utils.getAttrib(xmlNode, "vertical-alignment")
    )

  }

}

class SecondContainer(
    children: Seq[Component],
    val backgroundColor: String = "",
    val verticalAlignment: String = ""
) extends ParentNodeComponent(children, "") {
  override def componentName = "SecondContainer"

  override def rawType = Some(
    new SecondContainerType(
      getCSSClasses(config.getCSSClasses(componentName) ++ Seq(backgroundColor))
    )
  )

  override def validChildren =
    Seq("Header", "Footer", "Container", "TabContainer")

}

object SecondContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): SecondContainer = {
    return new SecondContainer(
      children,
      utils.getAttrib(xmlNode, "background-color"),
      utils.getAttrib(xmlNode, "vertical-alignment")
    )

  }

}

class HalfWidthContainer(
    children: Seq[Component],
    innerText: String,
    firstBackgroundColor: String = "",
    secondBackgroundColor: String = ""
) extends DividedContainerSpec(
      children
    ) {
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
      utils.getAttrib(xmlNode, "first-background-color"),
      utils.getAttrib(xmlNode, "second-background-color")
    )

  }

}

class SixtyFortyContainer(
    children: Seq[Component],
    innerText: String,
    firstBackgroundColor: String = "",
    secondBackgroundColor: String = ""
) extends DividedContainerSpec(
      children
    ) {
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
      utils.getAttrib(xmlNode, "first-background-color"),
      utils.getAttrib(xmlNode, "second-background-color")
    )

  }

}

class FortySixtyContainer(
    children: Seq[Component],
    innerText: String,
    firstBackgroundColor: String = "",
    secondBackgroundColor: String = ""
) extends DividedContainerSpec(
      children
    ) {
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
      utils.getAttrib(xmlNode, "first-background-color"),
      utils.getAttrib(xmlNode, "second-background-color")
    )

  }

}

class EightyTwentyContainer(
    children: Seq[Component],
    innerText: String,
    firstBackgroundColor: String = "",
    secondBackgroundColor: String = ""
) extends DividedContainerSpec(
      children
    ) {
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
      utils.getAttrib(xmlNode, "first-background-color"),
      utils.getAttrib(xmlNode, "second-background-color")
    )

  }

}

class TwentyEightyContainer(
    children: Seq[Component],
    innerText: String,
    firstBackgroundColor: String = "",
    secondBackgroundColor: String = ""
) extends DividedContainerSpec(
      children
    ) {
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
      utils.getAttrib(xmlNode, "first-background-color"),
      utils.getAttrib(xmlNode, "second-background-color")
    )

  }

}

class TabContainer(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false,
    tabType: String = "primary"
) extends ContainerSpec(children) {
  override def componentName = "TabContainer"

  override def getCSSClasses(confCSSClasses: List[String]): List[String] = {
    super.getCSSClasses(confCSSClasses) ++ List(tabType)
  }
  override def rawType = Some(
    new TabContainerType(
      getCSSClasses(config.getCSSClasses(componentName))
    )
  )

  override def validChildren =
    super.validChildren ++ Seq("Tab")

}

object TabContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): TabContainer = {
    var tabType = utils.getAttrib(xmlNode, "type") match {
      case "primary"   => "primary"
      case "secondary" => "secondary"
      case _           => "primary"
    }

    return new TabContainer(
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
