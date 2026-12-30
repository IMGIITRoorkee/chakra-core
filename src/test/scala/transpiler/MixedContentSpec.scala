package transpiler

import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.Files
import com.sun.net.httpserver.{HttpExchange, HttpServer}

import java.nio.charset.StandardCharsets.UTF_8
import java.util.Base64

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.utils.{
  JSONConfig,
  SpecUtils,
  StringLanguageOutputWriter => ioWriter
}

class MixedContentSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  private def render(xml: String): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val spec = XMLTree.fromString(xml).generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  "Mixed content rendering" should "write text before a child component in XML order" in {
    val html = render(
      """<FlexBox><Table><TableRow><TableValueCell>See <TextLink link="/a.html">the list</TextLink></TableValueCell></TableRow></Table></FlexBox>"""
    )
    val seeIdx = html.indexOf("See")
    val linkIdx = html.indexOf("the list")
    seeIdx should be >= 0
    linkIdx should be > seeIdx
  }

  it should "write text after a child component in XML order" in {
    val html = render(
      """<FlexBox><Table><TableRow><TableValueCell><TextLink link="/a.html">the list</TextLink> for details</TableValueCell></TableRow></Table></FlexBox>"""
    )
    val linkIdx = html.indexOf("the list")
    val afterIdx = html.indexOf("for details")
    linkIdx should be >= 0
    afterIdx should be > linkIdx
  }

  it should "preserve text before, between, and after multiple child components" in {
    val html = render(
      """<FlexBox><Table><TableRow><TableValueCell>See <TextLink link="/a.html">the list</TextLink> and <TextLink link="/b.html">the guide</TextLink> for details</TableValueCell></TableRow></Table></FlexBox>"""
    )
    val seeIdx = html.indexOf("See")
    val listIdx = html.indexOf("the list")
    val andIdx = html.indexOf("and")
    val guideIdx = html.indexOf("the guide")
    val detailsIdx = html.indexOf("for details")

    seeIdx should be >= 0
    listIdx should be > seeIdx
    andIdx should be > listIdx
    guideIdx should be > andIdx
    detailsIdx should be > guideIdx
  }

  it should "attach trailing punctuation right after a child element without inserting a newline space" in {
    val html = render(
      """<FlexBox><Table><TableRow><TableValueCell>See <TextLink link="/a.html">the list</TextLink>.</TableValueCell></TableRow></Table></FlexBox>"""
    )
    html should include("</div>.")
  }

  it should "keep XML-escaped characters escaped in text parts" in {
    val html = render(
      """<FlexBox><Table><TableRow><TableValueCell>R&amp;D &lt;2026&gt; <TextLink link="/a.html">details</TextLink></TableValueCell></TableRow></Table></FlexBox>"""
    )
    html should include("R&amp;D &lt;2026&gt;")
    html.indexOf("R&amp;D") should be < html.indexOf("details")
  }

  it should "join multiple text parts with a space in getInnerText" in {
    val root = XMLTree
      .fromString(
        """<FlexBox><Table><TableRow><TableValueCell>See <TextLink link="/a.html">the list</TextLink> for details</TableValueCell></TableRow></Table></FlexBox>"""
      )
      .generateCompleteSpec()
    val table = root.getChildren.head.asInstanceOf[ParentNodeComponent]
    val row = table.getChildren.head.asInstanceOf[ParentNodeComponent]
    val cell = row.getChildren.head
    cell.getInnerText shouldBe "See for details"
  }

  it should "render plain (non-base64) Content with mixed text and children in XML order" in {
    val html = render(
      """<FlexBox><Content isBase64="false">See <TextLink link="/a.html">the list</TextLink> for details</Content></FlexBox>"""
    )
    val seeIdx = html.indexOf("See")
    val listIdx = html.indexOf("the list")
    val detailsIdx = html.indexOf("for details")
    seeIdx should be >= 0
    listIdx should be > seeIdx
    detailsIdx should be > listIdx
  }

  it should "keep base64 Content decoding and sanitizing intact" in {
    val encoded = Base64.getEncoder.encodeToString("<b>Important</b>".getBytes(UTF_8))
    val html = render(
      s"""<FlexBox><Content isBase64="true">$encoded</Content></FlexBox>"""
    )
    html should include("<b>Important</b>")
  }

  it should "keep Tab titles and TypographyText headings working" in {
    val html = render(
      """<TabContainer><Tab>Overview<Content isBase64="false">Tab body</Content></Tab></TabContainer>"""
    )
    html should include("Overview")
    html should include("Tab body")
  }

  it should "keep custom writeBody when TabContainer has stray text alongside children" in {
    val html = render(
      """<TabContainer>stray text<Tab>Overview<Content isBase64="false">Tab body</Content></Tab></TabContainer>"""
    )
    html should include("Overview")
    html should include("Tab body")
  }

  it should "not attach punctuation inline when non-whitespace text follows it" in {
    val html = render(
      """<FlexBox><Table><TableRow><TableValueCell><TextLink link="/a.html">the list</TextLink> .NET</TableValueCell></TableRow></Table></FlexBox>"""
    )
    html should not include ("</div>.NET")
    html.indexOf("the list") should be < html.indexOf(".NET")
  }

  it should "attach Hindi danda directly after an inline child component" in {
    val html = render(
      "<FullWidthContainer>See <TextLink link=\"/a\">link</TextLink>\u0964 Next</FullWidthContainer>"
    )
    html should include("</div>\u0964 Next")
  }

  private def withStubOmniport[A](body: => A): A = {
    val server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0)
    val listJson =
      """{"activeFaculty": [{"fullName": "Active Person"}], "retiredFaculty": [{"fullName": "Retired Person"}]}"""
    val profileJson =
      """{"fullName": "Dr. Fresh Name", "designation": "Professor", "displayPicture": "/media/dp.png"}"""
    server.createContext(
      "/faculty_profile/",
      (exchange: HttpExchange) => {
        val bytes = profileJson.getBytes(UTF_8)
        exchange.sendResponseHeaders(200, bytes.length)
        exchange.getResponseBody.write(bytes)
        exchange.close()
      }
    )
    server.createContext(
      "/",
      (exchange: HttpExchange) => {
        val bytes = listJson.getBytes(UTF_8)
        exchange.sendResponseHeaders(200, bytes.length)
        exchange.getResponseBody.write(bytes)
        exchange.close()
      }
    )
    server.start()
    val config = Files.createTempFile("components", ".json")
    config.toFile.deleteOnExit()
    try {
      val url = s"http://127.0.0.1:${server.getAddress.getPort}"
      val components =
        new String(Files.readAllBytes(new java.io.File("components.json").toPath), UTF_8)
      Files.write(
        config,
        components
          .replaceAll("\"omniport_base_url\"\\s*:\\s*\"[^\"]*\"", s"\"omniport_base_url\": \"$url\"")
          .getBytes(UTF_8)
      )
      JSONConfig.createConfig(config.toString)
      body
    } finally {
      server.stop(0)
      JSONConfig.createConfig("components.json")
    }
  }

  it should "keep generated faculty children when stray mixed content appears inside FacultyList" in {
    withStubOmniport {
      val html = render(
        """<FacultyList department_code="doms">stray<TextLink link="/a">x</TextLink></FacultyList>"""
      )
      html should include("Active Person")
      html should include("Retired Person")
    }
  }

  it should "keep HTML.parseNode replaced Head metadata when stray text appears inside HTML" in {
    withStubOmniport {
      val html = render(
        """<HTML>stray<Head title="Stale Title"><Meta name="title" content="Stale Title"/><Meta name="description" content="Stale Desc"/></Head><Body><FacultyProfile employee_id="42"/></Body></HTML>"""
      )
      html should include("<title>Dr. Fresh Name</title>")
      html should include("""name="title" content="Dr. Fresh Name"""")
      html should include("""name="description" content="Professor"""")
      html should not include "Stale Title"
      html should not include "Stale Desc"
    }
  }
}
