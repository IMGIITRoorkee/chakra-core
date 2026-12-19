package transpiler.format.specs

import scala.xml
import transpiler.format.specs.LeafNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}
import transpiler.format.utils.HtmlSafe
import scala.util.matching.Regex

class Description(
    innerText: String,
    val alignment: String,
    val font: String
) extends LeafNodeComponent(innerText) {

  override def componentName: String = "Description"

  override def rawType: Option[RawType] = Some(
    new DescriptionType(
      getCSSClasses(config.getCSSClasses(componentName)) :+ alignment :+ font
    )
  )
}

object Description {
  // Inner text arrives escaped by scala-xml, which only ever writes these four entities.
  private def unescapeText(escaped: String): String =
    escaped.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&amp;", "&")

  def parseNode(xmlNode: xml.Node, innerText: String): Description = {
      var regexlink ="\\[([^\\]]+)\\]\\(([^\\)]+)\\)".r
      var modifiedinnerText = regexlink.replaceAllIn(innerText, m => Regex.quoteReplacement(
        s"<span class=\"ui link inline blue\"><a class=\"link-content\" href=\"${HtmlSafe.urlAttr(unescapeText(m.group(2)))}\">${m.group(1)}</a></span>"
      ))
      var regexbold  =  "\\*\\*([^*]+)\\*\\*".r
      modifiedinnerText = regexbold.replaceAllIn(modifiedinnerText ,"<strong>$1</strong>")
      var regexitlaics = "\\*([^*]+)\\*".r 
      modifiedinnerText  = regexitlaics.replaceAllIn(modifiedinnerText ,"<em>$1</em>")
      var regexbreak = "\\\\".r;
      modifiedinnerText  = regexbreak.replaceAllIn(modifiedinnerText ,"<br />")
    return new Description(
      modifiedinnerText ,
      utils.getAttrib(xmlNode, "alignment"),
      utils.getAttrib(xmlNode, "font")
    )
  }
}
