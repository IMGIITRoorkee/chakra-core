package transpiler.format.types

import transpiler.format.types.RawType
import transpiler.format.specs.{Component, ProfilePlaceholder}
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}

class ProfilePlaceholderType(cssClasses: List[String])
    extends RawType(cssClasses: List[String]) {

  override def writeHeader(component: Component): Unit = {
    component match {
      case profilePlaceholderSpec: ProfilePlaceholder => {
        ioWriter.puts(
          s"<$htmlTag class=\"${cssClasses.filter(p => p != null && !p.equals("")).mkString(" ")}\" onclick=\"window.open('${profilePlaceholderSpec.link}')\">"
        )
      }
      case other => unexpected(other)
    }
  }

}
