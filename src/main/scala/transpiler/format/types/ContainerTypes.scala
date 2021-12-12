package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.CustomException

abstract class ContainerType() extends RawType {

  override def writeFooter(): Unit = {
    ioWriter.puts(s"</div>")
  }

  override def writeText(
      innerText: String
  ): Unit = {
    ioWriter.puts(innerText)
  }

}

abstract class DividedContainerType() extends ContainerType {
  override def write(
      component: Component
  ): Unit = {

    writeHeader()

    ioWriter.inc

    ioWriter.puts(s"<div class=\"first\">")
    ioWriter.inc
    component match {
      case parentComponent: ParentNodeComponent => {
        var child = parentComponent.getChildren(0)
        child.rawType match {
          case Some(typObj) => typObj.write(child)
          case None         => throw CustomException("Type Object Not found")
        }

        ioWriter.dec
        ioWriter.puts("</div>")
        ioWriter.puts(s"<div class=\"second\">")
        ioWriter.inc

        child = parentComponent.getChildren(1)
        child.rawType match {
          case Some(typObj) => typObj.write(child)
          case None         => throw CustomException("Type Object Not found")
        }
        ioWriter.dec
        ioWriter.puts("</div>")

      }
    }

    ioWriter.dec

    writeFooter()

  }

}

class FullWidthContainerType() extends ContainerType {

  override def styleClass: String = "ui full-width-container"

  override def writeHeader(): Unit = {
    ioWriter.puts(s"<div class=\"${styleClass}\">")
  }

}

class HalfWidthContainerType() extends DividedContainerType {

  override def styleClass: String = "ui half-width-container"

  override def writeHeader(): Unit = {
    ioWriter.puts(s"<div class=\"${styleClass}\">")
  }

}

class SixtyFortyContainerType() extends DividedContainerType {

  override def styleClass: String = "ui sixty-forty-container"

  override def writeHeader(): Unit = {
    ioWriter.puts(s"<div class=\"${styleClass}\">")
  }

}

class FortySixtyContainerType() extends DividedContainerType {

  override def styleClass: String = "ui forty-sixty-container"

  override def writeHeader(): Unit = {
    ioWriter.puts(s"<div class=\"${styleClass}\">")
  }

}

class EightyTwentyContainerType() extends DividedContainerType {
  override def styleClass: String = "ui eighty-twenty-container"

  override def writeHeader(ioWriter: StringLanguageOutputWriter): Unit = {
    ioWriter.puts(s"<div class=\"${styleClass}\">")
  }

}

class TwentyEightyContainerType() extends DividedContainerType {
  override def styleClass: String = "ui twenty-eighty-container"

  override def writeHeader(ioWriter: StringLanguageOutputWriter): Unit = {
    ioWriter.puts(s"<div class=\"${styleClass}\">")
  }

}


