package transpiler.format.specs.menu

import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}
import transpiler.format.types.RawType
import transplier.format.types.menu._

class Menu(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "Menu"
  override def validChildren: Seq[String] = Seq("MenuList")

  override def rawType: Option[RawType] = Some(
    new MenuType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object Menu {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): Menu = {

    return new Menu(children)
  }
}

class MenuList(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "MenuList"
  override def validChildren: Seq[String] =
    Seq("MenuSpecialNode", "MenuInnerContainer", "MenuItem", "TextLink")

  override def rawType: Option[RawType] = Some(
    new MenuListType()
  )

}

object MenuList {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): MenuList = {

    return new MenuList(children)
  }
}

class MenuItem(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "MenuItem"
  override def validChildren: Seq[String] =
    Seq("NodeListItemText", "ParentNodeList")

  override def rawType: Option[RawType] = Some(
    new MenuItemType()
  )

}

object MenuItem {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): MenuItem = {

    return new MenuItem(children)
  }
}
class ParentNodeList(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "ParentNodeList"
  override def validChildren: Seq[String] = Seq("TextLink")

  override def rawType: Option[RawType] = Some(
    new ParentNodeListType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object ParentNodeList {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): ParentNodeList = {

    return new ParentNodeList(children)
  }
}
class NodeListItemText(
    children: Seq[Component],
    val link: String = "#"
) extends ParentNodeComponent(children) {

  override def componentName = "NodeListItemText"
  override def validChildren: Seq[String] = Seq("IconTypography")

  override def rawType: Option[RawType] = Some(
    new NodeListItemTextType()
  )

}

object NodeListItemText {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): NodeListItemText = {
    var link = utils.getAttrib(xmlNode, "link")
    return new NodeListItemText(children, link)
  }
}

class MenuSpecialNode(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "MenuSpecialNode"
  override def validChildren: Seq[String] =
    Seq("NodeListItemText")

  override def rawType: Option[RawType] = Some(
    new MenuSpecialNodeType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object MenuSpecialNode {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): MenuSpecialNode = {

    return new MenuSpecialNode(children)
  }
}
class MenuInnerContainer(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "MenuInnerContainer"
  override def validChildren: Seq[String] =
    Seq("MenuList")

  override def rawType: Option[RawType] = Some(
    new MenuInnerContainerType(
      getCSSClasses(config.getCSSClasses(componentName))
    )
  )

}

object MenuInnerContainer {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): MenuInnerContainer = {

    return new MenuInnerContainer(children)
  }
}
