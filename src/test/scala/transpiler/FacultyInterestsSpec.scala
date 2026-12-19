package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.specs.dynamicComponents.FacultyList
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class FacultyInterestsSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  private def renderCard(interests: List[String]): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val data = FacultyList.getDataForCard(
      Map("fullName" -> "Test Faculty", "designation" -> "Professor", "interest" -> interests)
    )
    val spec = XMLTree
      .fromString(s"<FlexBox>${FacultyList.facultyCardXMLTemplate(data)}</FlexBox>")
      .generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  "A faculty interest" should "not add Chakra components to the faculty list" in {
    val payload = "<Content isBase64=\"true\">PHNjcmlwdD5hbGVydCgxKTwvc2NyaXB0Pg==</Content>"
    val html = renderCard(List(payload))
    html should not include "<script>"
    html should include("&lt;Content isBase64=&quot;true&quot;&gt;PHNjcmlwdD5hbGVydCgxKTwvc2NyaXB0Pg==&lt;/Content&gt;")
  }

  it should "not break the publish when it is malformed markup" in {
    renderCard(List("<b>unclosed")) should include("&lt;b&gt;unclosed")
  }

  "Ordinary faculty interests" should "render as before" in {
    val html = renderCard(List("Fluid Mechanics", "R&D Policy", "जल संसाधन", "Director's Lab"))
    html should include("Fluid Mechanics, R&amp;D Policy, जल संसाधन, Director's Lab")
  }
}
