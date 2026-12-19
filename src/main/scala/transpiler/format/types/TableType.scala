package transpiler.format.types

import transpiler.format.types.RawType
import transpiler.format.specs.Component
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.utils.HtmlSafe

class TableType(cssClasses: List[String]) extends RawType(cssClasses) {
  override def writeHeader(component: Component): Unit = {
    ioWriter.puts("<div class=\"ui table-container\">")
    ioWriter.inc
    ioWriter.puts("<form method=\"post\" action=\"\">")
    ioWriter.inc
    ioWriter.puts("<table class=\"ui table tadminViewReport\">")
  }
  override def writeFooter(): Unit = {
    ioWriter.puts("</table>")
    ioWriter.puts("<br/>")
    ioWriter.puts("<br/>")
    ioWriter.puts("<div class=\"ui pagination-form\">")
    ioWriter.inc
    ioWriter.puts("<div class=\"pageNavPosition\"></div>")
    ioWriter.puts("<div class=\"select\">")
    ioWriter.inc
    ioWriter.puts(
      "<select class=\"ui pagination-select listDisplayPerPg\" name=\"listDisplayPerPg\" onchange=\"changeNumberOfPages(this)\">"
    )
    ioWriter.inc
    ioWriter.puts("<option value=\"4\">Show:</option>")
    ioWriter.puts("<option value=\"2\">2 Entries </option>")
    ioWriter.puts("<option value=\"4\">4 Entries </option>")
    ioWriter.puts("<option value=\"6\">6 Entries </option>")
    ioWriter.puts("<option value=\"8\">8 Entries </option>")
    ioWriter.puts("<option value=\"12\">12 Entries</option>")
    ioWriter.puts("<option value=\"all\">Show all</option>")
    ioWriter.dec
    ioWriter.puts("</select>")
    ioWriter.dec
    ioWriter.puts("</div>")
    ioWriter.dec
    ioWriter.puts("</div>")
    ioWriter.dec
    ioWriter.puts("</form>")
    ioWriter.puts("<br/>")
    ioWriter.puts("<br/>")
    ioWriter.dec
    ioWriter.puts("</div>")
    // TODO add JS file path
  }
}

class TableRowType(cssClasses: List[String]) extends RawType(cssClasses) {
  override def htmlTag: String = "tr"
}

class TableHeadCellType(cssClasses: List[String]) extends RawType(cssClasses) {
  override def htmlTag: String = "td"
  override def writeHeader(component: Component): Unit = {
    ioWriter.puts(
      s"<$htmlTag class=\"${HtmlSafe.attr(cssClasses.mkString(" "))}\" onClick=\"sortTable(this)\">"
    )
  }
}

class TableValueCellType(cssClasses: List[String]) extends RawType(cssClasses) {
  override def htmlTag: String = "td"
}
