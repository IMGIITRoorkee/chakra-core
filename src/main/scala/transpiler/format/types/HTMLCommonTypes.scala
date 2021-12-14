package transpiler.format.types

import transpiler.format.types.RawType
import transpiler.format.specs.{Component, HTML}

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
class HTMLType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def htmlTag: String = "html"

  override def writeHeader(component: Component): Unit = {

    var htmlComponent: HTML = component.asInstanceOf[HTML]
    ioWriter.puts("<!DOCTYPE html>")
    // The structure of transpiler makes ir difficult for incorrect cast.
    // So which method should be preferred? TypeCast or case match?
    component match {
      case htmlSpec: HTML =>
        ioWriter.puts(s"<$htmlTag lang=\"${htmlSpec.lang}\">")
    }

  }

}

class BodyType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def htmlTag: String = "body"

}
