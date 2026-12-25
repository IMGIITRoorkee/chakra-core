package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.{CustomException, XMLTree}
import transpiler.format.specs.{Component, ParentNodeComponent}
import transpiler.format.types.RawType
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class MainRenderSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  private class Root(renderer: Option[RawType]) extends ParentNodeComponent(Seq()) {
    def componentName = "Root"
    def rawType = renderer
    def validChildren = Seq()
  }

  private object Silent extends RawType(List()) {
    override def write(component: Component): Unit = {}
  }

  private def render(root: Component): String = {
    ioWriter.clear()
    SpecUtils.reset()
    Main.render(root)
  }

  "Main.render" should "fail when the root has no renderer" in {
    val thrown = the[CustomException] thrownBy render(new Root(None))
    thrown.getMessage should include("<Root>")
  }

  it should "fail when the root renders no HTML" in {
    val thrown = the[CustomException] thrownBy render(new Root(Some(Silent)))
    thrown.getMessage should include("rendered no HTML")
  }

  it should "return the HTML of a page" in {
    val spec = XMLTree.fromString("<HTML><Head title=\"t\"/><Body/></HTML>").generateCompleteSpec()
    render(spec) should include("<!DOCTYPE html>")
  }

  it should "write the library scripts in load order as the last thing in the body" in {
    ioWriter.clear()
    SpecUtils.reset()
    val spec = XMLTree
      .fromString("<HTML><Head title=\"t\"/><Body><FlexBox/><Breadcrumb/></Body></HTML>")
      .generateCompleteSpec()
    val html = Main.render(spec)

    val (body, afterBody) = html.splitAt(html.indexOf("</body>"))
    afterBody.split("\\s+") shouldEqual Array("</body>", "</html>")

    val scripts = body.substring(body.lastIndexOf("</div>") + "</div>".length)
    val names = """<script src="[^"]*/([^"/]+)"> </script>""".r
    names.findAllMatchIn(scripts).map(_.group(1)).toSeq shouldEqual Seq(
      "breadcrumb.js",
      "search.js",
      "menu.js",
      "header.js",
      "color_change.js",
      "social-icon.js",
      "icon-library.js"
    )
    names.replaceAllIn(scripts, "").trim shouldBe empty
  }
}
