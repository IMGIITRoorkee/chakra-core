package transpiler.format.types

import transpiler.format.types.RawType
import transpiler.format.specs.Component

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.Button
import transpiler.format.CustomException
import transpiler.format.specs.TextLink
import transpiler.format.specs.ButtonSpec
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.specs.ArrowLink

abstract class ButtonType(cssClasses: List[String])
    extends RawType(cssClasses) {
  def writeLink(component: ButtonSpec, buttonCSSClass: String) {
    ioWriter.puts(s"<a href=\"${component.getLink}\">")
    ioWriter.inc
    ioWriter.puts(
      s"<button class=\"${buttonCSSClass}\">${component.getInnerText}</button>"
    )
    ioWriter.dec
    ioWriter.puts("</a>")
  }
}

class FloatingButtonType(cssClasses: List[String])
    extends RawType(cssClasses) {}

class BasicButtonType(cssClasses: List[String]) extends ButtonType(cssClasses) {
  override def write(component: Component): Unit = {
    writeHeader(component)
    ioWriter.inc
    component match {
      case buttonSpec: ButtonSpec => {
        writeLink(buttonSpec, "button-link")
      }
      case _ =>
        throw CustomException("XML base didnt have a proper parent component")
    }
    ioWriter.dec
    writeFooter()
  }
}

class InvertedButtonType(cssClasses: List[String])
    extends ButtonType(cssClasses) {
  override def write(component: Component): Unit = {
    writeHeader(component)
    ioWriter.inc
    component match {
      case buttonSpec: ButtonSpec => {
        writeLink(buttonSpec, "inverted-button-link")
      }
      case _ =>
        throw CustomException("XML base didnt have a proper parent component")
    }
    ioWriter.dec
    writeFooter()
  }
}

class TextLinkType(cssClasses: List[String]) extends ButtonType(cssClasses) {
  override def write(component: Component): Unit = {
    writeHeader(component)
    ioWriter.inc
    component match {
      case buttonSpec: TextLink => {
        ioWriter.puts(s"<a class=\"text-link\" href=\"${buttonSpec.link}\">")
        ioWriter.inc
        ioWriter.puts(
          s"<p>${buttonSpec.getInnerText}</p>"
        )
        ioWriter.dec
        ioWriter.puts("</a>")
      }
      case _ =>
        throw CustomException(
          "ButtonType write called from non-Button component!"
        )
    }
    ioWriter.dec
    writeFooter()
  }

}

// TBD
class ArrowLinkType(cssClasses: List[String]) extends ButtonType(cssClasses) {
  override def write(component: Component): Unit = {
    writeHeader(component)
    ioWriter.inc
    component match {
      case buttonSpec: ArrowLink => {
        ioWriter.puts("<div class=\"arrow-link\">")
        ioWriter.inc
        ioWriter.puts(
          s"<a class=\"arrowlink-text\" href=\"${buttonSpec.link}\">"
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

class MultiButtonType(cssClasses: List[String]) extends ButtonType(cssClasses) {
  override def write(component: Component): Unit = {
    writeHeader(component)
    ioWriter.inc
    component match {
      case parentComponent: ParentNodeComponent => {
        var child = parentComponent.getChildren(0)
        child match {
          case childButton: ButtonSpec => {
            ioWriter.puts("<span>")
            ioWriter.inc
            writeLink(childButton, "light-group-button-link")
            ioWriter.dec
            ioWriter.puts("</span>")
          }
        }

        child = parentComponent.getChildren(1)
        child match {
          case childButton: ButtonSpec => {
            ioWriter.puts("<span>")
            ioWriter.inc
            writeLink(childButton, "dark-group-button-link")
            ioWriter.dec
            ioWriter.puts("</span>")
          }
        }
      }
      case _ =>
        throw CustomException("MultiButton is a PrentNodeComponent!")
    }
    ioWriter.dec
    writeFooter()
  }
}
