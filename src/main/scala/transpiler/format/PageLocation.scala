package transpiler.format

/* Where a component is in the XML. The text is only put together when an error needs it. */
class PageLocation(node: xml.Node, parent: Option[PageLocation] = None) {

  import PageLocation._

  def child(node: xml.Node): PageLocation = new PageLocation(node, Some(this))

  def root: PageLocation = parent.fold(this)(_.root)

  def path: String = parent.fold(name)(above => s"${above.path} > $name")

  // Editors don't see the numbers in the path, but they can find the words on the page.
  override def toString: String = {
    val words = singleLine(texts(node).mkString(" "))
    if (words.isEmpty) path
    else if (words.length <= PreviewLength) s"""$path ("$words")"""
    else s"""$path ("${shorten(words)}...")"""
  }

  private def name: String = parent.fold(node.label)(_.nameOfChild(node))

  private def nameOfChild(child: xml.Node): String = {
    val sameName = node.child.filter(_.label == child.label)
    if (sameName.length == 1) child.label
    else s"${child.label}[${sameName.indexWhere(_ eq child) + 1}]"
  }
}

object PageLocation {

  private val PreviewLength = 40

  // Line breaks would split an error over several lines of the log.
  def singleLine(text: String): String = text.replaceAll("[\\p{Z}\\p{Cc}]+", " ").trim

  private def shorten(words: String): String = {
    val end = words.lastIndexOf(" ", PreviewLength)
    if (end > 0) words.take(end)
    else words.take(words.offsetByCodePoints(0, words.codePointCount(0, PreviewLength)))
  }

  private def texts(node: xml.Node): List[String] = node match {
    case text: xml.Atom[_]                    => List(text.text)
    case _ if (node \@ "isBase64") == "true" => Nil
    case _                                    => node.child.toList.flatMap(texts)
  }
}
