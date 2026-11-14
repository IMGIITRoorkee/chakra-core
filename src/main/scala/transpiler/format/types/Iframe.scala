package transpiler.format.types

import transpiler.format.specs.{Component, Iframe}
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}

class IframeType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def htmlTag: String = "iframe"

  override def writeHeader(component: Component): Unit = {
    component match {
      case iframeSpec: Iframe =>
        ioWriter.puts(
          s"<$htmlTag class=\"${cssClasses
            .filter(p => p != null && !p.equals(""))
            .mkString(" ")}\" src=\"${iframeSpec.src}\" height=\"${iframeSpec.height}\" title=\"${iframeSpec.title}\" loading=\"lazy\">"
        )
    }
  }

}
