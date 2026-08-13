package transpiler.format.specs.dynamicComponents

import transpiler.format.XMLTree
import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.utils.{SpecUtils => utils, JSONConfig => config}
import transpiler.format.types.{AlumniListType, RawType}
import transpiler.format.CustomException
import transpiler.format.types.NoticeListType

class AlumniList(children: List[Component])
    extends ParentNodeComponent(children) {
  override def componentName: String = "AlumniList"

  override def rawType: Option[RawType] = Some(
    new AlumniListType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq("Table")

}

object AlumniList {

  def getAlumniXML(json: Map[String, Any], branchName: String): String = {
    val xmlString = new StringBuilder

    xmlString.append(s"""
        <TableRow>
        <TableValueCell>${utils
      .getStringFromResponse(json, "enrolmentNumber")}</TableValueCell>
        <TableValueCell>${utils
      .getStringFromResponse(json, "fullName")}</TableValueCell>
        </TableRow>
        """)
    xmlString.result()

  }

  def getAlumniListXML(students: List[Any], branchName: String): String = {

    val xmlString = new StringBuilder

    xmlString.append("<Table>")

    // Adding all the column names
    xmlString.append(s"""
    <TableRow>
    <TableHeadCell>ENROLMENT NO.</TableHeadCell>
    <TableHeadCell>NAME</TableHeadCell>
    </TableRow>
    """)

    students.foreach { student =>
      student match {
        case s: Map[String, Any] @unchecked =>
          xmlString.append(getAlumniXML(s, branchName))
        case _ =>
      }

    }

    xmlString.append("</Table>")

    xmlString.result()

  }

  def parseNode(xmlNode: xml.Node): AlumniList = {
    val branchName = utils.getAttrib(xmlNode, "branch")
    val year = utils.getAttrib(xmlNode, "year")
    (branchName, year) match {
      case ("", _) => throw CustomException("Branch Name empty in Alumni List")
      case (_, "") => throw CustomException("Year empty in Alumni List")

      case _ =>
    }

    val response = utils.getDataFromApi(
      s"alumni_list/",
      Map(
        "branch_name" -> branchName,
        "year" -> year
      ),
      "omniport"
    )

    val xmlTree = XMLTree.fromString(
      getAlumniListXML(
        utils.getListFromResponse(response, "alumniList"),
        branchName
      )
    )

    val childrenSpec = xmlTree.generateCompleteSpec()

    new AlumniList(List(childrenSpec))
  }

}
