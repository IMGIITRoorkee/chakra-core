package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.{
  ParentNodeComponent,
  Component,
  NumberedCard,
  LeafNodeComponent,
  MiniImageCard
}
import transpiler.format.CustomException

abstract class CardType(cssClasses: List[String]) extends RawType(cssClasses) {}

class NumberedCardType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def write(
      component: Component
  ): Unit = {

    writeHeader(component)

    ioWriter.inc
    ioWriter.puts(s"<div class=\"heading\">")
    ioWriter.inc
    ioWriter.puts(s"<div class=\"number\">")
    ioWriter.puts("</div>")
    ioWriter.puts(s"<div class=\"ui numbered-card-title\">")

    component match {
      case numberCardSpec: NumberedCard => {
        ioWriter.puts(s"${numberCardSpec.title}")
        ioWriter.puts("</div>")
        ioWriter.dec
        ioWriter.puts("</div>")

        // Description
        var child = numberCardSpec.getChildren(0)
        child.rawType match {
          case Some(typObj) => typObj.write(child)
          case None         => throw CustomException("Type Object Not found")
        }
      }
    }

    ioWriter.dec

    writeFooter()
  }

}

class IconCardType(cssClasses: List[String]) extends CardType(cssClasses) {}

// This is the Type for InfoSpec, an intermediate Spec made for diferent cards such as Stats, Complete-info etc

class InfoType(cssClasses: List[String]) extends RawType(cssClasses) {}

// STATS CARD TYPE
class StatsCardType(cssClasses: List[String]) extends CardType(cssClasses) {}

// IMAGE CARD TYPE
class ImageCardType(cssClasses: List[String]) extends CardType(cssClasses) {}

// DEDSCRIPTION CARD TYPE
class DescriptionCardType(cssClasses: List[String])
    extends CardType(cssClasses) {}

// MINI IMAGE CARD TYPE (SPOTLIGHT)
class MiniImageCardType(cssClasses: List[String]) extends CardType(cssClasses) {
  override def writeBody(component: Component): Unit = {

    component match {
      case miniImageCardComponent: MiniImageCard => {
        var child = miniImageCardComponent.getChildren(0)
        child.rawType match {
          case Some(typObj) => typObj.write(child)
          case None =>
            throw CustomException(
              s"Type Object Not found for ${child.componentName}"
            )
        }

        ioWriter.puts(
          s"<div class=\"caption\">${miniImageCardComponent.caption}</div>"
        )
      }
      case _ =>
    }
  }
}
