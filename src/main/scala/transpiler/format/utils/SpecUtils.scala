package transpiler.format.utils
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.utils.JSONConfig

object SpecUtils {

  var js: Set[String] =
    Set("social-icon.js", "color_change.js", "icon-library.js")

  def importJS(jsFiles: Set[String]): Unit = {
    jsFiles.foreach(jsFile =>
      ioWriter.puts(
        s"<script src=\"${JSONConfig.getLibraryJSConfig()}${jsFile}\"> </script>"
      )
    )
  }

  var css: Set[String] = Set("index.css")

  def importCSS(cssFiles: Set[String]): Unit = {
    cssFiles.foreach(cssFile =>
      ioWriter.puts(
        s"<link rel=\"stylesheet\" href=\"${JSONConfig.getLibraryCSSConfig()}${cssFile}\">"
      )
    )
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
