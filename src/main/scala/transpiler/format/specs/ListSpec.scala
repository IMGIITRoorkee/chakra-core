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

abstract class ListSpec(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ParentNodeComponent(children, innerText, inverted) {

  override def validChildren = Seq("ListItem")

}

// Cannot use List because it collides with scala List class
class BasicList(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ListSpec(children, innerText, inverted) {

  override def componentName = "BasicList"

  override def rawType = Some(
    new BasicListType(getCSSClasses(config.getCSSClasses(componentName)))
  )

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

class BlueBasicList(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ListSpec(children, innerText, inverted) {

  override def componentName: String = "BlueBasicList"

  override def rawType: Option[RawType] = Some(
    new BlueBasicListType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object BlueBasicList {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): BlueBasicList = {

    return new BlueBasicList(children, innerText, utils.getInverted(xmlNode))

  }

}
