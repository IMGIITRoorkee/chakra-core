package transplier.format.types

import transpiler.format.types.{RawType, FlexBoxType}
import transpiler.format.specs.{
  Component,
  ParentNodeComponent,
  LeafNodeComponent,
  IconTypography,
  TypographyText
}
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.utils.HtmlSafe
import transpiler.format.CustomException
import transpiler.format.specs.dynamicComponents.{Menu, MenuItem}

class MenuType(
    cssClasses: List[String]
) extends RawType(cssClasses) {

  def writeAccessibility(): Unit = {
    return ioWriter.puts(s"""
      <ul class="accessibility-hamburger">
        <li>
          <div>
            <button type="button" class="ABox" aria-label="Light mode" aria-pressed="true" onclick="contrast_light()"><span aria-hidden="true">A</span></button>
            <button type="button" class="ABoxFilled" aria-label="Dark mode" aria-pressed="false" onclick="contrast_dark()"><span aria-hidden="true">A</span></button>
          </div>
        </li>
        <li>
          <div class="sizechange">
            <button type="button" class="small" aria-label="Smaller text" aria-pressed="false">
              <img class="ui icon" data-icon="text_small" alt="" />
            </button>
            <button type="button" class="medium" aria-label="Default text size" aria-pressed="true">
              <img class="ui icon" data-icon="text_medium" alt="" />
            </button>
            <button type="button" class="big" aria-label="Larger text" aria-pressed="false">
              <img class="ui icon" data-icon="text_big" alt="" />
            </button>
          </div>
        </li>
        <li class="language">
          <a>&#x0939;&#x093F;&#x0928;&#x094D;&#x0926;&#x0940;</a>&#9474;<a>Eng</a>
        </li>
      </ul>""")
  }

  override def writeBody(component: Component): Unit = {

    component match {
      case parentNode: ParentNodeComponent => {
        parentNode.getChildren.foreach { child =>
          {
            child.rawType match {
              case Some(flexBoxType: FlexBoxType) => {
                flexBoxType.writeHeader(child)
                flexBoxType.writeBody(child)
                writeAccessibility()
                ioWriter.inc
                ioWriter.inc
                flexBoxType.writeFooter()
              }
              case Some(typObj) => typObj.write(child)
              case None =>
                throw CustomException(
                  s"Type Object Not found for ${child.componentName}"
                )
            }
          }

        }
      }

      case leafNode: LeafNodeComponent =>

    }

  }
}
class MenuItemType(
    cssClasses: List[String]
) extends RawType(cssClasses) {
  def ulTag = "ul"

  def getLink(component: Component): String = {
    component match {
      case menuItem: MenuItem => menuItem.link
      case _ => throw new CustomException("Error parsing link for MenuItem")
    }
  }

  override def writeBody(component: Component): Unit = {
    val menuItem = component match {
      case menuItemSpec: MenuItem => menuItemSpec
      case _ => throw new CustomException("Invalid spec for MenuItem")
    }
    var menuItems: Seq[Component] =
      for ((x, i) <- menuItem.getChildren.zipWithIndex if i >= 1) yield x

    requireChildren(menuItem, 1)
    val menuLink = menuItem.getChildren(0);
    menuLink match {
      case linkSpec @ (_: TypographyText | _: IconTypography) => {
        ioWriter.puts(s"<a href=\"${HtmlSafe.urlAttr(getLink(menuItem))}\">")
        ioWriter.inc
        linkSpec.rawType.get.write(menuLink)
        ioWriter.puts(s"</a>")
      }
      case other =>
        throw CustomException(
          s"<MenuItem> must start with <TypographyText> or <IconTypography>, found <${other.componentName}>"
        )
    }

    if (!menuItems.isEmpty) {
      ioWriter.puts(s"<$ulTag>")
      ioWriter.inc
      menuItems.foreach { item =>
        {
          item.rawType match {
            case Some(menuItemType: MenuItemType) => {
              menuItemType.write(item)
            }
            case _ => throw new CustomException("Invalid child for MenuItem")
          }
        }
      }
      ioWriter.puts(s"</$ulTag>")
      ioWriter.inc
    }
  }
}
