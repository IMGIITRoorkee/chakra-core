package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.{Component, ImageSpec, FluidImageSpec, Icon}
import transpiler.format.CustomException
import transpiler.format.specs.SocialIcon

abstract class AbstractImageType(cssClasses: List[String])
    extends RawType(cssClasses)

class ImageType(cssClasses: List[String])
    extends AbstractImageType(cssClasses) {
  override def writeHeader(component: Component): Unit = {

    super.writeHeader(component)
    ioWriter.inc
    component match {
      case imageSpec: ImageSpec =>
        ioWriter.puts(
          s"<img src=\"${imageSpec.src}\" alt=\"${imageSpec.alt}\" />"
        )
    }
    ioWriter.dec
  }
}
class FluidImageType(cssClasses: List[String])
    extends RawType(cssClasses) {

      override def writeHeader(component: Component) = {
        super.writeHeader(component)
        ioWriter.inc
        component match {
          case fluidSpec: FluidImageSpec => 
            ioWriter.puts(
              s"<img src=\"${fluidSpec.src}\" alt=\"${fluidSpec.alt}\" />"
            )
        }
        ioWriter.dec
      }
    }

class IconType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def htmlTag: String = "img"

  override def writeHeader(component: Component) = {
    component match {
      case iconSpec: Icon =>
        ioWriter.puts(
          s"<$htmlTag data-icon=\"${iconSpec.dataIcon}\" height=\"${iconSpec.dataIconSize}\" width=\"${iconSpec.dataIconSize}\" class=\"${cssClasses
            .filter(p => p != null && !p.equals(""))
            .mkString(" ")}\" >"
        )
    }
  }
}

class SocialIconType(cssClasses: List[String]) extends RawType(cssClasses) {
  override def htmlTag: String = "a"
  override def writeHeader(component: Component) = {
    component match {
      case iconSpec: SocialIcon =>
        ioWriter.puts(
          s"<$htmlTag href=\"${iconSpec.link}\" class=\"${cssClasses
            .filter(p => p != null && !p.equals(""))
            .mkString(" ")}\" >"
        )
    }
  }
}
