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
                        <div class="ABox" onclick="contrast_light()">
                            <svg width="10" height="11" viewBox="0 0 10 11" fill="none"
                                xmlns="http://www.w3.org/2000/svg">
                                <path
                                    d="M6.608 7.276L5.033 3.195C4.98633 3.07367 4.93733 2.93367 4.886 2.775C4.83467 2.61167 4.78567 2.439 4.739 2.257C4.641 2.635 4.54067 2.95 4.438 3.202L2.863 7.276H6.608ZM9.436 11H8.386C8.26467 11 8.16667 10.9697 8.092 10.909C8.01733 10.8483 7.96133 10.7713 7.924 10.678L6.986 8.256H2.485L1.547 10.678C1.519 10.762 1.46533 10.8367 1.386 10.902C1.30667 10.9673 1.20867 11 1.092 11H0.042L4.053 0.968999H5.425L9.436 11Z"
                                    fill="black" />
                            </svg>
                        </div>
                        <div class="ABoxFilled" onclick="contrast_dark()">
                            <svg width="10" height="11" viewBox="0 0 10 11" fill="none"
                                xmlns="http://www.w3.org/2000/svg">
                                <path
                                    d="M6.608 7.276L5.033 3.195C4.98633 3.07367 4.93733 2.93367 4.886 2.775C4.83467 2.61167 4.78567 2.439 4.739 2.257C4.641 2.635 4.54067 2.95 4.438 3.202L2.863 7.276H6.608ZM9.436 11H8.386C8.26467 11 8.16667 10.9697 8.092 10.909C8.01733 10.8483 7.96133 10.7713 7.924 10.678L6.986 8.256H2.485L1.547 10.678C1.519 10.762 1.46533 10.8367 1.386 10.902C1.30667 10.9673 1.20867 11 1.092 11H0.042L4.053 0.968999H5.425L9.436 11Z"
                                    fill="white" />
                            </svg>
                        </div>
                    </div>
                </li>

                <li>
                    <div class="sizechange">
                        <div class="small">
                            <img class="ui icon" data-icon="text_small" />
                        </div>
                        <div class="medium">
                            <img class="ui icon" data-icon="text_medium" />
                        </div>
                        <div class="big">
                            <img class="ui icon" data-icon="text_big" />
                        </div>
                    </div>
                </li>
                <li class="language">
                    <a>&#x0939;&#x093F;&#x0928;&#x094D;&#x0926;&#x0940;</a>&#9474;<a>Eng</a>
                </li>
            </ul>""")
  }

  def writeContact(): Unit = {
    return ioWriter.puts(s"""
       <ul class="contact">
        <li><a href="https://iitr.ac.in/calendar/">Calendar</a></li>
        <li><a href="https://iitr.ac.in/Institute/Contact%20Us.html">Contact Us</a></li>
        <li><a href="https://iitr.ac.in/support/td/">Directory</a></li>
        <li><a href="https://newwebmail.iitr.ac.in/">Webmail</a></li>
       </ul>
      """)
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
                writeContact()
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

    val menuLink = menuItem.getChildren(0);
    menuLink match {
      case linkSpec @ (_: TypographyText | _: IconTypography) => {
        ioWriter.puts(s"<a href=\"${getLink(menuItem)}\">")
        ioWriter.inc
        linkSpec.rawType.get.write(menuLink)
        ioWriter.puts(s"</a>")
      }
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
