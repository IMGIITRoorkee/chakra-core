package transpiler.format.types

import transpiler.format.specs.{Component, TypographyLink, TypographyText}
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.utils.HtmlSafe

abstract class TypographyType(cssClasses: List[String], id: String = "")
    extends RawType(cssClasses, id) {}

class TypographyTextType(cssClasses: List[String], id: String = "")
    extends TypographyType(cssClasses, id)
    with LinkWriter {

  // Heading styles become real headings; the library's reset keeps them looking like the div.
  override def htmlTag: String =
    if (cssClasses.exists(Set("section-heading", "section-heading-blue"))) "h2"
    else if (cssClasses.exists(Set("sub-heading", "sub-heading-blue"))) "h3"
    else "div"

  override def write(component: Component): Unit = {
    component match {
      case typographySpec: TypographyText if typographySpec.link.nonEmpty =>
        val look = "display:block;text-decoration:none"
        // A heading stays a heading, with the link inside it.
        if (htmlTag == "div") {
          writeLinked(typographySpec.link, cssClasses, newTab + style(look))(
            writeContent(component)
          )
        } else {
          ioWriter.puts(s"<$htmlTag class=\"${HtmlSafe.classAttr(cssClasses)}\">")
          writeLinked(
            typographySpec.link,
            Nil,
            newTab + style(s"$look;color:inherit"),
            plainTag = ""
          )(writeContent(component))
          writeFooter()
        }
      case _ => super.write(component)
    }
  }

  override def writeHeader(component: Component): Unit = {
    component match {
      case typographySpec: TypographyText => {
        val element: StringBuilder = new StringBuilder
        element.append(
          s"<$htmlTag class=\"${HtmlSafe.classAttr(cssClasses)} ${HtmlSafe.attr(typographySpec.alignment)}\""
        )
        id match {
          case "" =>
          case _ =>
            element.append(s" id=\"${HtmlSafe.attr(id)}\"")
        }
        element.append(s">")
        ioWriter.puts(element.result)
      }
      case other => unexpected(other)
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
          s"<$htmlTag href=\"${HtmlSafe.urlAttr(typographyLinkSpec.href)}\" class=\"${HtmlSafe.classAttr(cssClasses)}\" >"
        )
      case other => unexpected(other)
    }
  }

}

class IconTypographyType(cssClasses: List[String])
    extends RawType(cssClasses) {}
