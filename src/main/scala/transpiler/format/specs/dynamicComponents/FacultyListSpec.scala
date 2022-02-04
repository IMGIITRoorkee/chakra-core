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
      utils.getDataFromApi(s"all_faculty/$deptCode", Map(), "omniport")
    val activeFacList: List[Any] =
      utils.getListFromResponse(response, "activeFaculty")
    val retiredFacList: List[Any] =
      utils.getListFromResponse(response, "retiredFaculty")

    var xmlString: StringBuilder = new StringBuilder
    xmlString.append("<FlexBox>")

    activeFacList.foreach { faculty =>
      {
        var facMap = utils.getMapFromAny(faculty)
        val cardData: Array[String] = getDataForCard(facMap, true)
        xmlString.append(facultyCardXMLTemplate(cardData))
      }
    }

    retiredFacList.foreach { faculty =>
      {
        var facMap = utils.getMapFromAny(faculty)
        val cardData: Array[String] = getDataForCard(facMap, false)
        xmlString.append(facultyCardXMLTemplate(cardData))
      }
    }

    xmlString.append("</FlexBox>")
    val xmlTree: XMLTree = XMLTree.fromString(xmlString.result())
    return new FacultyList(Seq(xmlTree.generateCompleteSpec()))

  }
  def getDataForCard(
      jsonResult: Map[String, Any],
      isActive: Boolean
  ): Array[String] = {
    val displayPicture =
      utils.getStringFromResponse(jsonResult, "displayPicture")
    val name = utils.getStringFromResponse(jsonResult, "fullName")
    val contactMap = utils.getMapFromAny(
      utils.getListFromResponse(jsonResult, "contactInformation").head
    )
    val email =
      utils.getStringFromResponse(contactMap, "instituteWebmailAddress")
    val phone = getPhoneNumber(contactMap)
    val designation = utils.getStringFromResponse(jsonResult, "designation")
    val personalWebsite =
      utils.getStringFromResponse(jsonResult, "personalWebsite")
    val interests: String = getFacultyInterests(
      utils.getListFromResponse(jsonResult, "interest")
    )
    var retired: String = ""

    if (isActive == false) {
      retired = "Retired"
    }
    return Array(
      displayPicture,
      name,
      designation,
      personalWebsite,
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

    var arr: Array[String] = Array()
    interests.foreach { interest =>
      {
        var lt = utils.getMapFromAny(interest)
        arr = arr :+ utils.getStringFromResponse(lt, "topic")
      }
    }

    return arr.mkString(", ")
  }

  def facultyCardXMLTemplate(
      data: Array[String]
  ): String = {
    val xmlString = new StringBuilder

    xmlString.append(
      s"""<FacultyCard>
        <Image src="https://channeli.in/${data(0)}"></Image>
        <Info>
            <TypographyText type='intro-text'>${data(1)}</TypographyText>
            <TypographyText type='intro-text-light'>${data(2)}</TypographyText>
            <TypographyText type='intro-text'>${data(4)}</TypographyText>
            <Icon data-icon="email"></Icon>
            <TypographyText type='intro-text'></TypographyText>
            <Icon data-icon="location">Blah</Icon>
            <TypographyText type='intro-text'>${data(5)}</TypographyText>
            <Icon data-icon="phone"></Icon>
            <TypographyText type='intro-text'>${data(7)}</TypographyText>
        </Info>
        <Description>${data(6)}</Description>
        <TextLink link="${data(3)}">READ MORE</TextLink>
        </FacultyCard>"""
    )

    return xmlString.result()
  }
}
