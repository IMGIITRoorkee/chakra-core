package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.CustomException

class FlexBoxType() extends RawType {
  override def styleClass: String = "ui flexbox"

  override def writeHeader(): Unit = {
    ioWriter.puts(s"<div class=\"${styleClass}\">")
  }

  override def writeFooter(): Unit = {
    ioWriter.puts(s"</div>")
  }

  override def writeText(
      innerText: String
  ): Unit = {
    ioWriter.puts(innerText)
  }

}
