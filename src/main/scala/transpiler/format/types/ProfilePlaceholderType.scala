package transpiler.format.types

import transpiler.format.types.RawType
import transpiler.format.specs.{Component, ProfilePlaceholder}

class ProfilePlaceholderType(cssClasses: List[String])
    extends RawType(cssClasses: List[String])
    with LinkWriter {

  override def write(component: Component): Unit = {
    component match {
      case profilePlaceholderSpec: ProfilePlaceholder =>
        writeLinked(
          profilePlaceholderSpec.link,
          cssClasses,
          newTab + style("text-decoration:none;color:inherit")
        )(writeContent(component))
      case other => unexpected(other)
    }
  }

}
