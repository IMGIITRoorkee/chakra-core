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
}
