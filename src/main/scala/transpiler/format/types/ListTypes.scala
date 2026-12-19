package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.{
  Component,
  ListItem,
  BulletedList,
  NoticeItem,
  EventItem
}
import transpiler.format.XMLTree

class ListItemType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def writeHeader(component: Component): Unit = {
    component match {
      case listItemSpec: ListItem =>
        ioWriter.puts(
          s"<$htmlTag class=\"${cssClasses
            .filter(p => p != null && !p.equals(""))
            .mkString(" ")}\" onclick=\"{window.location = '${listItemSpec.link}'}\">"
        )
      case other => unexpected(other)
    }
  }

}

class PublicationListItemType(cssClasses: List[String])
    extends RawType(cssClasses) {}

class NoticeItemType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def writeHeader(component: Component): Unit = {
    component match {
      case noticeItemSpec: NoticeItem => {
        ioWriter.puts(
          s"<$htmlTag class=\"${cssClasses
            .filter(p => p != null && !p.equals(""))
            .mkString(" ")}\" onclick=\"window.open('${noticeItemSpec.link}')\">"
        )
      }
      case other => unexpected(other)
    }

  }

}

class NoticeListType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def writeHeader(component: Component): Unit = {}
  override def writeFooter(): Unit = {}

}

class StudentListType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def writeHeader(component: Component): Unit = {}
  override def writeFooter(): Unit = {}

}

class AlumniListType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def writeHeader(component: Component): Unit = {}
  override def writeFooter(): Unit = {}

}

class FacultyListType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def writeHeader(component: Component): Unit = {}

  override def writeFooter(): Unit = {}
}

class EventItemType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def writeHeader(component: Component): Unit = {
    super.writeHeader(component)

    component match {
      case eventItemSpec: EventItem => {
        ioWriter.inc
        ioWriter.puts(
          s"<div class=\"event-item\" onclick=\"window.open('${eventItemSpec.link}')\">"
        )
        ioWriter.inc

        ioWriter.puts("<div class=\"date\">")
        ioWriter.inc
        ioWriter.puts(
          s"<div class=\"ui section-heading\">${eventItemSpec.day}</div>"
        )
        ioWriter.puts(
          s"<div class=\"ui sub-heading\">${eventItemSpec.month}</div>"
        )
        ioWriter.dec
        ioWriter.puts("</div>")

        ioWriter.dec

      }
      case other => unexpected(other)
    }

  }

  override def writeFooter(): Unit = {
    ioWriter.puts("</div>")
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
      case other => unexpected(other)
    }

  }

}

class NumberedListType(cssClasses: List[String]) extends ListType(cssClasses) {}

class PublicationListType(cssClasses: List[String])
    extends ListType(cssClasses) {}
