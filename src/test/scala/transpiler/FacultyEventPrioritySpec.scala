package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.specs.dynamicComponents.FacultyProfile

class FacultyEventPrioritySpec extends AnyFlatSpec with Matchers {

  private def event(name: String, priority: Any): Map[String, Any] =
    Map("name" -> name, "country" -> "india", "startDate" -> "2024", "priority" -> priority)

  private def eventsXml(events: Map[String, Any]*): String =
    FacultyProfile.getMiscellaneousXML(Map("eventConferences" -> events.toList))

  "Faculty profile events" should "sort by numeric priority" in {
    val xml = eventsXml(event("Second", "2"), event("First", BigInt(1)))
    xml.indexOf("First") should be < xml.indexOf("Second")
  }

  they should "render events whose priority is missing, empty or not a number, after the rest" in {
    val xml = eventsXml(
      event("Blank", ""),
      event("Nulled", null),
      event("Wordy", "high"),
      event("Ranked", " 3 "),
      Map("name" -> "Absent", "country" -> "india", "startDate" -> "2024")
    )
    Seq("Ranked", "Blank", "Nulled", "Wordy", "Absent").foreach(name => xml should include(name))
    xml.indexOf("Ranked") should be < xml.indexOf("Blank")
  }
}
