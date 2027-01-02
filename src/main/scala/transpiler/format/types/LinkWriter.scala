package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.utils.HtmlSafe

// For a component that is one big link around its content.
trait LinkWriter {

  protected val newTab: String = " target=\"_blank\" rel=\"noopener\""

  protected def style(css: String): String = s" style=\"$css\""

  /* HTML has no link inside a link, so content with its own link, or an empty URL, goes in plainTag.
  An empty plainTag writes the content bare. */
  protected def writeLinked(
      url: String,
      cssClasses: List[String],
      attributes: String,
      plainTag: String = "div"
  )(content: => Unit): Unit = {
    val indent = ioWriter.indentNow
    val body = ioWriter.capture(content)
    val classes =
      if (cssClasses.isEmpty) "" else s" class=\"${HtmlSafe.classAttr(cssClasses)}\""
    val (open, close) =
      if (url.trim.nonEmpty && !LinkWriter.hasLink(body))
        (s"<a href=\"${HtmlSafe.urlAttr(url)}\"$classes$attributes>", "</a>")
      else if (plainTag.isEmpty) ("", "")
      else (s"<$plainTag$classes>", s"</$plainTag>")

    if (open.nonEmpty) ioWriter.put(s"$indent$open\n")
    ioWriter.put(body)
    if (close.nonEmpty) ioWriter.puts(close)
  }

}

object LinkWriter {

  private val linkTag = "(?i)<a\\s".r

  def hasLink(html: String): Boolean = linkTag.findFirstIn(html).isDefined

}
