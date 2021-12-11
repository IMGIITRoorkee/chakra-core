package transpiler.format.types

import transpiler.format.StringLanguageOutputWriter
import transpiler.format.specs.ParentNodeComponent

abstract class ContainerType() extends RawType {

  def styleClass: String = ???

}

import transpiler.format.specs.FullWidthContainer

class FullWidthContainerType() extends ContainerType {

  override def styleClass: String = "ui full-width-container"

  override def writeHeader(ioWriter: StringLanguageOutputWriter): Unit = {
    ioWriter.puts(s"<div class=ui full-width-container>")
  }

  override def writeFooter(ioWriter: StringLanguageOutputWriter): Unit = {
    ioWriter.puts(s"</div>")
  }

  override def writeHtml(
      ioWriter: StringLanguageOutputWriter,
      innerHtml: String
  ): Unit = {
    ioWriter.puts(innerHtml)
  }

}
