package transpiler

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Path}

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.specs.HTML
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class HtmlLangSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  private val page = """<HTML><Head title="Page"></Head><Body></Body></HTML>"""

  private def render(tree: XMLTree): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val spec = tree.generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  private def renderFile(folders: Seq[String], xml: String = page): String = {
    val root = Files.createTempDirectory("codebase")
    val dir = folders.foldLeft(root)((path, folder) => path.resolve(folder))
    Files.createDirectories(dir)
    val file: Path = dir.resolve("page.xml")
    Files.write(file, xml.getBytes(UTF_8))
    render(XMLTree.fromFile(file.toString))
  }

  "The html tag" should "declare English when the page XML sets no lang" in {
    render(XMLTree.fromString(page)) should include("<html lang=\"en\">")
  }

  it should "declare English when the page XML sets an empty lang" in {
    render(XMLTree.fromString("""<HTML lang=""><Head title="Page"></Head><Body></Body></HTML>""")) should
      include("<html lang=\"en\">")
  }

  it should "declare Hindi for a page under the Hindi XML folder" in {
    renderFile(Seq("XML", "Hindi", "Departments")) should include("<html lang=\"hi\">")
  }

  it should "declare English for a page under the main XML folder" in {
    renderFile(Seq("XML", "Departments")) should include("<html lang=\"en\">")
  }

  it should "keep a lang the page XML sets" in {
    val xml = """<HTML lang="en-IN"><Head title="Page"></Head><Body></Body></HTML>"""
    renderFile(Seq("XML", "Hindi"), xml) should include("<html lang=\"en-IN\">")
  }

  "langForPath" should "only treat the Hindi folder right under XML as Hindi" in {
    HTML.langForPath("/srv/root/XML/Hindi/Academics/page.xml") shouldBe "hi"
    HTML.langForPath("/srv/root/XML/Hindi/page_draft.xml") shouldBe "hi"
    HTML.langForPath("/srv/root/XML/Academics/Hindi.xml") shouldBe "en"
    HTML.langForPath("/srv/root/XML/Departments/Hindi/page.xml") shouldBe "en"
    HTML.langForPath("page.xml") shouldBe "en"
  }
}
