package transpiler.format.specs.dynamicComponents

import org.json4s._
import org.json4s.jackson.JsonMethods._

import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}
import transpiler.format.types.RawType
import transplier.format.types.{MenuType, MenuItemType}
import transpiler.format.CustomException
import transpiler.format.XMLTree
import scala.collection.mutable.LinkedHashMap
import scala.collection.mutable.HashMap
import java.nio.charset.StandardCharsets.UTF_8
import java.util.Base64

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
      children: Seq[Component],
      menu: String
  ): Menu = {
    val link = utils.getAttrib(xmlNode, "link")
    val menu_json = new String(
      Base64.getDecoder().decode(menu),
      UTF_8
    )
    val xmlString = new StringBuilder
    xmlString.append(s"<FlexBox>")

    implicit val formats = org.json4s.DefaultFormats

    var menuList = parse(menu_json).extract[List[Map[String, Any]]]
    menuList.foreach { menuItem =>
      {
        menuItem.keys.foreach { title =>
          {
            utils.getStringFromResponse(
              utils.getStrMapFromResponse(menuItem, title),
              "hidden"
            ) match {
              case "True" =>
              case "False" => {
                xmlString.append(
                  getXMLForNode(
                    title,
                    utils.getStrMapFromResponse(menuItem, title)
                  )
                )
              }
            }
          }

        }
      }
    }

    xmlString.append(s"</FlexBox>")
    val xmlTree = XMLTree.fromString(xmlString.result())
    return new Menu(Seq(xmlTree.generateCompleteSpec()))
  }

  def getXMLForNode(
      title: String,
      fixedNodeMap: Map[String, Any]
  ): String = {
    val xmlString = new StringBuilder
    var parentNodeMap = fixedNodeMap
    val link = utils.getStringFromResponse(parentNodeMap, "link")
    parentNodeMap = parentNodeMap.-("link")

    xmlString.append(s"<MenuItem link=\"$link\">")

    parentNodeMap.isEmpty match {

      case false => {

        xmlString.append(s"""
          <IconTypography>
					  <TypographyText type="intro-text">
						  ${utils.getXMLSafeString(title)}
					  </TypographyText>
					  <Icon data-icon="dropdown"/>
				  </IconTypography>
        """)
        val submenu = utils.getListFromResponse(parentNodeMap, "sub_menu")
        submenu.foreach { menuMap =>
          {
            val subMenuMap = utils.getMapFromAny(menuMap)
            subMenuMap.keys.foreach { title =>
              {
                xmlString.append(
                  getXMLForNode(
                    title,
                    utils.getStrMapFromResponse(subMenuMap, title)
                  )
                )
              }
            }
          }
        }

      }

      case true => {
        xmlString.append(s"""
          <TypographyText type="intro-text">
						${utils.getXMLSafeString(title)}
					</TypographyText>
        """)
      }

    }

    xmlString.append(s"</MenuItem>")
    xmlString.result
  }
}

class MenuItem(
    children: Seq[Component],
    val link: String
) extends ParentNodeComponent(children) {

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
      children: Seq[Component]
  ): MenuItem = {
    val link = utils.getAttrib(xmlNode, "link")
    return new MenuItem(children, link)
  }

}
