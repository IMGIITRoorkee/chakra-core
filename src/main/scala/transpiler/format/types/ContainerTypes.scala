package transpiler.format.types

import transpiler.format.StringLanguageOutputWriter
import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.CustomException

abstract class ContainerType() extends RawType {

  def styleClass: String = ???

}

import transpiler.format.specs.FullWidthContainer

class FullWidthContainerType() extends ContainerType {

  override def styleClass: String = "ui full-width-container"

  override def writeHeader(ioWriter: StringLanguageOutputWriter): Unit = {
    ioWriter.puts(s"<div class=\"${styleClass}\">")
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

class SixtyFortyContainerType() extends ContainerType {

  override def styleClass: String = "ui sixty-forty-container"

  override def writeHeader(ioWriter: StringLanguageOutputWriter): Unit = {
    ioWriter.puts(s"<div class=\"${styleClass}\">")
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

  override def write(
      ioWriter: StringLanguageOutputWriter,
      component: Component
  ): Unit = {

    writeHeader(ioWriter)

    ioWriter.inc

    ioWriter.puts(s"<div class=\"first\">")
    ioWriter.inc
    component match {
      case parentComponent: ParentNodeComponent => {
        var child = parentComponent.getChildren(0)
        child.rawType match {
          case Some(typObj) => typObj.write(ioWriter, child)
          case None         => throw CustomException("Type Object Not found")
        }

        ioWriter.dec
        ioWriter.puts("</div>")
        ioWriter.puts(s"<div class=\"second\">")
        ioWriter.inc

        child = parentComponent.getChildren(1)
        child.rawType match {
          case Some(typObj) => typObj.write(ioWriter, child)
          case None         => throw CustomException("Type Object Not found")
        }
        ioWriter.dec
        ioWriter.puts("</div>")


      }
    }

    ioWriter.dec

    writeFooter(ioWriter)

  }

}

class FortySixtyContainerType() extends ContainerType {

  override def styleClass: String = "ui forty-sixty-container"

  override def writeHeader(ioWriter: StringLanguageOutputWriter): Unit = {
    ioWriter.puts(s"<div class=\"${styleClass}\">")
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

  override def write(
      ioWriter: StringLanguageOutputWriter,
      component: Component
  ): Unit = {

    writeHeader(ioWriter)

    ioWriter.inc

    ioWriter.puts(s"<div class=\"first\">")
    ioWriter.inc
    component match {
      case parentComponent: ParentNodeComponent => {
        var child = parentComponent.getChildren(0)
        child.rawType match {
          case Some(typObj) => typObj.write(ioWriter, child)
          case None         => throw CustomException("Type Object Not found")
        }

        ioWriter.dec
        ioWriter.puts("</div>")
        ioWriter.puts(s"<div class=\"second\">")
        ioWriter.inc

        child = parentComponent.getChildren(1)
        child.rawType match {
          case Some(typObj) => typObj.write(ioWriter, child)
          case None         => throw CustomException("Type Object Not found")
        }
        ioWriter.dec
        ioWriter.puts("</div>")


      }
    }

    ioWriter.dec

    writeFooter(ioWriter)

  }

}
