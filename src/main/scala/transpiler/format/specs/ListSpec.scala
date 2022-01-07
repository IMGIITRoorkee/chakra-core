package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}
import transpiler.format.CustomException

class ListItem(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "ListItem"

  override def rawType = Some(
    new ListItemType(config.getCSSClasses(componentName))
  )

  override def validChildren = config.getPossibleChildren(componentName)

}

object ListItem {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): ListItem = {

    return new ListItem(children)

  }

}

class PublicationListItem(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "PublicationListItem"

  override def rawType = Some(
    new PublicationListItemType(config.getCSSClasses(componentName))
  )

  override def validChildren = config.getPossibleChildren(componentName)

}

object PublicationListItem {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): PublicationListItem = {

    return new PublicationListItem(children)

  }

}

class NoticeItem(children: Seq[Component], val link: String)
    extends ParentNodeComponent(children) {
  override def componentName = "NoticeItem"

  override def rawType = Some(
    new NoticeItemType(config.getCSSClasses(componentName))
  )

  override def validChildren = config.getPossibleChildren(componentName)

}
object NoticeItem {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): NoticeItem = {

    return new NoticeItem(children, utils.getAttrib(xmlNode, "link"))

  }

}

class EventItem(
    children: Seq[Component],
    val link: String,
    val day: String,
    val month: String
) extends ParentNodeComponent(children) {
  override def componentName = "EventItem"

  override def rawType = Some(
    new EventItemType(config.getCSSClasses(componentName))
  )

  override def validChildren = config.getPossibleChildren(componentName)

}
object EventItem {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): EventItem = {

    return new EventItem(
      children,
      utils.getAttrib(xmlNode, "link"),
      utils.getAttrib(xmlNode, "day"),
      utils.getAttrib(xmlNode, "month")
    )

  }

}

abstract class ListSpec(
    children: Seq[Component],
    inverted: Boolean = false
) extends ParentNodeComponent(children, "", inverted) {

  override def validChildren = Seq("ListItem")

}

// Cannot use List because it collides with scala List class
class BasicList(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ListSpec(children, inverted) {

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
) extends ListSpec(children, inverted) {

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
) extends ListSpec(children, inverted) {

  override def componentName: String = "BulletedList"

  def validDataIcon: Seq[String] =
    Seq(
      "search",
      "dropdown",
      "carouselright",
      "carouselleft",
      "arrow",
      "hospital",
      "heart",
      "phone",
      "email",
      "contact",
      "compass",
      "download",
      "microphone",
      "sort",
      "wellness",
      "share",
      "homepage_hygiene",
      "arrow_dark",
      "bullet_point_dark",
      "departments_dark",
      "stats_students_dark",
      "stats_faculty_dark",
      "centres_dark",
      "contact_dark",
      "filter_list_dark",
      "schools_dark",
      "stats_staff_dark",
      "stats_patents_dark",
      "for_students",
      "for_students_hover",
      "for_faculty",
      "for_faculty_hover",
      "for_visitors",
      "for_visitors_hover",
      "floating_button",
      "floating_button_hover",
      "committee",
      "google_icon_1",
      "location",
      "facebook_logo",
      "twitter_logo",
      "linkedin_logo",
      "youtube_logo",
      "instagram_logo",
      "web_logo",
      "mail_contact",
      "phone_contact",
      "research",
      "right_arrow",
      "right_arrow_inverted"
    )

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

class NumberedList(children: Seq[Component], inverted: Boolean)
    extends ListSpec(children, inverted) {

  override def componentName: String = "NumberedList"

  override def rawType: Option[RawType] = Some(
    new NumberedListType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object NumberedList {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): NumberedList = {

    return new NumberedList(children, utils.getInverted(xmlNode))

  }

}

class PublicationList(children: Seq[Component], inverted: Boolean)
    extends ListSpec(children, inverted) {

  override def componentName: String = "PublicationList"

  override def rawType: Option[RawType] = Some(
    new PublicationListType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object PublicationList {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): PublicationList = {

    return new PublicationList(children, utils.getInverted(xmlNode))

  }

}
