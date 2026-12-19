package transpiler.format.types

import transpiler.format.types.RawType
import transpiler.format.specs.{Component, ProfilePlaceholder}
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.utils.HtmlSafe

class ProfilePlaceholderType(cssClasses: List[String])
    extends RawType(cssClasses: List[String]) {

  override def writeHeader(component: Component): Unit = {
    component match {
      case profilePlaceholderSpec: ProfilePlaceholder => {
        ioWriter.puts(
          s"<$htmlTag class=\"${HtmlSafe.classAttr(cssClasses)}\" onclick=\"window.open('${HtmlSafe.scriptUrlAttr(profilePlaceholderSpec.link)}')\">"
        )
      }
      case other => unexpected(other)
    }
  }

}
