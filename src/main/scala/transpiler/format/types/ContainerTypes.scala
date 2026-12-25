package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.utils.HtmlSafe
import transpiler.format.specs.{
  ParentNodeComponent,
  Component,
  Content,
  TabContainer,
  Tab,
  DividedContainerSpec,
  FirstContainer,
  SecondContainer
}
import transpiler.format.CustomException

abstract class ContainerType(cssClasses: List[String])
    extends RawType(cssClasses) {}

abstract class DividedContainerType(cssClasses: List[String])
    extends ContainerType(cssClasses) {
  override def write(
      component: Component
  ): Unit = {

    writeHeader(component)

    component match {
      case dividedContainerSpec: DividedContainerSpec => {
        requireChildren(dividedContainerSpec, 2)

        ioWriter.inc

        var child = dividedContainerSpec.getChildren(0)
        writeChild(child)

        child = dividedContainerSpec.getChildren(1)
        writeChild(child)
        ioWriter.dec

      }
      case other => unexpected(other)
    }

    ioWriter.dec

    writeFooter()

  }

}

class FirstContainerType(cssClasses: List[String])
    extends ContainerType(cssClasses) {

  override def writeHeader(component: Component) = {
    component match {
      case firstContainerSpec: FirstContainer =>
        ioWriter.puts(
          s"<$htmlTag style=\"justify-content:${HtmlSafe.cssKeywordAttr(firstContainerSpec.verticalAlignment)};\" class=\"${HtmlSafe.classAttr(cssClasses)}\" >"
        )
      case other => unexpected(other)
    }
  }
}

class SecondContainerType(cssClasses: List[String])
    extends ContainerType(cssClasses) {

  override def writeHeader(component: Component) = {
    component match {
      case secondContainerSpec: SecondContainer =>
        ioWriter.puts(
          s"<$htmlTag style=\"justify-content:${HtmlSafe.cssKeywordAttr(secondContainerSpec.verticalAlignment)};\" class=\"${HtmlSafe.classAttr(cssClasses)}\" >"
        )
      case other => unexpected(other)
    }
  }
}

class FullWidthContainerType(cssClasses: List[String])
    extends ContainerType(cssClasses) {}

class HalfWidthContainerType(cssClasses: List[String])
    extends DividedContainerType(cssClasses) {}

class SixtyFortyContainerType(cssClasses: List[String])
    extends DividedContainerType(cssClasses) {}

class FortySixtyContainerType(cssClasses: List[String])
    extends DividedContainerType(cssClasses) {}

class EightyTwentyContainerType(cssClasses: List[String])
    extends DividedContainerType(cssClasses) {}

class TwentyEightyContainerType(cssClasses: List[String])
    extends DividedContainerType(cssClasses) {}

class TabContainerType(cssClasses: List[String])
    extends ContainerType(cssClasses) {

  // Making Tabs is somewhat of a pain since TabTitles are supposed to be linear (all tabs finish, then followed by contents) in HTML
  // but make more sense to group one tab title and content in XML. Overriding TabsContainer to deal with this.
  override def writeBody(component: Component): Unit = {
    ioWriter.puts(s"<div class=\"tabs\">")
    ioWriter.inc
    var contentList: List[Component] = List()

    component match {
      case tabsContainerSpec: TabContainer => {
        tabsContainerSpec.getChildren.foreach { child =>
          {
            child match {
              case tabsSpec: Tab => {
                RawType.writeWith(tabsSpec) { tabType =>
                  requireChildren(tabsSpec, 1)
                  tabType.write(tabsSpec)
                }
                contentList = contentList ++ List(tabsSpec.getChildren(0))
              }
              case stray =>
                throw CustomException(
                  s"<TabContainer> only takes <Tab> children, found <${stray.componentName}>"
                )
            }
          }
        }
        ioWriter.dec
        ioWriter.puts(s"</div>")
        ioWriter.puts(s"<div class=\"contents\">")
        ioWriter.inc
        contentList.foreach(writeChild)
        ioWriter.dec
        ioWriter.puts(s"</div>")

      }
      case other => unexpected(other)
    }

  }

}

class NumberedCardContainerType(cssClasses: List[String])
    extends ContainerType(cssClasses) {}

class DescriptionCardContainerType(cssClasses: List[String])
    extends ContainerType(cssClasses) {}

class SocialIconContainerType(cssClasses: List[String])
    extends ContainerType(cssClasses) {}
