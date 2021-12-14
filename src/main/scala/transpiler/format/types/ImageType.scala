package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.{Component, ImageSpec}
import transpiler.format.CustomException

abstract class AbstractImageType(cssClasses: List[String])
    extends RawType(cssClasses)

class ImageType(cssClasses: List[String])
    extends AbstractImageType(cssClasses) {

  override def writeHeader(component: Component): Unit = {

    super.writeHeader(component)
    ioWriter.inc
    component match {
      case imageSpec: ImageSpec =>
        ioWriter.puts(s"<img src=\"${imageSpec.src}\" />")
    }
    ioWriter.dec
  }
}
