package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.specs.dynamicComponents.NoticeList
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class NoticeListSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  private def renderNotices(notices: List[Any]): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val spec = XMLTree.fromString(NoticeList.getNoticeListXML(notices)).generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  private val sampleNotices = List(
    Map[String, Any](
      "uploader" -> "Academic Office",
      "dateModified" -> "2026-12-01",
      "title" -> "Spring Semester Registration",
      "noticeLink" -> "https://example.org/notices/1"
    ),
    Map[String, Any](
      "uploader" -> "Examination Cell",
      "dateModified" -> "2026-12-10",
      "title" -> "End Term Schedule",
      "noticeLink" -> "https://example.org/notices/2"
    )
  )

  "NoticeList" should "render uploader, date, title, and link for every notice" in {
    val html = renderNotices(sampleNotices)
    html should include("Academic Office")
    html should include("2026-12-01")
    html should include("Spring Semester Registration")
    html should include("window.open('https://example.org/notices/1')")
    html should include("Examination Cell")
    html should include("2026-12-10")
    html should include("End Term Schedule")
    html should include("window.open('https://example.org/notices/2')")
    html.indexOf("Spring Semester Registration") should be < html.indexOf("End Term Schedule")
  }

  it should "render notices with missing and null fields" in {
    val notices = List(
      Map[String, Any](
        "title" -> null,
        "noticeLink" -> null
      ),
      Map[String, Any](
        "uploader" -> "Dean Office",
        "title" -> "Holiday Notice"
      )
    )
    val html = renderNotices(notices)
    html should include("window.open('')")
    html should include("Dean Office")
    html should include("Holiday Notice")
  }

  it should "escape ampersands and angle brackets in notice text and links" in {
    val notices = List(
      Map[String, Any](
        "uploader" -> "R&D <Admin>",
        "dateModified" -> "2026-12-15",
        "title" -> "Grants & Awards <2027>",
        "noticeLink" -> "https://example.org/notice?a=1&b=2"
      )
    )
    val html = renderNotices(notices)
    html should include("R&amp;D &lt;Admin&gt;")
    html should include("Grants &amp; Awards &lt;2027&gt;")
    html should not include "<Admin>"
    html should not include "<2027>"
    html should include("window.open('https://example.org/notice?a=1&amp;b=2')")
  }

  it should "render an empty list container when there are no notices" in {
    val html = renderNotices(Nil)
    html should include("list-bluebg")
    html should not include "notice-item"
    html should not include "window.open("
  }
}
