package transpiler.format.types

import transpiler.format.types.RawType
import transpiler.format.specs.{Component, HTML, Head, Meta}

import transpiler.format.utils.{
  StringLanguageOutputWriter => ioWriter,
  SpecUtils => utils
}
import transpiler.format.CustomException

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

  override def write(component: Component): Unit = {

    writeHeader(component)
    ioWriter.inc
    writeBody(component)
    writeText(component.getInnerText)
    utils.importJS(utils.js)
    ioWriter.dec
    writeFooter()
  }

}

class BodyType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def htmlTag: String = "body"

}

class HeadType(cssClasses: List[String]) extends RawType(cssClasses) {
  override def htmlTag: String = "head"

  override def write(component: Component): Unit = {
    writeHeader(component)
    ioWriter.inc
    writeBody(component)
    utils.importCSS(utils.css)
    println(utils.css)
    component match {
      case headComponent: Head => {
        ioWriter.puts(s"<title>${headComponent.title}</title>")
      }
      case _ =>
        throw CustomException("HeadType write called from non-Head component!")
    }
    ioWriter.dec
    writeFooter()
  }
}

class MetaType(cssClasses: List[String]) extends RawType(cssClasses) {
  override def htmlTag: String = "meta"

  override def writeHeader(component: Component): Unit = {

    component match {
      case metaSpec: Meta =>
        ioWriter.puts(
          s"<$htmlTag charset=\"${metaSpec.charset}\" content=\"${metaSpec.content}\" http-equiv=\"${metaSpec.httpEquiv}\" name=\"${metaSpec.name}\" >"
        )
    }

  }

  override def writeFooter(): Unit = {}

}
