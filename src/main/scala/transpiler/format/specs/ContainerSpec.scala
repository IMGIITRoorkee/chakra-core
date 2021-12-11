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
      children: Seq[Component],
      innerHtml: String
  ): FullWidthContainer = {

    return new FullWidthContainer(children, innerHtml)

  }

}

class HalfWidthContainer(
    children: Seq[Component],
    innerHtml: String
) extends ContainerSpec(children, innerHtml) {
  override def componentName = "Half Width Container"

  override def rawType = Some(new HalfWidthContainerType())

  override def validChildren = super.validChildren ++ Seq("Card", "I-Frame")

}

object HalfWidthContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerHtml: String
  ): HalfWidthContainer = {

    return new HalfWidthContainer(children, innerHtml)

  }

}

class SixtyFortyContainer(
    children: Seq[Component],
    innerHtml: String
) extends ContainerSpec(children, innerHtml) {
  override def componentName = "Sixty Forty Container"

  override def rawType = Some(new SixtyFortyContainerType())

  override def validChildren =
    super.validChildren ++ Seq("Header", "Footer", "Container")

}

object SixtyFortyContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerHtml: String
  ): SixtyFortyContainer = {

    return new SixtyFortyContainer(children, innerHtml)

  }

}

class FortySixtyContainer(
    children: Seq[Component],
    innerHtml: String
) extends ContainerSpec(children, innerHtml) {
  override def componentName = "Forty Sixty Container"

  override def rawType = Some(new FortySixtyContainerType())

  override def validChildren =
    super.validChildren ++ Seq("Header", "Footer", "Container")

}

object FortySixtyContainer {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerHtml: String
  ): FortySixtyContainer = {

    return new FortySixtyContainer(children, innerHtml)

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
      children: Seq[Component],
      innerHtml: String
  ): NinetyTenContainer = {

    return new NinetyTenContainer(children, innerHtml)

  }

}
