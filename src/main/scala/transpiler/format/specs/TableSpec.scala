package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class Table(children: Seq[Component]) extends ParentNodeComponent(children) {
  override def componentName: String = "Table"

  override def rawType: Option[RawType] = Some(
    new TableType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq("TableRow")
}

object Table {
  def parseNode(xmlNode: xml.Node, children: Seq[Component]): Table = {

    var table: Table = new Table(children)
    table
  }

}

class TableRow(children: Seq[Component]) extends ParentNodeComponent(children) {

  override def componentName: String = "TableRow"
  override def rawType: Option[RawType] = Some(
    new TableRowType(getCSSClasses(config.getCSSClasses(componentName)))
  )
  override def validChildren: Seq[String] =
    Seq("TableHeadCell", "TableValueCell")

}

object TableRow {
  def parseNode(xmlNode: xml.Node, children: Seq[Component]): TableRow = {
    return new TableRow(children)
  }
}

class TableHeadCell(innerText: String) extends LeafNodeComponent(innerText) {

  override def componentName: String = "TableHeadCell"
  override def rawType: Option[RawType] = Some(
    new TableHeadCellType(getCSSClasses(config.getCSSClasses(componentName)))
  )
}

object TableHeadCell {
  def parseNode(xmlNode: xml.Node, innerText: String): TableHeadCell = {
    return new TableHeadCell(innerText)
  }
}

class TableValueCell(
    children: Seq[Component],
    innerText: String
) extends ParentNodeComponent(children, innerText) {

  override def validChildren: Seq[String] = Seq("TextLink")
  override def componentName: String = "TableValueCell"
  override def rawType: Option[RawType] = Some(
    new TableValueCellType(getCSSClasses(config.getCSSClasses(componentName)))
  )
}

object TableValueCell {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): TableValueCell = {
    return new TableValueCell(children, innerText)
  }
}
