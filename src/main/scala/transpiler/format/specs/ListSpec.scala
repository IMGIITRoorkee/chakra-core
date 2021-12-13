package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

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

// Cannot use List because it collides with scala List class
class BasicList(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ParentNodeComponent(children, innerText, inverted) {

  override def componentName = "List"

  override def rawType = Some(
    new BasicListType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren = Seq("ListItem")

}

object BasicList {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): BasicList = {

    return new BasicList(children, innerText, utils.getInverted(xmlNode))

  }

}
