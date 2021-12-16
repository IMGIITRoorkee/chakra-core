package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.{
  ParentNodeComponent,
  Component,
  BulletedList,
  BulletedListItem
}
import transpiler.format.CustomException

abstract class ListItemType(cssClasses: List[String])
    extends RawType(cssClasses) {

  override def write(
      component: Component
  ): Unit = {

    writeHeader(component)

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

class BasicListItemType(cssClasses: List[String])
    extends ListItemType(cssClasses) {}

abstract class ListType(cssClasses: List[String]) extends RawType(cssClasses) {}

class BasicListType(cssClasses: List[String]) extends ListType(cssClasses) {}

class BlueBasicListType(cssClasses: List[String])
    extends ListType(cssClasses) {}

class BulletedListType(cssClasses: List[String]) extends ListType(cssClasses) {

  override def writeHeader(component: Component): Unit = {

    component match {
      case bulletedListSpec: BulletedList =>
        ioWriter.puts(s"<$htmlTag class=\"${cssClasses
          .filter(p => p != null && !p.equals(""))
          .mkString(" ")}\" data-icon=\"${bulletedListSpec.dataIcon}\"  >")
    }

  }

}

class BulletedListItemType(cssClasses: List[String])
    extends RawType(cssClasses) {}
