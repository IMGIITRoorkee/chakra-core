package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._

abstract class ContainerSpec(
    children: Seq[Component],
    innerHtml: String
) extends ParentNodeComponent(children, innerHtml) {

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
    innerHtml: String
) extends ContainerSpec(children, innerHtml) {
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

    return new FullWidthContainer(children, xmlNode.text)

  }

}

class HalfWidthContainer(
    children: Seq[Component],
    innerHtml: String
) extends ContainerSpec(children, innerHtml) {
  override def componentName = "Half Width Container"

  override def rawType = None

  override def validChildren = super.validChildren ++ Seq("Card", "I-Frame")

}

object HalfWidthContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): HalfWidthContainer = {

    return new HalfWidthContainer(children, xmlNode.text)

  }

}

class SixtyFortyContainer(
    children: Seq[Component],
    innerHtml: String
) extends ContainerSpec(children, innerHtml) {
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

    return new SixtyFortyContainer(children, xmlNode.text)

  }

}
class NinetyTenContainer(
    children: Seq[Component],
    innerHtml: String
) extends ContainerSpec(children, innerHtml) {
  override def componentName = "Ninety Ten Container"

  override def rawType = None

}

object NinetyTenContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): NinetyTenContainer = {

    return new NinetyTenContainer(children, xmlNode.text)

  }

}
