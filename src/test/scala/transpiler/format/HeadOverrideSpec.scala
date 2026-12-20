package transpiler.format

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import scala.xml
import transpiler.format.specs._
import transpiler.format.specs.dynamicComponents.FacultyProfile

class HeadOverrideSpec extends AnyFlatSpec with Matchers {

  "HTML.parseNode" should "override Head meta tags when FacultyProfile present" in {
    val fullName = "Aditi Gangopadhyay"
    val designation = "Associate Professor"

    // existing head with old meta
    val oldMeta = new Meta("", "", "Old Name", "", "title", "")
    val oldOg = new Meta("", "", "Old Name", "", "", "og:title")
    val headComp = new Head(Seq(oldMeta, oldOg), "", "Old Name")

    // create a FacultyProfile component with fresh data (no API call)
    val fp = new FacultyProfile(Seq(), fullName = fullName, designation = designation)

    val children: Seq[Component] = Seq(headComp, fp)

    val xmlNode = xml.XML.loadString("<HTML lang=\"en\"></HTML>")

    val html = HTML.parseNode(xmlNode, children, "")

    val resultingHead = html.getChildren.find(_.componentName == "Head").get.asInstanceOf[Head]

    // collect metas
    val metas = resultingHead.getChildren.collect { case m: Meta => m }

    metas.exists(m => m.name == "title" && m.content == fullName) shouldBe true
    metas.exists(m => m.property == "og:title" && m.content == fullName) shouldBe true
    metas.exists(m => m.name == "description" && m.content == designation) shouldBe true
    metas.exists(m => m.name == "twitter:description" && m.content == designation) shouldBe true
  }

}
