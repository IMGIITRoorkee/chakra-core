package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}
import transpiler.format.CustomException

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

class BulletedList(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false,
    var dataIcon: String = "download"
) extends ListSpec(children, innerText, inverted) {

  override def componentName: String = "BulletedList"

  def validDataIcon: Seq[String] =
    Seq("download", "microphone", "contact_dark", "arrow", "committee")

  override def rawType: Option[RawType] = Some(
    new BulletedListType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object BulletedList {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): BulletedList = {

    var bulletedList: BulletedList = new BulletedList(
      children,
      innerText,
      utils.getInverted(xmlNode),
      utils.getAttrib(xmlNode, "data-icon")
    )

    if (bulletedList.validDataIcon.contains(bulletedList.dataIcon) == false) {
      throw CustomException("Bulleted List contains undefined Icon")
    }
    utils.js = utils.js ++ config.getJsFiles(bulletedList.componentName)
    utils.css = utils.css ++ config.getCSSFiles(bulletedList.componentName)

    bulletedList

  }

}

class BulletedListItem(
    children: Seq[Component],
    innerText: String
) extends ParentNodeComponent(children, innerText) {

  override def componentName = "BulletedListItem"

  override def rawType = Some(
    new BulletedListItemType(config.getCSSClasses(componentName))
  )

  override def validChildren = Seq("Description")

}

object BulletedListItem {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): BulletedListItem = {

    return new BulletedListItem(children, innerText)

  }

}
