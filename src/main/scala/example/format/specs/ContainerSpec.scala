package example.format.specs

import scala.xml
import example.format.specs.ParentNodeComponent
import example.format.types._

abstract class ContainerSpec(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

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
    children: Seq[Component]
) extends ContainerSpec(children) {
  override def componentName = "Full Width Container"

  override def rawType = Some(new FullWidthContainerType())

  override def validChildren =
    super.validChildren ++ Seq("Header", "Footer", "Container")

}

object FullWidthContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): FullWidthContainer = {

    return new FullWidthContainer(children)

  }

}

class HalfWidthContainer(
    children: Seq[Component]
) extends ContainerSpec(children) {
  override def componentName = "Half Width Container"

  override def rawType = None

  override def validChildren = super.validChildren ++ Seq("Card", "I-Frame")

}

object HalfWidthContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): HalfWidthContainer = {

    return new HalfWidthContainer(children)

  }

}

class SixtyFortyContainer(
    children: Seq[Component]
) extends ContainerSpec(children) {
  override def componentName = "Sixty Forty Container"

  override def rawType = None

  override def validChildren =
    super.validChildren ++ Seq("Header", "Footer", "Container")

}

object SixtyFortyContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): SixtyFortyContainer = {

    return new SixtyFortyContainer(children)

  }

}
class NinetyTenContainer(
    children: Seq[Component]
) extends ContainerSpec(children) {
  override def componentName = "Ninety Ten Container"

  override def rawType = None

}

object NinetyTenContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): NinetyTenContainer = {

    return new NinetyTenContainer(children)

  }

}
