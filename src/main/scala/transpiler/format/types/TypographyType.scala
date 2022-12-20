package transpiler.format.types

import transpiler.format.specs.{Component, TypographyLink, TypographyText}
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}

abstract class TypographyType(cssClasses: List[String], id: String = "")
    extends RawType(cssClasses, id) {}

class TypographyTextType(cssClasses: List[String], id: String = "")
    extends TypographyType(cssClasses, id) {

  override def writeHeader(component: Component): Unit = {
    component match {
      case typographySpec: TypographyText => {
        if (typographySpec.link.equals("")) {
          ioWriter.puts(
            s"<$htmlTag class=\"${cssClasses
              .filter(p => p != null && !p.equals(""))
              .mkString(" ")} ${typographySpec.alignment}\" >"
          )
        } else {
          ioWriter.puts(
            s"<$htmlTag class=\"${cssClasses
              .filter(p => p != null && !p.equals(""))
              .mkString(" ")}\" onclick=\"window.open('${typographySpec.link}')\">"
          )
        }

      }
    }
  }

}

class TypographyLinkType(cssClasses: List[String])
    extends TypographyType(cssClasses) {

  override def htmlTag: String = "a"

  override def writeHeader(component: Component): Unit = {
    component match {
      case typographyLinkSpec: TypographyLink =>
        ioWriter.puts(
          s"<$htmlTag href=\"${typographyLinkSpec.href}\" class=\"${cssClasses
            .filter(p => p != null && !p.equals(""))
            .mkString(" ")}\" >"
        )
    }
  }

}

class IconTypographyType(cssClasses: List[String])
    extends RawType(cssClasses) {}
