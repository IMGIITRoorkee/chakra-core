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
    Seq("FullWidthContainer", "TitleBar")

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

    // weather to show or not the retired faculties. (by default true)
    val show_retired_faculty: Boolean =
      utils.getAttrib(xmlNode, "show_retired_faculty") match {
        case "true"  => true
        case ""      => true
        case "false" => false
      }

      val show_ex_faculty: Boolean =
      utils.getAttrib(xmlNode, "show_ex_faculty") match {
        case "true"  => true
        case ""      => false
        case "false" => false
      }

    val response: Map[String, Any] =
      utils.getDataFromApi(
        s"faculty_list/",
        Map("dept_code" -> deptCode),
        "omniport"
      )

    val activeFaculty = utils.getListFromResponse(response, "activeFaculty")
    val retiredFaculty = utils.getListFromResponse(response, "retiredFaculty")
    val exFaculty = utils.getListFromResponse(response, "exFaculty")
    var titleBarXMLString: StringBuilder = new StringBuilder

    var children: Seq[ParentNodeComponent] = Seq()
    var xmlString: String = s"""
    <FullWidthContainer>
        <FlexBox>
            ${facultyXMLString(activeFaculty)}
        </FlexBox>
"""
    if (show_retired_faculty) {
      xmlString = xmlString +
        s"""
        <TitleBar>
            <TypographyText type="section-heading">
                Retired Faculty
            </TypographyText>
        </TitleBar>
        <FlexBox>
            ${retiredFacultyXMLString(retiredFaculty)}
        </FlexBox>
        """
    }

    if (show_ex_faculty) {
      xmlString = xmlString + s"""
        <TitleBar>
            <TypographyText type="section-heading">
                Ex Faculty
            </TypographyText>
        </TitleBar>
        <FlexBox>
            ${exFacultyXMLString(exFaculty)}
        </FlexBox>
      """
    }

    xmlString = xmlString +
      """
    </FullWidthContainer>
    """

    var xmlTree: XMLTree = XMLTree.fromString(xmlString)
    children = children :+ xmlTree.generateCompleteSpec()
    return new FacultyList(children)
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
      utils.getStringFromResponse(contactMap, "instituteWebmailAddress").replace("@", "[at]")
    val phone = getPhoneNumber(contactMap)
    val designation = utils.getStringFromResponse(jsonResult, "designation")
    val profileLink =
      utils
        .getStringFromResponse(jsonResult, "profileLink")
        .replaceAll("%3D", "=")

    val interests: String = getFacultyInterests(
      utils.getListFromResponse(jsonResult, "interest")
    )

    return Array(
      displayPicture,
      name,
      designation,
      profileLink,
      email,
      phone,
      interests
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
        </Info>
        <Description>${data(6)}</Description>
        <TextLink link="${data(3)}">READ MORE</TextLink>
        </FacultyCard>"""
    )

    return xmlString.result()
  }
  def retiredFacultyCardXMLTemplate(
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
            <TypographyText type="intro-text"></TypographyText>
            <Icon data-icon="phone"></Icon>
        </Info>
        <Description>${data(6)}</Description>
        <TextLink link="${data(3)}">READ MORE</TextLink>
        </FacultyCard>"""
    )

    return xmlString.result()
  }
  def exFacultyCardXMLTemplate(
      data: Array[String]
  ): String = {
    val xmlString = new StringBuilder

    xmlString.append(
      s"""<FacultyCard>
        <Image src="https://channeli.in/${data(0)}"></Image>
        <Info>
            <TypographyText type="intro-text">${data(1)}</TypographyText>
            <TypographyText type="intro-text-light">${data(2)}</TypographyText>
            <TypographyText type="intro-text"></TypographyText>
            <Icon data-icon="email"></Icon>
            <TypographyText type="intro-text"></TypographyText>
            <Icon data-icon="location">Blah</Icon>
            <TypographyText type="intro-text"></TypographyText>
            <Icon data-icon="phone"></Icon>
        </Info>
        <Description>${data(6)}</Description>
        <TextLink link="${data(3)}">READ MORE</TextLink>
        </FacultyCard>"""
    )

    return xmlString.result()
  }
  def facultyXMLString(
      list: List[Any]
  ): StringBuilder = {

    var xmlString: StringBuilder = new StringBuilder
    list.foreach { faculty =>
      {
        var facMap = utils.getMapFromAny(faculty)
        val cardData: Array[String] = getDataForCard(facMap)
        xmlString.append(facultyCardXMLTemplate(cardData))
      }
    }
    xmlString
  }
  def retiredFacultyXMLString(
      list: List[Any]
  ): StringBuilder = {

    var xmlString: StringBuilder = new StringBuilder
    list.foreach { faculty =>
      {
        var facMap = utils.getMapFromAny(faculty)
        val cardData: Array[String] = getDataForCard(facMap)
        xmlString.append(retiredFacultyCardXMLTemplate(cardData))
      }
    }
    
    xmlString
  }
  def exFacultyXMLString(
      list: List[Any]
  ): StringBuilder = {

    var xmlString: StringBuilder = new StringBuilder
    list.foreach { faculty =>
      {
        var facMap = utils.getMapFromAny(faculty)
        val cardData: Array[String] = getDataForCard(facMap)
        xmlString.append(exFacultyCardXMLTemplate(cardData))
      }
    }
    xmlString
  }
}
