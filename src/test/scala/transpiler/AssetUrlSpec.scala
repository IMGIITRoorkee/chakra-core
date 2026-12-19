package transpiler

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Paths}

import org.scalatest.BeforeAndAfterAll
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.XMLTree
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class AssetUrlSpec extends AnyFlatSpec with Matchers with BeforeAndAfterAll {

  private val page = """<HTML><Head title="Page"></Head><Body></Body></HTML>"""

  private val components = new String(Files.readAllBytes(Paths.get("components.json")), UTF_8)
  private val versionKey = "\"asset_version\"\\s*:\\s*\"[^\"]*\",?"

  override def afterAll(): Unit = JSONConfig.createConfig("components.json")

  private def useConfig(json: String): Unit = {
    val config = Files.createTempFile("components", ".json")
    Files.write(config, json.getBytes(UTF_8))
    JSONConfig.createConfig(config.toString)
    Files.delete(config)
  }

  private def withVersion(version: String): String =
    components.replaceAll(versionKey, s""""asset_version": "$version",""")

  private def render(): String = {
    ioWriter.clear()
    SpecUtils.reset()
    val spec = XMLTree.fromString(page).generateCompleteSpec()
    spec.rawType.foreach(rawType => rawType.write(spec))
    ioWriter.result
  }

  private def assetUrls(html: String): Seq[String] =
    """(?:src|href)="(https://[^"]*/library/[^"]*)"""".r.findAllMatchIn(html).map(_.group(1)).toSeq

  "Library asset URLs" should "be the plain library URL when no asset_version is set" in {
    useConfig(withVersion(""))
    val urls = assetUrls(render())
    urls should contain("https://cmsredesign.channeli.in/library/css/index.css")
    urls should contain("https://cmsredesign.channeli.in/library/javascript/components/menu.js")
    all(urls) should not include "?"
    all(urls) should not include "'"
  }

  it should "carry the configured asset_version on every CSS and JS URL" in {
    useConfig(withVersion("3f2a9c1"))
    val urls = assetUrls(render())
    urls.size should be > 1
    all(urls) should endWith("?v=3f2a9c1")
  }

  it should "work with a components.json that predates asset_version" in {
    useConfig(components.replaceAll(versionKey, ""))
    all(assetUrls(render())) should not include "?"
  }
}
