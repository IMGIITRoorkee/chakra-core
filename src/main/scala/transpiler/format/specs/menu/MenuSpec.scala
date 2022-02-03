package transpiler.format.specs.menu

import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}
import transpiler.format.types.RawType
import transplier.format.types.menu._
import transpiler.format.CustomException
import transpiler.format.XMLTree

class Menu(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "Menu"
  override def validChildren: Seq[String] = Seq("FlexBox")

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
class MenuItem(
    children: Seq[Component],
    val link: String,
    innerText: String
) extends ParentNodeComponent(children, innerText) {

  override def componentName = "MenuItem"
  override def validChildren: Seq[String] =
    Seq("IconTypography", "MenuItem", "TypographyText")

  override def rawType: Option[RawType] = Some(
    new MenuItemType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object MenuItem {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): MenuItem = {
    val link = utils.getAttrib(xmlNode, "link")
    return new MenuItem(children, link, innerText)
  }
}
