package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config}

abstract class ContainerSpec(
    children: Seq[Component],
    innerText: String
) extends ParentNodeComponent(children, innerText) {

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
    innerText: String
) extends ContainerSpec(children, innerText) {
  override def componentName = "FullWidthContainer"

  override def rawType = Some(
    new FullWidthContainerType(config.getCSSClasses(componentName))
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

    return new FullWidthContainer(children, innerText)

  }

}

class HalfWidthContainer(
    children: Seq[Component],
    innerText: String
) extends ContainerSpec(children, innerText) {
  override def componentName = "HalfWidthContainer"

  override def rawType = Some(
    new HalfWidthContainerType(config.getCSSClasses(componentName))
  )

  override def validChildren = super.validChildren ++ Seq("Card", "I-Frame")

}

object HalfWidthContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): HalfWidthContainer = {

    return new HalfWidthContainer(children, innerText)

  }

}

class SixtyFortyContainer(
    children: Seq[Component],
    innerText: String
) extends ContainerSpec(children, innerText) {
  override def componentName = "SixtyFortyContainer"

  override def rawType = Some(
    new SixtyFortyContainerType(config.getCSSClasses(componentName))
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

    return new SixtyFortyContainer(children, innerText)

  }

}

class FortySixtyContainer(
    children: Seq[Component],
    innerText: String
) extends ContainerSpec(children, innerText) {
  override def componentName = "FortySixtyContainer"

  override def rawType = Some(
    new FortySixtyContainerType(config.getCSSClasses(componentName))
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

    return new FortySixtyContainer(children, innerText)

  }

}

class EightyTwentyContainer(
    children: Seq[Component],
    innerText: String
) extends ContainerSpec(children, innerText) {
  override def componentName = "EightyTwentyContainer"

  override def rawType = Some(
    new EightyTwentyContainerType(config.getCSSClasses(componentName))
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

    return new EightyTwentyContainer(children, innerText)

  }

}

class TwentyEightyContainer(
    children: Seq[Component],
    innerText: String
) extends ContainerSpec(children, innerText) {
  override def componentName = "TwentyEightyContainer"

  override def rawType = Some(
    new TwentyEightyContainerType(config.getCSSClasses(componentName))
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

    return new TwentyEightyContainer(children, innerText)

  }

}
