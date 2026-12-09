package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.specs.dynamicComponents.StudentList
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class StudentListSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  private val branch = "Ph.D. Applied Science and Engineering Department"
  private val program = "Ph.D. Department of Applied Mathematics and Scientific Computing"

  private val students = List(
    Map[String, Any]("enrolmentNumber" -> "18923003", "fullName" -> "Garima Rawat")
  )

  private def render(label: String): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val spec = XMLTree
      .fromString(StudentList.getStudentListXML(students, label))
      .generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  "The program column" should "show the program attribute when it is set" in {
    StudentList.programLabel(<StudentList branch={branch} program={program}/>) shouldBe program
  }

  it should "fall back to the branch when the program attribute is missing" in {
    StudentList.programLabel(<StudentList branch={branch}/>) shouldBe branch
  }

  it should "fall back to the branch when the program attribute is blank" in {
    StudentList.programLabel(<StudentList branch={branch} program="  "/>) shouldBe branch
  }

  it should "render the label in every student row" in {
    val html = render(program)
    html should include(program)
    html should not include branch
    html should include("Garima Rawat")
  }

  it should "escape an ampersand in the label" in {
    render("Ph.D. Mathematics & Computing") should include("Mathematics &amp; Computing")
  }
}
