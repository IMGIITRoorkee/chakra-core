package transpiler.format.specs.dynamicComponents

import transpiler.format.XMLTree
import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.utils.{SpecUtils => utils, JSONConfig => config}
import transpiler.format.types.{NoticeListType, RawType}
import transpiler.format.CustomException
import transpiler.format.types.NoticeListType

class NoticeList(children: List[Component])
    extends ParentNodeComponent(children) {
  override def componentName: String = "NoticeList"

  override def rawType: Option[RawType] = Some(
    new NoticeListType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq("BasicList")

}

object NoticeList {

  def getNoticeItemXMLString(json: Map[String, Any]): String = {
    val noticeItemString = new StringBuilder
    noticeItemString.append(s"""
        <NoticeItem link="${utils.getStringFromResponse(json, "noticeLink")}">
            <TitleBar>
                <TypographyText type="intro-text">${utils
      .getStringFromResponse(json, "uploader")}</TypographyText>
                <TypographyText type="intro-text">${utils
      .getStringFromResponse(json, "dateModified")}</TypographyText>
            </TitleBar>
            <TypographyText type="one-liner-captions">${utils
      .getStringFromResponse(json, "title")}</TypographyText>
        </NoticeItem>
        """)
    return noticeItemString.result()
  }

  def getNoticeListXML(json: List[Any]): String = {
    val noticeList = new StringBuilder

    noticeList.append("<BlueBasicList>")
    json.foreach { listItemJson =>
      {
        listItemJson match {
          case listItemMap: Map[String, Any] @unchecked =>
            noticeList.append(getNoticeItemXMLString(listItemMap))
          case _ =>
        }
      }
    }
    noticeList.append("</BlueBasicList>")
    return noticeList.result()
  }

  def parseNode(xmlNode: xml.Node): NoticeList = {
    val bannerName = utils.getAttrib(xmlNode, "banner-name")

    // Banner Name must not be empty
    bannerName match {
      case "" => throw CustomException("Banner Name empty in Notice List")
      case _  =>
    }

    val response =
      utils.getDataFromApi(
        s"notice_list",
        Map("banner" -> bannerName),
        "omniport"
      )
    val xmlString = getNoticeListXML(
      utils.getListFromResponse(response, "results")
    )
    val xmlTree = XMLTree.fromString(xmlString)

    val childrenSpec = xmlTree.generateCompleteSpec()
    new NoticeList(List(childrenSpec))
  }

}
