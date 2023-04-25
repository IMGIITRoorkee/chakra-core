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
    component match {
      case headComponent: Head => {
        ioWriter.puts(s"""
        <title>${headComponent.title}</title>
        <!-- Google tag (gtag.js) -->
        <script async src="https://www.googletagmanager.com/gtag/js?id=G-RC1ETXKLKQ"></script>
        <script>
          window.dataLayer = window.dataLayer || [];
          function gtag(){dataLayer.push(arguments);}
          gtag('js', new Date());
          gtag('config', 'G-RC1ETXKLKQ');
        </script>""")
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

  def makeAttribString(metaSpec: Meta): String = {
    var attribString = StringBuilder.newBuilder

    if (metaSpec.charset.equals("") == false) {
      attribString.append(s"charset=\"${metaSpec.charset}\"")
    }

    if (metaSpec.name.equals("") == false) {
      attribString.append(s"name=\"${metaSpec.name}\"")
    }

    if (metaSpec.property.equals("") == false) {
      attribString.append(s"property=\"${metaSpec.property}\"")
    }

    if (metaSpec.content.equals("") == false) {
      attribString.append(s"content=\"${metaSpec.content}\"")
    }

    if (metaSpec.httpEquiv.equals("") == false) {
      attribString.append(s"httpEquiv=\"${metaSpec.httpEquiv}\"")
    }

    attribString.toString()

  }

  override def writeHeader(component: Component): Unit = {

    component match {
      case metaSpec: Meta =>
        ioWriter.puts(
          s"<$htmlTag ${makeAttribString(metaSpec)} />"
        )
    }

  }

  override def writeFooter(): Unit = {}

}