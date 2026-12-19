package transpiler.format.utils

import scala.xml.Utility

// Every value from page XML, menu or footer config, or Omniport goes through one of these before it is written as HTML.
object HtmlSafe {

  // Same escaping scala-xml applies to element text, so it is safe in text and in double-quoted attributes.
  def text(raw: String): String = Utility.escape(raw)

  def attr(raw: String): String = text(raw)

  private val allowedSchemes = Set("http", "https", "mailto", "tel")

  private val schemePrefix = "^([a-zA-Z][a-zA-Z0-9+.-]*):".r

  // Browsers skip leading spaces and control characters and drop tabs and newlines before reading the scheme.
  private def schemeOf(url: String): Option[String] = {
    val normalised = url.replaceAll("[\\t\\n\\r]", "").replaceAll("^[\\x00-\\x20]+", "")
    schemePrefix.findFirstMatchIn(normalised).map(_.group(1).toLowerCase)
  }

  // Relative links, fragments and http, https, mailto and tel pass unchanged; any other scheme becomes "#".
  def safeUrl(raw: String): String =
    schemeOf(raw) match {
      case Some(scheme) if !allowedSchemes.contains(scheme) => "#"
      case _                                                => raw
    }

  def urlAttr(raw: String): String = attr(safeUrl(raw))

  // For a URL inside a single-quoted JavaScript string inside a double-quoted attribute, as in onclick="window.open('...')".
  def scriptUrlAttr(raw: String): String =
    attr(safeUrl(raw).flatMap {
      case '\\'     => "\\\\"
      case '\''     => "\\'"
      case '"'      => "\\x22"
      case '<'      => "\\x3C"
      case '>'      => "\\x3E"
      case '\n'     => "\\n"
      case '\r'     => "\\r"
      case '\u2028' => "\\u2028"
      case '\u2029' => "\\u2029"
      case c        => c.toString
    })

  // A CSS keyword such as flex-start; anything else is dropped so it cannot add declarations.
  def cssKeywordAttr(raw: String): String =
    if (raw.matches("\\s*[a-zA-Z-]*\\s*")) raw else ""

  def classAttr(cssClasses: Seq[String]): String =
    attr(cssClasses.filter(c => c != null && c.nonEmpty).mkString(" "))
}
