package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config}

class ListItem(
    children: Seq[Component],
    innerText: String
) extends ParentNodeComponent(children, innerText) {

  override def componentName = "ListItem"

  override def rawType = Some(
    new BasicListItemType(config.getCSSClasses(componentName))
  )

  override def validChildren = Seq("Description", "Icon")

}

object ListItem {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): ListItem = {

    return new ListItem(children, innerText)

  }

}

class List(
    children: Seq[Component],
    innerText: String
) extends ParentNodeComponent(children, innerText) {

  override def componentName = "List"

  override def rawType = Some(
    new BasicListType(config.getCSSClasses(componentName))
  )

  override def validChildren = Seq("ListItem")

}

object List {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): List = {

    return new List(children, innerText)

  }

}
