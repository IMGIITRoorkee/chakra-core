package transpiler.format.utils

object StringLanguageOutputWriter {
  private val sb = new StringBuilder
  private val indentStr = "\t"
  var indentLevel = 0

  def inc: Unit = indentLevel += 1
  def dec: Unit = indentLevel -= 1
  def indentNow: String = indentStr * indentLevel

  def result = sb.toString

  def add(other: StringBuilder) = sb.append(other.result())
  def puts(s: String): Unit = {
    sb.append(indentNow)
    sb.append(s)
    sb.append("\n")
  }
  def put(s: String): Unit = {
    sb.append(s)
  }
  def puts: Unit = sb.append("\n")

  // Runs the block and returns what it wrote, without keeping it in the output.
  def capture(block: => Unit): String = {
    val start = sb.length
    block
    val written = sb.substring(start)
    sb.setLength(start)
    written
  }

  def close = {}

  def clear(): Unit = {
    sb.clear()
    indentLevel = 0
  }

  /** Utility method that outputs several lines at once, splitting input by
    * newline. Useful to print out multi-line comments, as for docstrings.
    * @param prefix
    *   prefix to prepend to every line
    * @param lines
    *   lines as a string, joined by newline
    * @param hanging
    *   prefix to prepend to every line except for the first (i.e. hanging
    *   indent)
    */
  def putsLines(prefix: String, lines: String, hanging: String = ""): Unit = {
    val strs = lines.split("\n")
    puts(s"$prefix${strs(0)}")
    strs.drop(1).foreach((line) => puts(s"$prefix$hanging$line"))
  }
}
