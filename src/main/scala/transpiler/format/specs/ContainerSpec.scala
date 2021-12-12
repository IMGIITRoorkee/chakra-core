package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._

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
  override def componentName = "Full Width Container"

  override def rawType = Some(new FullWidthContainerType())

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
  override def componentName = "Half Width Container"

  override def rawType = Some(new HalfWidthContainerType())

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
  override def componentName = "Sixty Forty Container"

  override def rawType = Some(new SixtyFortyContainerType())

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
  override def componentName = "Forty Sixty Container"

  override def rawType = Some(new FortySixtyContainerType())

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
  override def componentName = "Eighty Twenty Container"

  override def rawType = Some(new EightyTwentyContainerType())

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
  override def componentName = "Twenty Eighty Container"

  override def rawType = Some(new TwentyEightyContainerType())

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
