package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.specs.dynamicComponents.FacultyProfile
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class FacultyProfileSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  private def renderProfileCard(resume: Any): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val response = Map[String, Any](
      "fullName" -> "Test Faculty",
      "designation" -> "professor",
      "displayPicture" -> "/media/dp.png",
      "resume" -> resume
    )
    val spec = XMLTree
      .fromString(FacultyProfile.getDataForProfileContainer(response))
      .generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  "The faculty profile card" should "link Download Resume to an uploaded resume" in {
    val html = renderProfileCard("/media/faculty_biodata/resume/cv.pdf")
    html should include("Download Resume")
    html should include("https://channeli.in/media/faculty_biodata/resume/cv.pdf")
  }

  it should "omit Download Resume when the resume is null" in {
    renderProfileCard(null) should not include "Download Resume"
  }

  it should "omit Download Resume when the resume is empty" in {
    renderProfileCard("") should not include "Download Resume"
  }
}
