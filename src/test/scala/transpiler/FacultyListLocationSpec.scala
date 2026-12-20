package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.specs.dynamicComponents.FacultyList

class FacultyListLocationSpec extends AnyFlatSpec with Matchers {

  private def locationText(location: String): String =
    (scala.xml.XML.loadString(
      s"<Info>${FacultyList.getLocationString(location)}</Info>"
    ) \ "TypographyText").text

  "getLocationString" should "join IIT and Roorkee with a non-breaking space" in {
    locationText("Department Of Chemistry, IIT Roorkee") shouldEqual
      "Department Of Chemistry, IIT Roorkee"
  }

  it should "collapse any run of whitespace between IIT and Roorkee" in {
    locationText("Department Of Chemistry, IIT \n  Roorkee") shouldEqual
      "Department Of Chemistry, IIT Roorkee"
  }

  it should "match regardless of case and keep the original casing" in {
    locationText("Deptt. of Chemistry, iit ROORKEE") shouldEqual
      "Deptt. of Chemistry, iit ROORKEE"
  }

  it should "leave other spaces breakable" in {
    locationText("Department Of Chemistry, IIT Roorkee") should include(
      "Department Of Chemistry, "
    )
  }

  it should "leave locations without IIT Roorkee unchanged" in {
    locationText("Deptt. of Chemistry, IITR") shouldEqual "Deptt. of Chemistry, IITR"
    locationText("Office (A-204)") shouldEqual "Office (A-204)"
  }

  it should "not join words that only contain IIT or Roorkee" in {
    locationText("IITR Roorkee-247667") shouldEqual "IITR Roorkee-247667"
  }

  it should "emit nothing for an empty location" in {
    FacultyList.getLocationString("") shouldEqual ""
  }
}
