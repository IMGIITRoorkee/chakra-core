package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.{Component, BulletedList, NoticeItem}

class ListItemType(cssClasses: List[String]) extends RawType(cssClasses) {}

class NoticeItemType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def writeHeader(component: Component): Unit = {
    super.writeHeader(component)
    component match {
      case noticeItemSpec: NoticeItem => {
        ioWriter.inc
        ioWriter.puts(
          s"<a class=\"notice-item\" href=\"${noticeItemSpec.link}\" >"
        )
      }
    }

  }

  override def writeFooter(): Unit = {
    ioWriter.puts("</a>")
    ioWriter.dec
    super.writeFooter()
  }

}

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

class NumberedListType(cssClasses: List[String]) extends ListType(cssClasses) {}

class PublicationListType(cssClasses: List[String])
    extends ListType(cssClasses) {}
