package transpiler.format.utils
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.utils.JSONConfig
import scala.collection.immutable.ListSet
import scala.util.Random
import scala.language.postfixOps

object SpecUtils {

  val rand = Random.alphanumeric
  // Pre Populate this ListSet only with the JS files you have to compulsarily load and that too
  // only if In a fixed order. And write it in the reverse order in which they are loaded.
  var js: ListSet[String] =
    ListSet(
      "icon-library.js",
      "social-icon.js",
      "color_change.js",
      "header.js",
      "menu_test.js"
    )

  def importJS(jsFiles: ListSet[String]): Unit = {
    // TODO: Remove this randstr once we're stable with the Library in production
    // We insert the script tags in reverse order of the ListSet, do NOT meddle too much with this
    // Order in which the JS Files are loaded is VERY Important
    jsFiles.foldRight()((a, b) =>
      ioWriter.puts(
        s"<script src=\"${JSONConfig.getLibraryJSConfig()}${a}?rndstr='${rand take 10 mkString}'\"> </script>"
      )
    )
  }

  var css: Set[String] = Set("index.css")

  def importCSS(cssFiles: Set[String]): Unit = {
    {
      // TODO: Remove this random id once we're stable with the Library in production
      cssFiles.foreach(cssFile =>
        ioWriter.puts(
          s"<link rel=\"stylesheet\" href=\"${JSONConfig
            .getLibraryCSSConfig()}${cssFile}?id='${rand take 10 mkString}'\">"
        )
      )
    }
  }

  def getAttrib(
      xmlNode: xml.Node,
      attrib: String,
      default: String = ""
  ): String = {
    xmlNode.attribute(attrib) match {
      case Some(value) => {
        value.text
      }
      case None => default
    }

  }

  def getBooleanAttrib(xmlNode: xml.Node, attrib: String): Boolean = {
    getAttrib(xmlNode, attrib) match {
      case "true" => true
      case _      => false
    }
  }

  def getInverted(
      xmlNode: xml.Node
  ): Boolean = {
    getAttrib(xmlNode, "inverted") match {
      case "true" => true
      case ""     => false
    }
  }
}
