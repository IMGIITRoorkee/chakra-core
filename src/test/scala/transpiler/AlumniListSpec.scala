package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.specs.dynamicComponents.AlumniList
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class AlumniListSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  private val branch = "Computer Science and Engineering"

  private def renderAlumni(alumni: List[Any]): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val spec = XMLTree.fromString(AlumniList.getAlumniListXML(alumni, branch)).generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  private val sampleAlumni = List(
    Map[String, Any]("enrolmentNumber" -> "19114001", "fullName" -> "Aarav Sharma"),
    Map[String, Any]("enrolmentNumber" -> "19114002", "fullName" -> "Meera Verma")
  )

  "AlumniList" should "render table headers and every alumnus row" in {
    val html = renderAlumni(sampleAlumni)
    html should include("ENROLMENT NO.")
    html should include("NAME")
    html should include("19114001")
    html should include("Aarav Sharma")
    html should include("19114002")
    html should include("Meera Verma")
    html.indexOf("Aarav Sharma") should be < html.indexOf("Meera Verma")
  }

  it should "render rows with missing and null fields" in {
    val alumni = List(
      Map[String, Any]("enrolmentNumber" -> "19114003"),
      Map[String, Any]("enrolmentNumber" -> null, "fullName" -> "Rohan Gupta")
    )
    val html = renderAlumni(alumni)
    html should include("19114003")
    html should include("Rohan Gupta")
    "<tr\\b".r.findAllIn(html).length shouldBe 3
  }

  it should "escape ampersands and angle brackets as text" in {
    val alumni = List(
      Map[String, Any](
        "enrolmentNumber" -> "20&<1>",
        "fullName" -> "A & B <Alumni>"
      )
    )
    val html = renderAlumni(alumni)
    html should include("20&amp;&lt;1&gt;")
    html should include("A &amp; B &lt;Alumni&gt;")
    html should not include "<Alumni>"
  }

  it should "keep only the header row for an empty list" in {
    val html = renderAlumni(Nil)
    html should include("ENROLMENT NO.")
    html should include("NAME")
    "<tr\\b".r.findAllIn(html).length shouldBe 1
  }
}
