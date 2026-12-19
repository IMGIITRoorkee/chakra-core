package transpiler.format.types

import java.net.URLDecoder
import java.nio.charset.StandardCharsets.UTF_8

import scala.util.Try

import transpiler.format.specs.{Component, Iframe}
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.utils.HtmlSafe

class IframeType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def htmlTag: String = "iframe"

  override def writeHeader(component: Component): Unit = {
    component match {
      case iframeSpec: Iframe =>
        ioWriter.puts(
          s"<$htmlTag class=\"${HtmlSafe.classAttr(cssClasses)}\" src=\"${HtmlSafe.urlAttr(iframeSpec.src)}\" height=\"${HtmlSafe.attr(iframeSpec.height)}\" title=\"${HtmlSafe.attr(iframeSpec.title)}\" loading=\"lazy\">"
        )
      case other => unexpected(other)
    }
  }

  // Most mobile browsers leave a PDF iframe blank, so the library CSS swaps it for this link on small screens.
  override def write(component: Component): Unit = {
    super.write(component)
    component match {
      case iframeSpec: Iframe if isPdf(iframeSpec.src) =>
        ioWriter.puts(
          s"<a class=\"ui button iframe-pdf-link\" href=\"${HtmlSafe.urlAttr(iframeSpec.src)}\" target=\"_blank\" rel=\"noopener\">Open PDF: ${HtmlSafe.text(pdfName(iframeSpec))}</a>"
        )
      case _ =>
    }
  }

  private def pdfPath(src: String): String =
    src.takeWhile(c => c != '?' && c != '#')

  private def isPdf(src: String): Boolean =
    pdfPath(src).toLowerCase.endsWith(".pdf")

  // A malformed escape such as a bare "%" keeps the raw file name; "+" is literal in a path.
  private def pdfName(iframe: Iframe): String =
    if (iframe.title.trim.nonEmpty) iframe.title.trim
    else {
      val file = pdfPath(iframe.src).split('/').last.dropRight(".pdf".length)
      Try(URLDecoder.decode(file.replace("+", "%2B"), UTF_8)).getOrElse(file)
    }

}
