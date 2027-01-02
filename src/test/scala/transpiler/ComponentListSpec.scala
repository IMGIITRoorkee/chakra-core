package transpiler

import scala.io.Source

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.utils.{JSONConfig, SpecUtils}

class ComponentListSpec extends AnyFlatSpec with Matchers {
  JSONConfig.createConfig("components.json")

  private val configured: Set[String] = {
    val file = Source.fromFile("components.json", "UTF-8")
    try JSONConfig.jsonStrToMap(file.mkString).keySet - "LibraryConfig"
    finally file.close()
  }

  // Parsing these asks Channel i for their data, so they are not built here: each is taken to
  // build the component named after its tag.
  private val liveData =
    Set("AlumniList", "FacultyList", "FacultyProfile", "NoticeList", "StudentList")

  // The attributes a tag can't be parsed without.
  private val required = Map("BulletedList" -> """ data-icon="download"""")

  // Entries in components.json that no tag builds. Add one only with the reason it has no tag.
  private val withoutTag = Map(
    "Category" -> "listed as the child of NormalAccordion, but the transpiler has never parsed it"
  )

  private def built(tag: String): String = {
    SpecUtils.reset()
    val node = xml.XML.loadString(s"<$tag${required.getOrElse(tag, "")}/>")
    XMLTree.parsers(tag)(XMLTree.Parts(node, Seq(), "", "W10=", "", "")).componentName
  }

  private val builtBy: Map[String, String] =
    XMLTree.parsers.keys.map(tag => tag -> (if (liveData(tag)) tag else built(tag))).toMap

  "Every tag XMLTree handles" should "build a component components.json has an entry for" in {
    val missing = builtBy.collect {
      case (tag, component) if !configured(component) => s"<$tag> builds $component"
    }
    withClue("components.json has no entry for the component these tags build: ") {
      missing.toSeq.sorted shouldBe empty
    }
  }

  "Every components.json entry" should "be built by a tag or be a listed exception" in {
    val unbuilt = configured -- builtBy.values -- withoutTag.keys
    withClue("no tag in XMLTree builds these components.json entries: ") {
      unbuilt.toSeq.sorted shouldBe empty
    }
  }

  "The exceptions" should "only name entries that still have no tag" in {
    withClue("drop these from withoutTag, a tag builds them now or the entry is gone: ") {
      val stale = withoutTag.keySet.filter(name => !configured(name) || builtBy.values.exists(_ == name))
      stale shouldBe empty
    }
  }

  "The live data tags" should "all be tags XMLTree handles" in {
    (liveData -- XMLTree.parsers.keys) shouldBe empty
  }

  "SpotlightCard" should "build MiniImageCard, which has no tag of its own" in {
    builtBy("SpotlightCard") shouldBe "MiniImageCard"
    XMLTree.parsers.keySet should not contain "MiniImageCard"
  }

  "A tag XMLTree doesn't handle" should "still be reported as not implemented" in {
    val error = intercept[transpiler.format.CustomException] {
      XMLTree.fromString("<NormalAccordion><Category/></NormalAccordion>").generateCompleteSpec()
    }
    error.getMessage should include("Component Not implemented in the transpiler! Category")
  }
}
