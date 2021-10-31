package example.format.Specs

import example.format.Specs.ParentNodeComponent

abstract class ContainerSpec(
    children: Seq[ParentNodeComponent],
    parent: ParentNodeComponent
) extends ParentNodeComponent(children, parent) {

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
    children: Seq[ParentNodeComponent],
    parent: ParentNodeComponent
) extends ContainerSpec(children, parent) {
  override def componentName = "Full Width Container"

  override def rawType = None

  override def validChildren =
    super.validChildren ++ Seq("Header", "Footer", "Container")

}

class HalfWidthContainer(
    children: Seq[ParentNodeComponent],
    parent: ParentNodeComponent
) extends ContainerSpec(children, parent) {
  override def componentName = "Half Width Container"

  override def rawType = None

  override def validChildren = super.validChildren ++ Seq("Card", "I-Frame")

}

class SixtyFortyContainer(
    children: Seq[ParentNodeComponent],
    parent: ParentNodeComponent
) extends ContainerSpec(children, parent) {
  override def componentName = "Sixty Forty Container"

  override def rawType = None

  override def validChildren =
    super.validChildren ++ Seq("Header", "Footer", "Container")

}

class NinetyTenContainer(
    children: Seq[ParentNodeComponent],
    parent: ParentNodeComponent
) extends ContainerSpec(children, parent) {
  override def componentName = "Ninety Ten Container"

  override def rawType = None

}
