package transpiler.format.specs.dynamicComponents

import scala.xml
import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.types.FacultyListType
import transpiler.format.types._
import transpiler.format.XMLTree
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}
import transpiler.format.utils.HtmlSafe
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

    val show_active_faculty: Boolean =
      utils.getAttrib(xmlNode, "show_active_faculty") match {
        case "true"  => true
        case ""      => true
        case "false" => false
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
    val show_adjunct_faculty: Boolean =
      utils.getAttrib(xmlNode, "show_adjunct_faculty") match {
        case "true"  => true
        case ""      => false
        case "false" => false
      }
    val show_visiting_faculty: Boolean =
      utils.getAttrib(xmlNode, "show_visiting_faculty") match {
        case "true"  => true
        case ""      => false
        case "false" => false
      }
    val show_professor_of_practice: Boolean =
      utils.getAttrib(xmlNode, "show_professor_of_practice") match {
        case "true"  => true
        case ""      => false
        case "false" => false
      }
    val show_description: Boolean =
      utils.getAttrib(xmlNode, "show_description") match {
        case "true"  => true
        case ""      => true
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
    val adjunctFaculty=utils.getListFromResponse(response,"adjunctFaculty")
    val professorOfPractice=utils.getListFromResponse(response,"professorOfPractice")
    val visitingFaculty=utils.getListFromResponse(response,"visitingFaculty")
    var titleBarXMLString: StringBuilder = new StringBuilder

    var children: Seq[ParentNodeComponent] = Seq()
    var xmlString: String = s"""
        <FlexBox>
            ${facultyXMLString(activeFaculty, show_description)}
        </FlexBox>
"""
    var xmlTree: XMLTree = XMLTree.fromString(xmlString)
    if (show_active_faculty) {
      children = children :+ xmlTree.generateCompleteSpec()
    }

    if (show_retired_faculty) {
      xmlString =
        s"""
        <TitleBar>
            <TypographyText type="section-heading">
                Retired Faculty
            </TypographyText>
        </TitleBar>
        """
      xmlTree = XMLTree.fromString(xmlString)
      children = children :+ xmlTree.generateCompleteSpec()

      xmlString = 
        s"""
        <FlexBox>
            ${facultyXMLString(retiredFaculty, show_description)}
        </FlexBox>
        """
      xmlTree = XMLTree.fromString(xmlString)
      children = children :+ xmlTree.generateCompleteSpec()
    }

    if (show_ex_faculty) {
      xmlString = s"""
        <TitleBar>
            <TypographyText type="section-heading">
                Ex Faculty
            </TypographyText>
        </TitleBar>
      """
      xmlTree = XMLTree.fromString(xmlString)
      children = children :+ xmlTree.generateCompleteSpec()

      xmlString = s"""
        <FlexBox>
            ${facultyXMLString(exFaculty, show_description)}
        </FlexBox>
      """
      xmlTree = XMLTree.fromString(xmlString)
      children = children :+ xmlTree.generateCompleteSpec()
    }

    if (show_adjunct_faculty) {
      xmlString = s"""
        <TitleBar>
            <TypographyText type="section-heading">
                Adjunct Faculty
            </TypographyText>
        </TitleBar>
      """
      xmlTree = XMLTree.fromString(xmlString)
      children = children :+ xmlTree.generateCompleteSpec()

      xmlString = s"""
        <FlexBox>
            ${facultyXMLString(adjunctFaculty, show_description)}
        </FlexBox>
      """
      xmlTree = XMLTree.fromString(xmlString)
      children = children :+ xmlTree.generateCompleteSpec()
    }

    if (show_visiting_faculty) {
      xmlString = s"""
        <TitleBar>
            <TypographyText type="section-heading">
                Visiting Faculty
            </TypographyText>
        </TitleBar>
      """
      xmlTree = XMLTree.fromString(xmlString)
      children = children :+ xmlTree.generateCompleteSpec()

      xmlString = s"""
        <FlexBox>
            ${facultyXMLString(visitingFaculty, show_description)}
        </FlexBox>
      """
      xmlTree = XMLTree.fromString(xmlString)
      children = children :+ xmlTree.generateCompleteSpec()
    }
     if (show_professor_of_practice) {
      xmlString = s"""
        <TitleBar>
            <TypographyText type="section-heading">
                Professor Of Practice
            </TypographyText>
        </TitleBar>
      """
      xmlTree = XMLTree.fromString(xmlString)
      children = children :+ xmlTree.generateCompleteSpec()

      xmlString = s"""
        <FlexBox>
            ${facultyXMLString(professorOfPractice, show_description)}
        </FlexBox>
      """
      xmlTree = XMLTree.fromString(xmlString)
      children = children :+ xmlTree.generateCompleteSpec()
    }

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
      utils
        .getStringFromResponse(contactMap, "instituteWebmailAddress")
        .replace("@", "[at]")
    val address = utils.getStringFromResponse(jsonResult, "address")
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
      address,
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
    return HtmlSafe.text(interests.mkString(", "))
  }

  def getEmailString(email: String): String = {
    if (email != "") {
      return s"""<TypographyText type="intro-text">${email}</TypographyText>
               <Icon data-icon="email"></Icon>"""
    }
    return "";

  }

  def getLocationString(location: String): String = {
    if (location != "") {
      val unbrokenLocation =
        location.replaceAll("""(?i)\b(IIT)\s+(Roorkee)\b""", "$1&#160;$2")
      return s"""<TypographyText type="intro-text">${unbrokenLocation}</TypographyText>
               <Icon data-icon="location"></Icon>"""
    }
    return "";

  }

  def getContactString(phone: String): String = {
    if (phone != "") {
      return s"""<TypographyText type="intro-text">${phone}</TypographyText>
               <Icon data-icon="phone"></Icon>"""
    }

    return "";
  }

  def facultyCardXMLTemplate(
      data: Array[String],
      showDescription: Boolean = true
  ): String = {
    val xmlString = new StringBuilder

    xmlString.append(s"""<FacultyCard>
        <Image src="https://channeli.in/${data(0)}"></Image>
        <Info>
            <TypographyText type="intro-text">${data(1)}</TypographyText>
            <TypographyText type="intro-text-light">
            ${data(2)}</TypographyText>""")

    xmlString.append(getEmailString(data(4)));
    xmlString.append(getLocationString(data(5)));
    xmlString.append(getContactString(data(6)));

    val description =
      if (showDescription) s"<Description>${data(7)}</Description>" else ""
    xmlString.append(
      s""""</Info>
           $description
           <TextLink link="${data(3)}">READ MORE</TextLink>
           </FacultyCard>"""
    )

    return xmlString.result()
  }
  def facultyXMLString(
      list: List[Any],
      showDescription: Boolean = true
  ): StringBuilder = {
    var xmlString: StringBuilder = new StringBuilder

    def lastName(fullName: String): String =
    fullName.trim.split("\\s+").lastOption.getOrElse("").toLowerCase
    val sortedList = list
      .map(faculty =>
        (
          lastName(utils.getStringFromResponse(utils.getMapFromAny(faculty), "fullName")),

          faculty
        )
      )
      .sortBy(_._1)
      .map(_._2)

    sortedList.foreach { faculty =>
      {
        var facMap = utils.getMapFromAny(faculty)
        val cardData: Array[String] = getDataForCard(facMap)
        xmlString.append(facultyCardXMLTemplate(cardData, showDescription))
      }
    }
    xmlString
  }
}
