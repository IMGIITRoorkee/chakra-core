package transpiler.format.specs.dynamicComponents

import scala.xml
import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.types.FacultyListType
import transpiler.format.types._
import transpiler.format.XMLTree
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}
import transpiler.format.CustomException

class FacultyList(children: Seq[Component])
    extends ParentNodeComponent(children) {

  override def componentName = "FacultyList"

  override def validChildren: Seq[String] =
    Seq("FlexBox")

  override def rawType: Option[RawType] = Some(
    new FacultyListType(getCSSClasses(config.getCSSClasses(componentName)))
  )
}

object FacultyList {

  def parseNode(
      xmlNode: xml.Node
  ): FacultyList = {

    val deptCode: String = utils.getAttrib(xmlNode, "department_code") match {
      case ""   => throw CustomException("Dept code missing in Faculty List")
      case code => code
    }

    val response: Map[String, Any] =
      utils.getDataFromApi(
        s"faculty_list/",
        Map("dept_code" -> deptCode),
        "omniport"
      )

    val facultyList = utils.getListFromResponse(response, "facultyList")

    var xmlString: StringBuilder = new StringBuilder
    xmlString.append("<FlexBox>")

    facultyList.foreach { faculty =>
      {
        var facMap = utils.getMapFromAny(faculty)
        val cardData: Array[String] = getDataForCard(facMap)
        xmlString.append(facultyCardXMLTemplate(cardData))
      }
    }

    xmlString.append("</FlexBox>")
    val xmlTree: XMLTree = XMLTree.fromString(xmlString.result())
    return new FacultyList(Seq(xmlTree.generateCompleteSpec()))

  }

  def generateProfileLink(employeeId: String, dept: String): String = {
    val websiteBase = config.getLibraryConfigMap("base_urls")("website_base")

    s"$websiteBase/$dept/People/Faculty/$employeeId.html"

  }

  def getDataForCard(
      jsonResult: Map[String, Any]
  ): Array[String] = {
    val displayPicture =
      utils.getStringFromResponse(jsonResult, "displayPicture")
    val name = utils.getStringFromResponse(jsonResult, "fullName")
    val contactMap = utils.getMapFromAny(
      utils.getMapFromResponse(jsonResult, "contactInformation")
    )
    val email =
      utils.getStringFromResponse(contactMap, "instituteWebmailAddress")
    val phone = getPhoneNumber(contactMap)
    val designation = utils.getStringFromResponse(jsonResult, "designation")
    val profilePage = generateProfileLink(
      utils.getStringFromResponse(jsonResult, "employeeId"),
      utils.getStringFromResponse(jsonResult, "department")
    )
    print(profilePage)
    val interests: String = getFacultyInterests(
      utils.getListFromResponse(jsonResult, "interest")
    )
    var retired = utils.getStringFromResponse(jsonResult, "isRetired")
    retired = retired match {
      case "true"  => "Retired"
      case "false" => ""
    }
    return Array(
      displayPicture,
      name,
      designation,
      profilePage,
      email,
      phone,
      interests,
      retired
    )
  }

  def getPhoneNumber(
      contact: Map[String, Any]
  ): String = {
    val primary_ph = utils.getStringFromResponse(contact, "primaryPhoneNumber")
    primary_ph match {
      case "" => utils.getStringFromResponse(contact, "secondaryPhoneNumber")
      case _  => primary_ph
    }
  }

  def getFacultyInterests(
      interests: List[Any]
  ): String = {
    return interests.mkString(", ").replaceAll("&", "&amp;")
  }

  def facultyCardXMLTemplate(
      data: Array[String]
  ): String = {
    val xmlString = new StringBuilder

    xmlString.append(
      s"""<FacultyCard>
        <Image src="https://channeli.in/${data(0)}"></Image>
        <Info>
            <TypographyText type="intro-text">${data(1)}</TypographyText>
            <TypographyText type="intro-text-light">${data(2)}</TypographyText>
            <TypographyText type="intro-text">${data(4)}</TypographyText>
            <Icon data-icon="email"></Icon>
            <TypographyText type="intro-text"></TypographyText>
            <Icon data-icon="location">Blah</Icon>
            <TypographyText type="intro-text">${data(5)}</TypographyText>
            <Icon data-icon="phone"></Icon>
            <TypographyText type="intro-text">${data(7)}</TypographyText>
        </Info>
        <Description>${data(6)}</Description>
        <TextLink link="${data(3)}">READ MORE</TextLink>
        </FacultyCard>"""
    )

    return xmlString.result()
  }
}
