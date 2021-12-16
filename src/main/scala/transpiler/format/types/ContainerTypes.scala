package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.CustomException

abstract class ContainerType(cssClasses: List[String])
    extends RawType(cssClasses) {}

abstract class DividedContainerType(cssClasses: List[String])
    extends ContainerType(cssClasses) {
  override def write(
      component: Component
  ): Unit = {

    writeHeader(component)

    ioWriter.inc

    ioWriter.puts(s"<div class=\"first\">")
    ioWriter.inc
    component match {
      case parentComponent: ParentNodeComponent => {
        var child = parentComponent.getChildren(0)
        child.rawType match {
          case Some(typObj) => typObj.write(child)
          case None         => throw CustomException("Type Object Not found")
        }

        ioWriter.dec
        ioWriter.puts("</div>")
        ioWriter.puts(s"<div class=\"second\">")
        ioWriter.inc

        child = parentComponent.getChildren(1)
        child.rawType match {
          case Some(typObj) => typObj.write(child)
          case None         => throw CustomException("Type Object Not found")
        }
        ioWriter.dec
        ioWriter.puts("</div>")

      }
    }

    ioWriter.dec

    writeFooter()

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

class TabsContainerType(cssClasses: List[String])
    extends ContainerType(cssClasses) {}

class NumberedCardContainerType(cssClasses: List[String])
    extends ContainerType(cssClasses) {}

class DescriptionCardContainerType(cssClasses: List[String])
    extends ContainerType(cssClasses) {}

class SocialIconContainerType(cssClasses: List[String])
    extends ContainerType(cssClasses) {}
