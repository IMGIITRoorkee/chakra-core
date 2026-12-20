package transpiler.format.types

import transpiler.format.specs.Component
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.Content
import java.nio.charset.StandardCharsets.UTF_8
import java.util.Base64
import transpiler.format.CustomException
import org.owasp.html.{HtmlPolicyBuilder, PolicyFactory, Sanitizers}

class TabType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def write(component: Component): Unit = {
    writeHeader(component)

    ioWriter.inc
    writeText(component.getInnerText)
    ioWriter.dec

    writeFooter()

  }

}

object ContentType {
  // Table layout attributes and new-tab links that pasted rich text relies on; the stock policies drop them.
  private val tableLayoutAndLinkTargets: PolicyFactory = new HtmlPolicyBuilder()
    .allowElements("table", "td", "th", "a")
    .allowAttributes("colspan", "rowspan")
    .matching(java.util.regex.Pattern.compile("[0-9]{1,3}"))
    .onElements("td", "th")
    .allowAttributes("border", "cellpadding", "cellspacing")
    .matching(java.util.regex.Pattern.compile("[0-9]{1,2}"))
    .onElements("table")
    .allowAttributes("width")
    .matching(java.util.regex.Pattern.compile("[0-9]{1,4}%?"))
    .onElements("table", "td", "th")
    .allowAttributes("target")
    .matching(true, "_blank")
    .onElements("a")
    .toFactory()

  // Base64 content carries rich text from Channel-i, so only formatting markup and safe links survive.
  val richTextPolicy: PolicyFactory = Sanitizers.FORMATTING
    .and(Sanitizers.BLOCKS)
    .and(Sanitizers.LINKS)
    .and(Sanitizers.TABLES)
    .and(Sanitizers.IMAGES)
    .and(Sanitizers.STYLES)
    .and(tableLayoutAndLinkTargets)

  // Inverse of getXMLSafeString. &amp; goes last, so text that was escaped twice is decoded only once.
  private val xmlEscapes: Seq[(String, String)] =
    Seq("&lt;" -> "<", "&gt;" -> ">", "&quot;" -> "\"", "&apos;" -> "'", "&amp;" -> "&")

  def unescapeXml(text: String): String =
    xmlEscapes.foldLeft(text) { case (acc, (escaped, raw)) => acc.replace(escaped, raw) }
}

class ContentType(cssClasses: List[String]) extends RawType(cssClasses) {
  import ContentType.richTextPolicy

  override def write(
      component: Component
  ): Unit = {

    writeHeader(component)

    ioWriter.inc
    writeBody(component)
    val modifiedText = component match {
      case content: Content => {
        content.isBase64 match {
          case true => {
            val contentString = new String(
              Base64.getDecoder().decode(content.getInnerText),
              UTF_8
            )
            richTextPolicy.sanitize(ContentType.unescapeXml(contentString))
          }
          case false =>
            content.getInnerText
        }
      }
      case _ => throw new CustomException("Invalid component for ContentType")
    }
    writeText(modifiedText)
    ioWriter.dec

    writeFooter()

  }
}
