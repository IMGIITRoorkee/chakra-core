package transpiler.format.types

import transpiler.format.types.RawType
import transpiler.format.specs.Component

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.utils.HtmlSafe
import transpiler.format.specs.Button
import transpiler.format.CustomException
import transpiler.format.specs.TextLink
import transpiler.format.specs.ButtonSpec
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.specs.{ArrowLink, Button}

class FloatingButtonType(cssClasses: List[String])
    extends RawType(cssClasses) {}

class ButtonType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def htmlTag: String = "a"

  override def writeHeader(component: Component) = {
    component match {
      case buttonSpec: Button =>
        ioWriter.puts(
          s"<$htmlTag href=\"${HtmlSafe.urlAttr(buttonSpec.link)}\" class=\"${HtmlSafe.classAttr(cssClasses)}\" >"
        )
      case other => unexpected(other)
    }
  }
}

class SimpleLinkType(cssClasses: List[String]) extends RawType(cssClasses) {
  override def writeBody(component: Component): Unit = {

    component match {
      case textLinkSpec: TextLink => {
        ioWriter.puts(
          s"<a href=\"${HtmlSafe.urlAttr(textLinkSpec.link)}\" class=\"link-content\">"
        )
        ioWriter.puts(component.getInnerText)
        ioWriter.puts("</a>")
      }

      case arrowLinkSpec: ArrowLink => {
        ioWriter.puts(
          s"<a href=\"${HtmlSafe.urlAttr(arrowLinkSpec.link)}\" class=\"link-content\">"
        )
        ioWriter.puts(component.getInnerText)
        ioWriter.puts("</a>")
      }

      case _ =>
        throw CustomException(
          "TextLinkType write called by non-matching component"
        )

    }

  }

  override def writeText(innerText: String): Unit = {}

}

// TBD
class ArrowLinkType(cssClasses: List[String]) extends RawType(cssClasses) {
  override def write(component: Component): Unit = {
    writeHeader(component)
    ioWriter.inc
    component match {
      case buttonSpec: ArrowLink => {
        ioWriter.puts("<div class=\"arrow-link\">")
        ioWriter.inc
        ioWriter.puts(
          s"<a class=\"arrowlink-text\" href=\"${HtmlSafe.urlAttr(buttonSpec.link)}\">"
        )
        ioWriter.inc
        ioWriter.puts(
          s"<p>${buttonSpec.getInnerText}</p>"
        )
        ioWriter.dec
        ioWriter.puts("</a>")
        ioWriter.dec
        ioWriter.puts("</div>")
        ioWriter.puts("<img class=\"ui icon\" data-icon=\"arrow\" />")
      }
      case _ =>
        throw CustomException(
          "ArrowLinkType write called from non-ArrowLink component!"
        )
    }
    ioWriter.dec
    writeFooter()
  }
}

class MultiButtonType(cssClasses: List[String]) extends RawType(cssClasses) {}
