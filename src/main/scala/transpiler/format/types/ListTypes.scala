package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.CustomException

abstract class ListItemType() extends RawType {
  override def writeFooter(): Unit = {
    ioWriter.puts(s"</div>")
  }

  override def writeText(
      innerText: String
  ): Unit = {
    ioWriter.puts(innerText)
  }

  override def write(
      component: Component
  ): Unit = {

    writeHeader()

    ioWriter.inc

    ioWriter.puts(s"<div class=\"title\">")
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
        ioWriter.puts(s"<div class=\"description\">")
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

class BasicListItemType() extends ListItemType {
  override def styleClass: String = "listItem"

  override def writeHeader(): Unit = {
    ioWriter.puts(s"<div class=\"${styleClass}\">")
  }
}

abstract class ListType() extends RawType {
  override def writeFooter(): Unit = {
    ioWriter.puts(s"</div>")
  }

  override def writeText(
      innerText: String
  ): Unit = {
    ioWriter.puts(innerText)
  }

}

class BasicListType() extends ListType {
  override def styleClass: String = "ui list"

  override def writeHeader(): Unit = {
    ioWriter.puts(s"<div class=\"${styleClass}\">")
  }
}
