package transpiler.format.specs.dynamicComponents

import scala.xml
import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.types.FacultyProfileType
import transpiler.format.types._
import transpiler.format.XMLTree
import java.util.Base64
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class FacultyProfile(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "FacultyProfile"

  override def validChildren: Seq[String] =
    Seq(
      "FullWidthContainer",
      "FortySixtyContainer",
      "FirstContainer",
      "SecondContainer",
      "Footer"
    )

  override def rawType: Option[RawType] = Some(
    new FacultyProfileType(getCSSClasses(config.getCSSClasses(componentName)))
  )
}

object FacultyProfile {

  def parseNode(
      xmlNode: xml.Node
  ): FacultyProfile = {

    val employeeId: String = utils.getAttrib(xmlNode, "employee_id")
    val req_url: String = Array("faculty_profile", employeeId).mkString("/")
    val result: Map[String, Any] =
      utils.getDataFromApi(req_url, Map(), "omniport")

    val profileContainer = getDataForProfileContainer(result)
    val backgroundTab = getBackgroundTab(result)
    val projectsTab = getProjectsTab(result)
    val studentsTab = getStudentsTab(result)
    val educationTab = getEducationTab(result)
    val engagementTab = getEngagementsTab(result)
    val miscellaneousTab = getMiscellaneousTab(result)

    val tabContainer = getTabContainerXML(
      Array(
        backgroundTab,
        projectsTab,
        studentsTab,
        educationTab,
        engagementTab,
        miscellaneousTab
      )
    )
    val footer = s"<Footer></Footer>"

    println(tabContainer)

    var children_ = Seq[Component]()
    children_ =
      children_ :+ XMLTree.fromString(profileContainer).generateCompleteSpec()
    children_ =
      children_ :+ XMLTree.fromString(tabContainer).generateCompleteSpec()

    val footerXMLNode: XMLTree = XMLTree.fromString(footer)
    children_ = children_ :+ footerXMLNode.generateComponentSpec(
      footerXMLNode.rootDocumentNode
    )

    return new FacultyProfile(
      children_
    )
  }

  def getPublicationListXML(
      title: String,
      xmlStringChild: String
  ): String = {
    return s"""
        <TitleBar>
			<TypographyText type="sub-heading">
					$title
			</TypographyText>
		</TitleBar>
        <PublicationList>
			
			$xmlStringChild
		</PublicationList>
        """
  }
  def getTabContainerXML(
      tabs: Array[String]
  ): String = {
    val head = "<FullWidthContainer><TabContainer>"
    val foot = s"</TabContainer></FullWidthContainer>"
    var xmlString = ""
    for (tab <- tabs) {
      xmlString += tab
    }
    return head + xmlString + foot
  }

  def getModifiedPublicationListItemXML3(
      startDate: String,
      endDate: String,
      position: String,
      organisation: String
  ): String = {
    return s"""
        <PublicationListItem>
        	<TitleBar>
        		<TypographyText type="intro-text">
        			$organisation
        		</TypographyText>
        		<TypographyText type="intro-text">
        			$startDate $endDate
        		</TypographyText>
        	</TitleBar>
        	<TypographyText type="intro-text">
        		$position
        	</TypographyText>
        </PublicationListItem>"""
  }
  def getModifiedPublicationListItemXML4(
      name: String,
      institution: String,
      interest: String
  ): String = {
    return s"""
        <PublicationListItem>
        	<TitleBar>
        		<TypographyText type="intro-text">
        			$name
        		</TypographyText>
        	</TitleBar>
        	<TypographyText type="intro-text">
        		$institution
        	</TypographyText>
        	<TypographyText type="intro-text">
        		$interest
        	</TypographyText>
        </PublicationListItem>"""
  }

  def getProjectTableXML(
      title: String,
      content: String
  ): String = {

    val xmlString = new StringBuilder
    xmlString.append(s"""
        <TitleBar>
				<TypographyText type="sub-heading">
					$title
				</TypographyText>
		</TitleBar>
        """)
    xmlString.append("<Table>")

    xmlString.append(s"""
        <TableRow>
        <TableHeadCell>TOPIC</TableHeadCell>
        <TableHeadCell>START DATE</TableHeadCell>
        <TableHeadCell>FIELD</TableHeadCell>
        <TableHeadCell>DESCRIPTION</TableHeadCell>
        <TableHeadCell>FINANCIAL OUTLAY</TableHeadCell>
        <TableHeadCell>FUNDING AGENCY</TableHeadCell>
        <TableHeadCell>OTHER OFFICERS</TableHeadCell>
        </TableRow>
        """)
    xmlString.append(content)
    xmlString.append("</Table>")
    return xmlString.result()

  }
  def getProjectTableRow(
      startDate: String,
      topic: String,
      field: String,
      description: String,
      financialOutlay: String,
      fundingAgency: String,
      otherInvestigatingOfficers: String
  ): String = {
    return s"""
        <TableRow>
        <TableValueCell>$topic</TableValueCell>
        <TableValueCell>$startDate</TableValueCell>
        <TableValueCell>$field</TableValueCell>
        <TableValueCell>$description</TableValueCell>
        <TableValueCell>$financialOutlay</TableValueCell>
        <TableValueCell>$fundingAgency</TableValueCell>
        <TableValueCell>$otherInvestigatingOfficers
        </TableValueCell>
        </TableRow>
        """
  }
  //Table --- projects

  def getCurrentTabXMLString(
      title: String,
      content: String
  ): String = {
    return s"""
		<Tab>
			$title
            <Content>
                $content
            </Content>
		</Tab>
			
        """
  }
  def getCurrentTabBase64XMLString(
      title: String,
      content: String
  ): String = {
    return s"""
		<Tab>
			$title
            <Content isBase64="true">
                $content
            </Content>
		</Tab>
			
        """
  }

  def getProfileXMLString(
      imageSrc: String,
      interests: String,
      email: String,
      location: String,
      phone: String,
      website: String,
      resume: String
  ): String = {
    return s"""
  <FacultyProfCard>
    <TwentyEightyContainer>
      <FirstContainer>
        <Image title="" src="https://channeli.in$imageSrc">
        </Image>
      </FirstContainer>
      <SecondContainer>
        <Button link="$resume">
          Download Resume
        </Button>
        <Description>
          $interests
        </Description>
        <Info>
          <IconTypography>
            <Icon data-icon="email">
            </Icon>
            <TypographyText type="one-liner-captions">
              $email
            </TypographyText>
          </IconTypography>
          <IconTypography>
            <Icon data-icon="location">
            </Icon>
            <TypographyText type="intro-text">
              $location
            </TypographyText>
          </IconTypography>
        </Info>
        <Info>
          <IconTypography>
            <Icon data-icon="phone">
            </Icon>
            <TypographyText type="intro-text">
              $phone
            </TypographyText>
          </IconTypography>
          <IconTypography>
            <Icon data-icon="web_logo">
            </Icon>
            <TypographyText type="intro-text" link="$website">
              $website
            </TypographyText>
          </IconTypography>
        </Info>
      </SecondContainer>
    </TwentyEightyContainer>
  </FacultyProfCard>

        """
  }

  def getFacultyInterests(
      interests: List[Any]
  ): String = {
    utils.getXMLSafeString(interests.mkString(", "))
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

  def getDataForProfileContainer(
      jsonResult: Map[String, Any]
  ): String = {
    val contact_map = utils.getMapFromAny(
      utils.getMapFromResponse(jsonResult, "contactInformation")
    )
    val email =
      utils.getStringFromResponse(contact_map, "instituteWebmailAddress")
    val phone = getPhoneNumber(contact_map)

    return getProfileXMLString(
      imageSrc = utils.getStringFromResponse(jsonResult, "displayPicture"),
      interests =
        getFacultyInterests(utils.getListFromResponse(jsonResult, "interest")),
      email = email,
      phone = phone,
      website = utils.getStringFromResponse(jsonResult, "personalWebsite"),
      resume =
        s"https://channeli.in/${utils.getStringFromResponse(jsonResult, "resume")}",
      location = "--"
    )
  }

  def getEndDate(
      map: Map[String, Any]
  ): String = {
    utils.getStringFromResponse(map, "endDate") match {
      case ""          => " - Present"
      case str: String => " - " + str
    }
  }

  def getBackgroundTab(
      jsonResult: Map[String, Any]
  ): String = {

    val professionalBackgroundList =
      utils.getListFromResponse(jsonResult, "professionalBackground")
    val otherResponsibilitiesList =
      utils.getListFromResponse(jsonResult, "multiplePosts")
    var xmlStringOfProfessionalBackground = ""
    var xmlStringOfOtherResponsibilities = ""

    for (professionalBackground <- professionalBackgroundList) {
      val professionalBackgroundMap =
        utils.getMapFromAny(professionalBackground)
      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate =
          utils.getStringFromResponse(professionalBackgroundMap, "startDate"),
        endDate = getEndDate(professionalBackgroundMap),
        organisation = utils
          .getStringFromResponse(professionalBackgroundMap, "organisation"),
        position =
          utils.getStringFromResponse(professionalBackgroundMap, "position")
      )
      xmlStringOfProfessionalBackground += xmlListItem
    }
    for (multiplePost <- otherResponsibilitiesList) {
      val multiplePostMap = utils.getMapFromAny(multiplePost)
      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(multiplePostMap, "startDate"),
        endDate = getEndDate(multiplePostMap),
        organisation =
          utils.getStringFromResponse(multiplePostMap, "organisation"),
        position = utils.getStringFromResponse(multiplePostMap, "position")
      )
      xmlStringOfOtherResponsibilities += xmlListItem
    }
    xmlStringOfOtherResponsibilities = getPublicationListXML(
      "Other Responsibilities",
      xmlStringOfOtherResponsibilities
    )
    xmlStringOfProfessionalBackground = getPublicationListXML(
      "Professional Background",
      xmlStringOfProfessionalBackground
    )
    return getCurrentTabXMLString(
      "Background",
      xmlStringOfProfessionalBackground + xmlStringOfOtherResponsibilities
    )
  }

  def getEducationTab(
      jsonResult: Map[String, Any]
  ): String = {
    val educationList = utils.getListFromResponse(jsonResult, "education")
    val honourList = utils.getListFromResponse(jsonResult, "honour")
    var xmlStringOfEducation = ""
    var xmlStringOfHonours = ""
    for (edu <- educationList) {
      val eduMap = utils.getMapFromAny(edu)
      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(eduMap, "year"),
        endDate = "",
        organisation = utils.getStringFromResponse(eduMap, "institute"),
        position = Array(
          utils.getStringFromResponse(eduMap, "degree"),
          utils.getStringFromResponse(eduMap, "field")
        ).mkString(", ")
      )
      xmlStringOfEducation += xmlListItem
    }
    for (honour <- honourList) {
      val honourMap = utils.getMapFromAny(honour)
      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(honourMap, "year"),
        endDate = "",
        organisation = utils.getStringFromResponse(honourMap, "organisation"),
        position = utils.getStringFromResponse(honourMap, "award")
      )
      xmlStringOfHonours += xmlListItem
    }
    xmlStringOfEducation =
      getPublicationListXML("Educational Details", xmlStringOfEducation)
    xmlStringOfHonours =
      getPublicationListXML("Honors and Awards", xmlStringOfHonours)
    return getCurrentTabXMLString(
      "Education and Awards",
      xmlStringOfEducation + xmlStringOfHonours
    )
  }

  def getStudentsTab(
      jsonResult: Map[String, Any]
  ): String = {
    val doctorateList =
      utils.getListFromResponse(jsonResult, "supervisionDoctorate")

    var xmlStringOfDoctorates = ""
    for (doctorate <- doctorateList) {

      val doctorateMap = utils.getMapFromAny(doctorate)
      val scholarsName: String =
        utils.getStringFromResponse(doctorateMap, "scholarsName")
      val nameOfOtherSupervisors: String =
        utils.getStringFromResponse(doctorateMap, "nameOfOtherSupervisors")

      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(doctorateMap, "startDate"),
        endDate = getEndDate(doctorateMap),
        organisation = utils.getStringFromResponse(doctorateMap, "topic"),
        position =
          s"Other Supervisors: $nameOfOtherSupervisors, Scholar: $scholarsName"
      )
      xmlStringOfDoctorates += xmlListItem
    }
    xmlStringOfDoctorates =
      getPublicationListXML("PHDs Supervised", xmlStringOfDoctorates)
    return getCurrentTabXMLString("Students", xmlStringOfDoctorates)
  }
  def getProjectsTab(
      jsonResult: Map[String, Any]
  ): String = {
    val projectList = utils.getListFromResponse(jsonResult, "project")
    val scholarList = utils.getListFromResponse(jsonResult, "associateScholars")
    var xmlStringOfProjects = ""
    var xmlStringOfScholars = ""

    for (project <- projectList) {
      val projectMap = utils.getMapFromAny(project)
      val field: String = utils.getStringFromResponse(projectMap, "field")
      val topic: String = utils.getStringFromResponse(projectMap, "topic")
      val description: String =
        utils.getStringFromResponse(projectMap, "description")
      val financialOutlay: String =
        utils.getStringFromResponse(projectMap, "financialOutlay")
      val fundingAgency: String =
        utils.getStringFromResponse(projectMap, "fundingAgency")
      val otherInvestigatingOfficers: String =
        utils.getStringFromResponse(projectMap, "otherInvestigatingOfficers")
      val startDate = utils.getStringFromResponse(projectMap, "startDate")
      val xmlListItem: String = getProjectTableRow(
        startDate = startDate,
        topic = topic,
        field = field,
        description = description,
        financialOutlay = financialOutlay,
        fundingAgency = fundingAgency,
        otherInvestigatingOfficers = otherInvestigatingOfficers
      )
      xmlStringOfProjects += xmlListItem
    }

    for (scholar <- scholarList) {
      val scholarMap = utils.getMapFromAny(scholar)

      val institution: String =
        utils.getStringFromResponse(scholarMap, "institution")
      val scholarName: String =
        utils.getStringFromResponse(scholarMap, "scholarName")
      val interest: String = utils.getStringFromResponse(scholarMap, "interest")

      val xmlListItem: String = getModifiedPublicationListItemXML4(
        name = scholarName,
        institution = institution,
        interest = interest
      )
      xmlStringOfScholars += xmlListItem

    }

    xmlStringOfProjects =
      getProjectTableXML("Sponsored Research Projects", xmlStringOfProjects)
    xmlStringOfScholars =
      getPublicationListXML("Research Scholar Groups", xmlStringOfScholars)
    return getCurrentTabXMLString(
      "Research Projects",
      xmlStringOfProjects + xmlStringOfScholars
    )
  }

  def getMiscellaneousTab(
      result: Map[String, Any]
  ): String = {
    val xmlString: StringBuilder = new StringBuilder
    val miscellaneousList = utils.getListFromResponse(result, "miscellaneous")
    xmlString.append(s"<TabContainer type=\"secondary\">")
    miscellaneousList.foreach { nodeMap =>
      {
        val miscellaneousMap = utils.getMapFromAny(nodeMap)
        val heading = utils.getStringFromResponse(miscellaneousMap, "heading")
        val description = utils
          .getStringFromResponse(miscellaneousMap, "description")
        xmlString.append(
          getCurrentTabBase64XMLString(
            heading,
            new String(Base64.getEncoder().encode(description.getBytes()))
          )
        )

      }
    }
    xmlString.append(s"</TabContainer>")
    return (
      getCurrentTabXMLString("Miscellaneous", xmlString.result())
    )
  }

  def getEngagementsTab(
      jsonResult: Map[String, Any]
  ): String = {
    val memberShipList = utils.getListFromResponse(jsonResult, "membership")
    val engagementList =
      utils.getListFromResponse(jsonResult, "teachingengagement")
    val eventShortTermCoursesList =
      utils.getListFromResponse(jsonResult, "eventShortTermCourses")
    val eventConferencesList =
      utils.getListFromResponse(jsonResult, "eventConferences")
    val eventGuestLecturesList =
      utils.getListFromResponse(jsonResult, "eventGuestLectures")

    var xmlStringOfMemberShips = "";
    var xmlStringOfTeachingEngagements = "";
    var xmlStringOfCourses = "";
    var xmlStringOfConferences = "";
    var xmlStringOfLectures = "";

    for (membership <- memberShipList) {

      val memMap = utils.getMapFromAny(membership)

      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(memMap, "startDate"),
        endDate = getEndDate(memMap),
        organisation = utils.getStringFromResponse(memMap, "organisation"),
        position = utils.getStringFromResponse(memMap, "position")
      )
      xmlStringOfMemberShips += xmlListItem
    }
    for (engagement <- engagementList) {

      val engMap = utils.getMapFromAny(engagement)
      val courseTitle = utils.getStringFromResponse(engMap, "courseTitle")
      val courseCode = utils.getStringFromResponse(engMap, "courseCode")
      val course = new StringBuilder
      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(engMap, "semester"),
        endDate = "",
        organisation = course.append(s"$courseTitle ( $courseCode )").result(),
        position = ""
      )
      xmlStringOfTeachingEngagements += xmlListItem
    }
    for (eventShortTermCourses <- eventShortTermCoursesList) {

      val courseMap = utils.getMapFromAny(eventShortTermCourses)
      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(courseMap, "startDate"),
        endDate = getEndDate(courseMap),
        organisation = utils.getStringFromResponse(courseMap, "name"),
        position = utils.getStringFromResponse(courseMap, "sponsor")
      )
      xmlStringOfCourses += xmlListItem
    }
    for (eventConferences <- eventConferencesList) {

      val confMap = utils.getMapFromAny(eventConferences)
      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(confMap, "startDate"),
        endDate = getEndDate(confMap),
        organisation = utils.getStringFromResponse(confMap, "name"),
        position = utils.getStringFromResponse(confMap, "sponsor")
      )
      xmlStringOfConferences += xmlListItem
    }
    for (eventGuestLectures <- eventGuestLecturesList) {

      val guestMap = utils.getMapFromAny(eventGuestLectures)
      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(guestMap, "startDate"),
        endDate = getEndDate(guestMap),
        organisation = utils.getStringFromResponse(guestMap, "name"),
        position = utils.getStringFromResponse(guestMap, "sponsor")
      )
      xmlStringOfLectures += xmlListItem
    }

    xmlStringOfMemberShips =
      getPublicationListXML("MemberShips", xmlStringOfMemberShips)
    xmlStringOfCourses = getPublicationListXML(
      "Participation in Short courses",
      xmlStringOfCourses
    )
    xmlStringOfTeachingEngagements = getPublicationListXML(
      "Teaching Engagements",
      xmlStringOfTeachingEngagements
    )
    xmlStringOfConferences = getPublicationListXML(
      "Courses or Conference Organised",
      xmlStringOfConferences
    )
    xmlStringOfLectures =
      getPublicationListXML("Special Lectures", xmlStringOfLectures)

    return getCurrentTabXMLString(
      "Engagements",
      xmlStringOfMemberShips + xmlStringOfTeachingEngagements + xmlStringOfCourses + xmlStringOfConferences + xmlStringOfLectures
    )
  }

}
