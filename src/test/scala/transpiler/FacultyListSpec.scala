package transpiler

import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.Files

import com.sun.net.httpserver.{HttpExchange, HttpServer}
import org.scalatest.BeforeAndAfterAll
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class FacultyListSpec extends AnyFlatSpec with Matchers with BeforeAndAfterAll {

  private val response =
    """{
      "activeFaculty": [{"fullName": "Active Person", "interest": ["Catalysis"], "profileLink": "https://example.org/active"}],
      "retiredFaculty": [{"fullName": "Retired Person"}],
      "professorOfPractice": [{"fullName": "Practice Person"}]
    }"""

  private val server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0)

  override def beforeAll(): Unit = {
    server.createContext(
      "/",
      (exchange: HttpExchange) => {
        val body = response.getBytes(UTF_8)
        exchange.sendResponseHeaders(200, body.length)
        exchange.getResponseBody.write(body)
        exchange.close()
      }
    )
    server.start()
    val config = Files.createTempFile("components", ".json")
    val url = s"http://127.0.0.1:${server.getAddress.getPort}"
    val components = new String(Files.readAllBytes(new java.io.File("components.json").toPath), UTF_8)
    Files.write(
      config,
      components.replaceAll("\"omniport_base_url\"\\s*:\\s*\"[^\"]*\"", s"\"omniport_base_url\": \"$url\"").getBytes(UTF_8)
    )
    JSONConfig.createConfig(config.toString)
    Files.delete(config)
  }

  override def afterAll(): Unit = {
    server.stop(0)
    JSONConfig.createConfig("components.json")
  }

  private def render(xml: String): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val spec = XMLTree.fromString(xml).generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  "FacultyList" should "show the active faculty when show_active_faculty is missing" in {
    val html = render("""<FacultyList department_code="doms"/>""")
    html should include("Active Person")
    html should include("Retired Person")
  }

  it should "leave out only the active faculty when show_active_faculty is false" in {
    val html = render(
      """<FacultyList department_code="doms" show_active_faculty="false" show_professor_of_practice="true"/>"""
    )
    html should not include "Active Person"
    html should include("Retired Person")
    html should include("Practice Person")
  }

  it should "allow a section between the active and the retired faculty" in {
    val html = render(
      """<FullWidthContainer>
        <FacultyList department_code="doms" show_retired_faculty="false"/>
        <TitleBar><TypographyText type="section-heading">JOINT FACULTY</TypographyText></TitleBar>
        <FacultyList department_code="doms" show_active_faculty="false"/>
      </FullWidthContainer>"""
    )
    val order = Seq("Active Person", "JOINT FACULTY", "Retired Faculty", "Retired Person").map(html.indexOf(_))
    order should not contain -1
    order shouldBe order.sorted
    "Active Person".r.findAllIn(html).length shouldBe 1
    "Retired Person".r.findAllIn(html).length shouldBe 1
  }

  private val readMore = """<a href="https://example.org/active" class="link-content">"""

  it should "show card descriptions when show_description is missing" in {
    val html = render("""<FacultyList department_code="doms" show_retired_faculty="false"/>""")
    html should include("Catalysis")
    html.indexOf("Catalysis") should be < html.indexOf(readMore)
    render("""<FacultyList department_code="doms" show_retired_faculty="false" show_description="true"/>""") shouldEqual html
  }

  it should "leave out card descriptions but keep READ MORE when show_description is false" in {
    val html = render("""<FacultyList department_code="doms" show_retired_faculty="false" show_description="false"/>""")
    html should not include "Catalysis"
    html should not include "ui description"
    html should include("<div class=\"body\">")
    html should include(readMore)
    html should include("READ MORE")
  }
}
