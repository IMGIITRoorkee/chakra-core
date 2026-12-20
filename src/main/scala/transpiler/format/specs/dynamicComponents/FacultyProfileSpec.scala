package transpiler.format.specs.dynamicComponents

import scala.xml
import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.types.FacultyProfileType
import transpiler.format.types._
import transpiler.format.XMLTree
import java.nio.charset.StandardCharsets.UTF_8
import java.util.Base64
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class FacultyProfile(
  children: Seq[Component],
  val fullName: String = "",
  val designation: String = ""
) extends ParentNodeComponent(children) {

  override def componentName = "FacultyProfile"

  override def validChildren: Seq[String] =
    Seq(
      "FacultyProfCard",
      "FirstContainer",
      "SecondContainer"
    )

  override def rawType: Option[RawType] = Some(
    new FacultyProfileType(getCSSClasses(config.getCSSClasses(componentName)))
  )
}

object FacultyProfile {

  var hasPapers: Boolean = false
  var hasBooks: Boolean = false
  var hasCollabs: Boolean = false

  def parseNode(
      xmlNode: xml.Node
  ): FacultyProfile = {

    val employeeId: String = utils.getAttrib(xmlNode, "employee_id")
    val req_url: String = Array("faculty_profile", employeeId).mkString("/")
    val result: Map[String, Any] =
      utils.getDataFromApi(req_url, Map(), "omniport")

    val profileContainer = getDataForProfileContainer(result)
    val researchInterests = getInterestXML(result)
    val bioSketch = getBioSketchXML(result)
    val research = getResearchXML(result)
    val honoursAndAwards = getHonoursAndAwardsXML(result)
    val teachingEngagements = getTeachingEngagementXML(result)
    val students = getStudentsXML(result)
    val miscellaneous = getMiscellaneousXML(result)
    val firstContainer =
      s"<FirstContainer vertical-alignment=\"center\"></FirstContainer>"
    val listContainer = getListContainerXML(
      Array(
        researchInterests,
        bioSketch,
        research,
        honoursAndAwards,
        teachingEngagements,
        students,
        miscellaneous
      )
    )

    var children = Seq[Component]()

    children =
      children :+ XMLTree.fromString(profileContainer).generateCompleteSpec()
    children =
      children :+ XMLTree.fromString(firstContainer).generateCompleteSpec()
    children =
      children :+ XMLTree.fromString(listContainer).generateCompleteSpec()

    val fullName = utils.getStringFromResponse(result, "fullName")
    val designation = utils.getStringFromResponse(result, "designation")

    return new FacultyProfile(
      children,
      fullName = fullName,
      designation = designation
    )
  }

  // utils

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

  def getEndDate(
      map: Map[String, Any]
  ): String = {
    utils.getStringFromResponse(map, "endDate") match {
      case ""          => " - Present"
      case str: String => " - " + str
    }
  }

  def getCurrentContentXMLString(
      sectionHeading: String,
      content: String,
      hasId: Boolean = false
  ): String = {
    val id: String = hasId match {
      case true  => sectionHeading.toLowerCase().replace(" ", "")
      case false => ""
    }
    return s"""
            <TypographyText type="section-heading-blue" id="$id">
              $sectionHeading
            </TypographyText>
              $content
        """

  }

  def getBase64edContent(
      heading: String,
      htmlString: String
  ): String = {
    return s"""
    <TitleBar>
			<TypographyText type="sub-heading" id="${heading
        .toLowerCase()
        .replace(" ", "")}">
        $heading
      </TypographyText>
		</TitleBar>
    <Content isBase64="true">
        $htmlString
    </Content>
    """
  }
  def getListContainerXML(
      nestedLists: Array[String]
  ): String = {
    val head = s"<SecondContainer vertical-alignment=\"center\">"
    val foot = s"</SecondContainer>"
    var xmlString = ""
    for (nest <- nestedLists) {
      xmlString += nest
    }
    return head + xmlString + foot
  }

  // publication list

  def getPublicationListXML(
      title: String,
      xmlStringChild: String
  ): String = {
    return s"""
    <TitleBar>
			<TypographyText type="sub-heading" id="${title
        .toLowerCase()
        .replace(" ", "")}">
      $title
    </TypographyText>
		</TitleBar>
    <PublicationList>	
			$xmlStringChild
		</PublicationList>
        """
  }
  def getBooksListXML(
      isbnCode: String,
      contributions: String,
      editors: String,
      title: String,
      year: String,
      publisher: String,
      pages: String,
      volumes: String,
      authors: String
  ): String = {
    val xmlBuilder: StringBuilder = new StringBuilder
    xmlBuilder.append(s"""
        <PublicationListItem>
        	<TitleBar>
        		<TypographyText type="intro-text">
        			$title
        		</TypographyText>
        		<TypographyText type="intro-text">
        			${hasField(year, "Year:", ",")} ${hasField(isbnCode, "ISBN:")}
        		</TypographyText>
        	</TitleBar>
          """)
    authors match {
      case "" =>
      case _: String => {
        xmlBuilder.append(s"""
            <TypographyText type="intro-text">
        			$authors ${hasField(publisher, "|")}
        		</TypographyText>""")
      }
    }

    xmlBuilder.append(s"""
    <TypographyText type="intro-text">
      ${hasField(contributions, "Contribution:", ",")} 
      ${hasField(
        pages,
        "Pages:",
        ","
      )} 
      ${hasField(
        volumes,
        "Volumes:"
      )}
      </TypographyText>""")

    xmlBuilder.append(s"""</PublicationListItem>""")
    xmlBuilder.result
  }
  // publication list item types
  def hasField(
      value: String,
      identifier: String = "",
      seperator: String = ""
  ): String = {
    value match {
      case "" => ""
      case _: String => {
        identifier + " " + value + " " + seperator
      }
    }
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
        		<TypographyText type="intro-text-light">
        			$organisation
        		</TypographyText>
        		<TypographyText type="intro-text-light">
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
  def getPublicationListItemXML5(
      year: String,
      title: String,
      authors: String,
      publisher: String,
      journal: String,
      pages: String,
      volumes: String
  ): String = {
    val xmlBuilder: StringBuilder = new StringBuilder
    xmlBuilder.append(s"""
        <PublicationListItem>
        	<TitleBar>
        		<TypographyText type="intro-text">
        			$title
        		</TypographyText>
        		<TypographyText type="intro-text">
        			$year
        		</TypographyText>
        	</TitleBar>
          """)
    authors match {
      case "" =>
      case _: String => {
        xmlBuilder.append(s"""
            <TypographyText type="intro-text">
        			$authors ${hasField(publisher, "|")}
        		</TypographyText>""")
      }
    }

    xmlBuilder.append(s"""
    <TypographyText type="intro-text">
      ${hasField(journal, "Journal:")} 
      ${hasField(
        pages,
        "Pages:",
        ","
      )} 
      ${hasField(
        volumes,
        "Volumes:",
        ","
      )}
      </TypographyText>""")

    xmlBuilder.append(s"""</PublicationListItem>""")
    xmlBuilder.result
  }
  // Table Structure

  def getProjectTableXML(
      title: String,
      content: String
  ): String = {

    val xmlString = new StringBuilder
    xmlString.append(s"""
        <TitleBar>
          <TypographyText type="sub-heading" id="${title
        .toLowerCase()
        .replace(" ", "")}">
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
    xmlString.append(s"</Table>")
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

  // utils over //

  // profile card

  def getProfileXMLString(
      imageSrc: String,
      interests: String,
      fullName: String,
      designation: String,
      email: String,
      location: String = "--",
      phone: String,
      website: String,
      resume: String
  ): String = {
    val modifiedEmail = email.replace("@", "[at]")
    val modifiedDesignation =
      designation.split(" ").map(_.capitalize).mkString(" ")
    val resumeXML =
      if (resume.isEmpty) ""
      else s"""<Button link="https://channeli.in$resume">
				Download Resume
			</Button>"""
    var locationXML = ""
    if (location.length() > 0)
      locationXML = s"""
        <IconTypography>
					<Icon data-icon="location">
					</Icon>
					<TypographyText type="intro-text">
						$location
					</TypographyText>
				</IconTypography>
      """
    var websiteXML = ""
    if (website.length() > 0) {
      val websiteUrls = website.split(",").map(_.trim).filter(_.nonEmpty)

      val escapedUrls = websiteUrls.map { site =>
        site
          .replace("&", "&amp;")
          .replace("<", "&lt;")
          .replace(">", "&gt;")
          .replace("\"", "&quot;")
          .replace("'", "&apos;")
      }

      websiteXML = s"""
<Info>
  ${escapedUrls
          .map(site => s"""
  <IconTypography>
    <Icon data-icon="website">
    </Icon>
    <TypographyText type="intro-text" link="$site">
      $site
    </TypographyText>
  </IconTypography>
  """).mkString("")}
</Info>
"""
    }
    s"""
    <FacultyProfCard>
	<TwentyEightyContainer>
		<FirstContainer vertical-alignment=\"center\">
			<Image title="" src="https://channeli.in$imageSrc">
			</Image>
		</FirstContainer>
		<SecondContainer vertical-alignment=\"center\">
			$resumeXML
			<TypographyText type="intro-text">
				$fullName
			</TypographyText>
			<Description>
				$modifiedDesignation
			</Description>
			<Info>
				<IconTypography>
					<Icon data-icon="email">
					</Icon>
					<TypographyText type="intro-text" link="mailto: $email">
						$modifiedEmail
					</TypographyText>
				</IconTypography>
				$locationXML
			</Info>
			<Info>
				<IconTypography>
					<Icon data-icon="phone">
					</Icon>
					<TypographyText type="intro-text">
						$phone
					</TypographyText>
				</IconTypography>
				$websiteXML
			</Info>
		</SecondContainer>
	</TwentyEightyContainer>
</FacultyProfCard>

    """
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
      fullName = utils.getStringFromResponse(jsonResult, "fullName"),
      designation = utils.getStringFromResponse(jsonResult, "designation"),
      email = email,
      phone = phone,
      website = utils.getStringFromResponse(jsonResult, "personalWebsite"),
      resume = utils.getStringFromResponse(jsonResult, "resume"),
      location = utils.getStringFromResponse(jsonResult, "address")
    )
  }

  def getInterestXML(
      jsonResult: Map[String, Any]
  ): String = {
    val interests = getFacultyInterests(
      utils.getListFromResponse(jsonResult, "interest")
    )

    var xmlStringOfInterests = s"""
    <Description>
				$interests
		</Description>
    """

    if (xmlStringOfInterests.length() > 0)
      getCurrentContentXMLString(
        "Research Interests",
        xmlStringOfInterests,
        true
      )
    else ""
  }

  // bio-sketch
  def getBioSketchXML(
      jsonResult: Map[String, Any]
  ): String = {
    val xmlStringForBioSketch: StringBuilder = new StringBuilder

    val educationList = utils.getListFromResponse(jsonResult, "education")

    val professionalBackgroundList =
      utils.getListFromResponse(jsonResult, "professionalBackground")

    val otherResponsibilitiesList =
      utils.getListFromResponse(jsonResult, "multiplePosts")

    var xmlStringOfEducation = ""
    var xmlStringOfProfessionalBackground = ""

    for (edu <- educationList) {
      val eduMap = utils.getMapFromAny(edu)
      val institute = utils.getStringFromResponse(eduMap, "institute")
      val city = utils.getStringFromResponse(eduMap, "city")
      val state = utils.getStringFromResponse(eduMap, "state")
      val country = utils.formatCountryResponse(
        utils.getStringFromResponse(eduMap, "country")
      )
      val organisationItem =
        utils.getCommaSeparatedString(Array(institute, city, state, country))
      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(eduMap, "year"),
        endDate = "",
        organisation = organisationItem,
        position = Array(
          utils.getStringFromResponse(eduMap, "degree"),
          utils.getStringFromResponse(eduMap, "field")
        ).mkString(", ")
      )
      xmlStringOfEducation += (xmlListItem)
    }
    xmlStringOfEducation =
      getPublicationListXML("Educational Details", xmlStringOfEducation)

    xmlStringForBioSketch.append(xmlStringOfEducation)

    for (professionalBackground <- professionalBackgroundList) {
      val professionalBackgroundMap =
        utils.getMapFromAny(professionalBackground)
      val org =
        utils.getStringFromResponse(professionalBackgroundMap, "organisation")
      val city = utils.getStringFromResponse(professionalBackgroundMap, "city")
      val state =
        utils.getStringFromResponse(professionalBackgroundMap, "state")
      val country = utils.formatCountryResponse(
        utils.getStringFromResponse(professionalBackgroundMap, "country")
      )
      val organisationItem =
        utils.getCommaSeparatedString(Array(org, city, state, country))
      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate =
          utils.getStringFromResponse(professionalBackgroundMap, "startDate"),
        endDate = getEndDate(professionalBackgroundMap),
        organisation =
          utils.getStringFromResponse(professionalBackgroundMap, "position"),
        position = organisationItem
      )
      xmlStringOfProfessionalBackground += (xmlListItem)
    }

    xmlStringOfProfessionalBackground = getPublicationListXML(
      "Professional Background",
      xmlStringOfProfessionalBackground
    )

    if (!professionalBackgroundList.isEmpty)
      xmlStringForBioSketch.append(xmlStringOfProfessionalBackground)

    if (xmlStringForBioSketch.length() > 0)
      getCurrentContentXMLString(
        "BioSketch",
        xmlStringForBioSketch.result
      )
    else ""
  }

  // bio sketch over

  // Research
  def getResearchXML(
      jsonResult: Map[String, Any]
  ): String = {

    val xmlStringForResearch: StringBuilder = new StringBuilder
    val projectList = utils.getListFromResponse(jsonResult, "project")
    val publicationsList = utils.getListFromResponse(jsonResult, "paper")
    val booksList = utils.getListFromResponse(jsonResult, "book")
    val collaborationsList =
      utils.getListFromResponse(jsonResult, "collaboration")
    val miscellaneousList =
      utils.getListFromResponse(jsonResult, "miscellaneous")

    var xmlStringOfProjects = ""
    var xmlStringOfPublications = ""
    var xmlStringOfBooks = ""
    var xmlStringOfCollaborations = ""
    var xmlStringOfMiscellaneous = ""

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
      val collaboratingInstitute =
        utils.getStringFromResponse(projectMap, "collaboratingInstitute")
      val country = utils.formatCountryResponse(
        utils.getStringFromResponse(projectMap, "country")
      )
      val fundingAgencyItem = utils.getCommaSeparatedString(
        Array(fundingAgency, collaboratingInstitute, country)
      )
      val xmlListItem: String = getProjectTableRow(
        startDate = startDate,
        topic = topic,
        field = field,
        description = description,
        financialOutlay = financialOutlay,
        fundingAgency = fundingAgencyItem,
        otherInvestigatingOfficers = otherInvestigatingOfficers
      )
      xmlStringOfProjects += xmlListItem
    }
    for (paper <- publicationsList) {
      val paperMap = utils.getMapFromAny(paper)
      val title: String = utils.getStringFromResponse(paperMap, "title")
      val journal: String = utils.getStringFromResponse(paperMap, "journal")
      val authors: String = utils.getStringFromResponse(paperMap, "authors")
      val publisher: String = utils.getStringFromResponse(paperMap, "publisher")
      val year: String = utils.getStringFromResponse(paperMap, "year")
      val pages: String = utils.getStringFromResponse(paperMap, "pages")
      val volumes: String = utils.getStringFromResponse(paperMap, "volumes")
      xmlStringOfPublications += getPublicationListItemXML5(
        year,
        title,
        authors,
        publisher,
        journal,
        pages,
        volumes
      )
    }
    for (book <- booksList) {
      val bookMap = utils.getMapFromAny(book)
      val editors: String = utils.getStringFromResponse(bookMap, "editors")
      val contributions: String =
        utils.getStringFromResponse(bookMap, "contribution")
      val isbnCode: String = utils.getStringFromResponse(bookMap, "isbnCode")
      val authors: String = utils.getStringFromResponse(bookMap, "authors")
      val publisher: String = utils.getStringFromResponse(bookMap, "publisher")
      val year: String = utils.getStringFromResponse(bookMap, "year")
      val pages: String = utils.getStringFromResponse(bookMap, "pages")
      val volumes: String = utils.getStringFromResponse(bookMap, "volumes")
      val title: String = utils.getStringFromResponse(bookMap, "title")
      xmlStringOfBooks += getBooksListXML(
        isbnCode = isbnCode,
        contributions = contributions,
        editors = editors,
        title = title,
        year = year,
        publisher = publisher,
        pages = pages,
        volumes = volumes,
        authors = authors
      )
    }

    for (collab <- collaborationsList) {
      val collabMap = utils.getMapFromAny(collab)
      val topic: String = utils.getStringFromResponse(collabMap, "topic")
      val organisation: String =
        utils.getStringFromResponse(collabMap, "organisation")
      val country: String = utils.formatCountryResponse(
        utils.getStringFromResponse(collabMap, "country")
      )
      val city: String = utils.getStringFromResponse(collabMap, "city")
      xmlStringOfCollaborations += getModifiedPublicationListItemXML3(
        startDate = "",
        endDate = "",
        organisation = topic,
        position =
          utils.getCommaSeparatedString(Array(organisation, city, country))
      )
    }

    xmlStringOfProjects = getProjectTableXML("Projects", xmlStringOfProjects)
    xmlStringOfPublications =
      getPublicationListXML("Publications", xmlStringOfPublications)
    xmlStringOfBooks = getPublicationListXML("Books", xmlStringOfBooks)
    xmlStringOfCollaborations =
      getPublicationListXML("Collaborations", xmlStringOfCollaborations)

    if (!projectList.isEmpty) xmlStringForResearch.append(xmlStringOfProjects)
    if (!publicationsList.isEmpty) {
      hasPapers = true
      xmlStringForResearch.append(xmlStringOfPublications)
    }
    if (!booksList.isEmpty) {
      hasBooks = true
      xmlStringForResearch.append(xmlStringOfBooks)
    }
    if (!collaborationsList.isEmpty) {
      hasCollabs = true
      xmlStringForResearch.append(xmlStringOfCollaborations)
    }
    // TODO: book, paper, collaboration --> what are the different fields to be shown in the table

    miscellaneousList.foreach { nodeMap =>
      {
        val miscellaneousMap = utils.getMapFromAny(nodeMap)
        val heading = utils.getStringFromResponse(miscellaneousMap, "heading")
        val description = utils
          .getStringFromResponse(miscellaneousMap, "description")

        if (!hasPapers) {
          if (heading.contains("Paper") || heading.contains("Publication")) {
            xmlStringOfMiscellaneous += getBase64edContent(
              "Publications",
              Base64.getEncoder().encodeToString(description.getBytes(UTF_8))
            )
          }
        }
        if (!hasBooks) {
          if (heading.contains("Book")) {
            xmlStringOfMiscellaneous += getBase64edContent(
              "Books",
              Base64.getEncoder().encodeToString(description.getBytes(UTF_8))
            )
          }
        }
        if (!hasCollabs) {
          if (heading.contains("Collaboration")) {
            xmlStringOfMiscellaneous += getBase64edContent(
              "Collaborations",
              Base64.getEncoder().encodeToString(description.getBytes(UTF_8))
            )
          }
        }

        if (heading.contains("Patent")) {
          xmlStringOfMiscellaneous += getBase64edContent(
            "Patents",
            Base64.getEncoder().encodeToString(description.getBytes(UTF_8))
          )
        }
      }
    }

    if (!xmlStringOfMiscellaneous.isEmpty()) {
      xmlStringForResearch.append(xmlStringOfMiscellaneous)
    }
    if (xmlStringForResearch.length() > 0)
      getCurrentContentXMLString(
        "Research",
        xmlStringForResearch.result
      )
    else ""
  }

  // Research over

  // Honours and Awards
  def getHonoursAndAwardsXML(
      jsonResult: Map[String, Any]
  ): String = {

    val xmlStringForHonoursAndAwards: StringBuilder = new StringBuilder

    val honourList = utils.getListFromResponse(jsonResult, "honour")
    val memberShipList = utils.getListFromResponse(jsonResult, "membership")

    var xmlStringOfHonours = ""
    var xmlStringOfMemberShips = ""

    for (honour <- honourList) {
      val honourMap = utils.getMapFromAny(honour)
      val placeOfAward = utils.getStringFromResponse(honourMap, "placeOfAward")
      val city = utils.getStringFromResponse(honourMap, "city")
      val org = utils.getStringFromResponse(honourMap, "organisation")
      val country = utils.formatCountryResponse(
        utils.getStringFromResponse(honourMap, "country")
      )
      val organisationItem =
        utils.getCommaSeparatedString(Array(org, placeOfAward, city, country))
      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(honourMap, "year"),
        endDate = "",
        organisation = organisationItem,
        position = utils.getStringFromResponse(honourMap, "award")
      )
      xmlStringOfHonours += xmlListItem
    }
    xmlStringOfHonours = getPublicationListXML("Honors", xmlStringOfHonours)

    if (!honourList.isEmpty)
      xmlStringForHonoursAndAwards.append(xmlStringOfHonours)

    for (membership <- memberShipList) {

      val memMap = utils.getMapFromAny(membership)
      val country = utils.formatCountryResponse(
        utils.getStringFromResponse(memMap, "country")
      )

      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(memMap, "startDate"),
        endDate = getEndDate(memMap),
        organisation =
          if (country == "None")
            utils.getStringFromResponse(memMap, "organisation")
          else
            Array(
              utils.getStringFromResponse(memMap, "organisation"),
              country
            ).mkString(", "),
        position = utils.getStringFromResponse(memMap, "position")
      )
      xmlStringOfMemberShips += xmlListItem
    }
    xmlStringOfMemberShips =
      getPublicationListXML("MemberShips", xmlStringOfMemberShips)

    if (!memberShipList.isEmpty)
      xmlStringForHonoursAndAwards.append(xmlStringOfMemberShips)

    if (xmlStringForHonoursAndAwards.length() > 0)
      getCurrentContentXMLString(
        "Honors And Awards",
        xmlStringForHonoursAndAwards.result
      )
    else ""
  }

  // Honours Over

  // Teaching Engagements

  def getTeachingEngagementXML(
      jsonResult: Map[String, Any]
  ): String = {

    val xmlStringForTeachingEngagements: StringBuilder = new StringBuilder
    val engagementList =
      utils.getListFromResponse(jsonResult, "teachingengagement")

    var xmlStringOfTeachingEngagements = ""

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

    xmlStringOfTeachingEngagements = getPublicationListXML(
      "Teaching Engagements",
      xmlStringOfTeachingEngagements
    )

    if (!engagementList.isEmpty)
      xmlStringForTeachingEngagements.append(xmlStringOfTeachingEngagements)

    if (xmlStringForTeachingEngagements.length() > 0)
      getCurrentContentXMLString(
        "Teaching Engagements",
        xmlStringForTeachingEngagements.result
      )
    else ""
  }

  // Teaching Engagements Over

  // Students
  def getStudentsXML(
      jsonResult: Map[String, Any]
  ): String = {
    val xmlStringForStudents: StringBuilder = new StringBuilder

    val doctorateList =
      utils.getListFromResponse(jsonResult, "supervisionDoctorate")

    val scholarList = utils.getListFromResponse(jsonResult, "associatescholar")

    val projectList =
      utils.getListFromResponse(jsonResult, "supervisionProject")

    var xmlStringOfDoctorates = ""
    var xmlStringOfScholars = ""

    for (doctorate <- doctorateList) {

      val doctorateMap = utils.getMapFromAny(doctorate)
      val scholarsName: String =
        utils.getStringFromResponse(doctorateMap, "scholarsName")
      val nameOfOtherSupervisors: String =
        utils.getStringFromResponse(doctorateMap, "nameOfOtherSupervisors")
      val topic = utils.getStringFromResponse(doctorateMap, "topic")
      val country = utils.formatCountryResponse(
        utils.getStringFromResponse(doctorateMap, "country")
      )
      val organisationItem =
        utils.getCommaSeparatedString(Array(topic, country))

      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(doctorateMap, "startDate"),
        endDate = getEndDate(doctorateMap),
        organisation = organisationItem,
        position =
          s"Other Supervisors: $nameOfOtherSupervisors, Scholar: $scholarsName"
      )
      xmlStringOfDoctorates += xmlListItem
    }

    for (project <- projectList) {
      val projectMap = utils.getMapFromAny(project)
      val scholarsName: String =
        utils.getStringFromResponse(projectMap, "scholarsName")
      val nameOfOtherSupervisors: String =
        utils.getStringFromResponse(projectMap, "nameOfOtherSupervisors")
      val topic = utils.getStringFromResponse(projectMap, "topic")
      val country = utils.formatCountryResponse(
        utils.getStringFromResponse(projectMap, "country")
      )
      val organisationItem =
        utils.getCommaSeparatedString(Array(topic, country))

      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(projectMap, "startDate"),
        endDate = getEndDate(projectMap),
        organisation = organisationItem,
        position =
          s"Other Supervisors: $nameOfOtherSupervisors, Scholar: $scholarsName"
      )
      xmlStringOfDoctorates += xmlListItem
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

    xmlStringOfDoctorates =
      getPublicationListXML("SuperVisions", xmlStringOfDoctorates)

    xmlStringOfScholars =
      getPublicationListXML("Associate Scholars", xmlStringOfScholars)

    if (!doctorateList.isEmpty)
      xmlStringForStudents.append(xmlStringOfDoctorates)
    if (!scholarList.isEmpty) xmlStringForStudents.append(xmlStringOfScholars)

    if (xmlStringForStudents.length() > 0)
      getCurrentContentXMLString(
        "Students",
        xmlStringForStudents.result
      )
    else ""
  }
  // Students Over

  // Miscellaneous
  def getMiscellaneousXML(
      jsonResult: Map[String, Any]
  ): String = {
    val xmlStringForMiscellaneous: StringBuilder = new StringBuilder

    // Events

    val eventShortTermCoursesList =
      utils.getListFromResponse(jsonResult, "eventShortTermCourses")
    val eventConferencesList =
      utils.getListFromResponse(jsonResult, "eventConferences")
    val eventGuestLecturesList =
      utils.getListFromResponse(jsonResult, "eventGuestLectures")
    val eventSeminarsList =
      utils.getListFromResponse(jsonResult, "eventSeminars")
    val eventInvitationList =
      utils.getListFromResponse(jsonResult, "eventInvitation")

    var eventList =
      eventShortTermCoursesList ++ eventConferencesList ++ eventGuestLecturesList ++ eventSeminarsList ++ eventInvitationList

    eventList = eventList
      .map(eventMap =>
        (
          // A missing or non-numeric priority sorts last instead of failing the page.
          utils
            .getStringFromResponse(utils.getMapFromAny(eventMap), "priority")
            .trim
            .toIntOption
            .getOrElse(Int.MaxValue),
          eventMap
        )
      )
      .sortBy(_._1)
      .map(_._2)

    val visitList = utils.getListFromResponse(jsonResult, "visit")

    val miscellaneousList =
      utils.getListFromResponse(jsonResult, "miscellaneous")

    val otherResponsibilitiesList =
      utils.getListFromResponse(jsonResult, "multiplePosts")

    var xmlStringOfEvents = ""
    var xmlStringOfVisits = ""
    var xmlStringOfMiscellaneous = ""
    var xmlStringOfOtherResponsibilities = ""

    for (event <- eventList) {

      val eventMap = utils.getMapFromAny(event)
      val name = utils.getStringFromResponse(eventMap, "name")
      val country = utils.formatCountryResponse(
        utils.getStringFromResponse(eventMap, "country")
      )
      val organisationItem = utils.getCommaSeparatedString(Array(name, country))
      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(eventMap, "startDate"),
        endDate = getEndDate(eventMap),
        organisation = organisationItem,
        position = utils.getStringFromResponse(eventMap, "sponsor")
      )
      xmlStringOfEvents += xmlListItem
    }

    for (visit <- visitList) {
      val visitMap = utils.getMapFromAny(visit)
      val place = utils.getStringFromResponse(visitMap, "place")
      val city = utils.getStringFromResponse(visitMap, "city")
      val state = utils.getStringFromResponse(visitMap, "state")
      val country = utils.formatCountryResponse(
        utils.getStringFromResponse(visitMap, "country")
      )
      val organisationItem =
        utils.getCommaSeparatedString(Array(place, city, state, country))
      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(visitMap, "date"),
        endDate = "",
        organisation = organisationItem,
        position = utils.getStringFromResponse(visitMap, "purpose")
      )
      xmlStringOfVisits += xmlListItem
    }

    miscellaneousList.foreach { nodeMap =>
      {
        val miscellaneousMap = utils.getMapFromAny(nodeMap)
        val heading = utils.getStringFromResponse(miscellaneousMap, "heading")
        val description = utils
          .getStringFromResponse(miscellaneousMap, "description")

        if (shouldShowHeadingUnderMiscellaneous(heading)) {
          xmlStringOfMiscellaneous += getBase64edContent(
            heading,
            Base64.getEncoder().encodeToString(description.getBytes(UTF_8))
          )
        }

      }
    }

    for (multiplePost <- otherResponsibilitiesList) {
      val multiplePostMap = utils.getMapFromAny(multiplePost)
      val org = utils.getStringFromResponse(multiplePostMap, "organisation")
      val city = utils.getStringFromResponse(multiplePostMap, "city")
      val state = utils.getStringFromResponse(multiplePostMap, "state")
      val country = utils.formatCountryResponse(
        utils.getStringFromResponse(multiplePostMap, "country")
      )
      val organisationItem =
        utils.getCommaSeparatedString(Array(org, city, state, country))
      val xmlListItem: String = getModifiedPublicationListItemXML3(
        startDate = utils.getStringFromResponse(multiplePostMap, "startDate"),
        endDate = getEndDate(multiplePostMap),
        organisation = utils.getStringFromResponse(multiplePostMap, "position"),
        position = organisationItem
      )
      xmlStringOfOtherResponsibilities += xmlListItem
    }
    xmlStringOfOtherResponsibilities = getPublicationListXML(
      "Administrative Positions",
      xmlStringOfOtherResponsibilities
    )

    xmlStringOfEvents = getPublicationListXML(
      "Events",
      xmlStringOfEvents
    )
    xmlStringOfVisits = getPublicationListXML(
      "Visits",
      xmlStringOfVisits
    )

    if (!eventList.isEmpty) xmlStringForMiscellaneous.append(xmlStringOfEvents)
    if (!visitList.isEmpty) xmlStringForMiscellaneous.append(xmlStringOfVisits)
    if (!otherResponsibilitiesList.isEmpty)
      xmlStringForMiscellaneous.append(xmlStringOfOtherResponsibilities)
    if (!miscellaneousList.isEmpty)
      xmlStringForMiscellaneous.append(xmlStringOfMiscellaneous)

    if (xmlStringForMiscellaneous.length() > 0)
      getCurrentContentXMLString(
        "Miscellaneous",
        xmlStringForMiscellaneous.result,
        true
      )
    else ""
  }

  def shouldShowHeadingUnderMiscellaneous(
      heading: String
  ): Boolean = {
    if (
      (heading.contains("Paper") || heading.contains(
        "Publication"
      )) && !hasPapers
    ) {
      return false
    }
    if (heading.contains("Book") && !hasBooks) {
      return false
    }
    if (heading.contains("Collaboration") && !hasCollabs) {
      return false
    }
    if (heading.contains("Patent")) {
      return false
    }
    return true
  }
}
