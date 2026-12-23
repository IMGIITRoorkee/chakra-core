package transpiler.format.types

import transpiler.format.types.RawType
import transpiler.format.specs.{Component, HTML, Head, Meta}

import transpiler.format.utils.{
  StringLanguageOutputWriter => ioWriter,
  SpecUtils => utils
}
import transpiler.format.utils.HtmlSafe
import transpiler.format.CustomException

class HTMLType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def htmlTag: String = "html"

  override def writeHeader(component: Component): Unit = {

    ioWriter.puts("<!DOCTYPE html>")
    component match {
      case htmlSpec: HTML =>
        ioWriter.puts(s"<$htmlTag lang=\"${HtmlSafe.attr(htmlSpec.lang)}\">")
      case other => unexpected(other)
    }

  }

  override def write(component: Component): Unit = {

    writeHeader(component)
    ioWriter.inc
    writeBody(component)
    writeText(component.getInnerText)
    utils.importJS(utils.js -- utils.headJs)
    ioWriter.dec
    writeFooter()
  }

}

// The theme is set on html before paint. A body theme would shadow its colour variables.
class BodyType(cssClasses: List[String]) extends RawType(cssClasses.filterNot(_ == "light")) {

  override def htmlTag: String = "body"

}

class HeadType(cssClasses: List[String]) extends RawType(cssClasses) {
  override def htmlTag: String = "head"

  override def write(component: Component): Unit = {
    writeHeader(component)
    ioWriter.inc
    writeBody(component)
    utils.importJS(utils.headJs)
    utils.importCSS(utils.css)
    component match {
      case headComponent: Head => {
        ioWriter.puts(s"""
        <title>${HtmlSafe.text(headComponent.title)}</title>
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

  def makeAttribString(metaSpec: Meta): String =
    Seq(
      "charset" -> metaSpec.charset,
      "name" -> metaSpec.name,
      "property" -> metaSpec.property,
      "content" -> metaSpec.content,
      "http-equiv" -> metaSpec.httpEquiv
    ).collect {
      case (attrib, value) if value.nonEmpty => s"$attrib=\"${HtmlSafe.attr(value)}\""
    }.mkString(" ")

  override def writeHeader(component: Component): Unit = {

    component match {
      case metaSpec: Meta =>
        ioWriter.puts(
          s"<$htmlTag ${makeAttribString(metaSpec)} />"
        )
      case other => unexpected(other)
    }

  }

  override def writeFooter(): Unit = {}

}