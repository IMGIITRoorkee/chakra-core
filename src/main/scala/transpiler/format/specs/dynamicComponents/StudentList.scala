package transpiler.format.specs.dynamicComponents

import transpiler.format.XMLTree
import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.utils.{SpecUtils => utils, JSONConfig => config}
import transpiler.format.types.{StudentListType, RawType}
import transpiler.format.CustomException
import transpiler.format.types.NoticeListType

class StudentList(children: List[Component])
    extends ParentNodeComponent(children) {
  override def componentName: String = "StudentList"

  override def rawType: Option[RawType] = Some(
    new StudentListType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq("Table")

}

object StudentList {

  def getStudentXML(json: Map[String, Any], program: String): String = {
    val xmlString = new StringBuilder

    xmlString.append(s"""
        <TableRow>
        <TableValueCell>${utils
      .getStringFromResponse(json, "enrolmentNumber")}</TableValueCell>
        <TableValueCell>${utils
      .getStringFromResponse(json, "fullName")}</TableValueCell>
      <TableValueCell>${utils.getXMLSafeString(program)}</TableValueCell>
        </TableRow>
        """)
    xmlString.result()

  }

  def getStudentListXML(students: List[Any], program: String): String = {

    val xmlString = new StringBuilder

    xmlString.append("<Table>")

    // Adding all the column names
    xmlString.append(s"""
    <TableRow>
    <TableHeadCell>ENROLMENT NO.</TableHeadCell>
    <TableHeadCell>NAME</TableHeadCell>
    <TableHeadCell>PROGRAM</TableHeadCell>
    </TableRow>
    """)

    students.foreach { student =>
      student match {
        case s: Map[String, Any] @unchecked =>
          xmlString.append(getStudentXML(s, program))
        case _ =>
      }

    }

    xmlString.append("</Table>")

    xmlString.result()

  }

  def programLabel(xmlNode: xml.Node): String =
    utils.getAttrib(xmlNode, "program").trim match {
      case ""      => utils.getAttrib(xmlNode, "branch")
      case program => program
    }

  def parseNode(xmlNode: xml.Node): StudentList = {
    val branchName = utils.getAttrib(xmlNode, "branch")
    branchName match {
      case "" => throw CustomException("Branch Name empty in Student List")
      case _  =>
    }
    val queryParams = Seq(("branch_name" -> branchName)) ++ {
      utils.getAttrib(
        xmlNode,
        "year"
      ) match {
        case ""    => Nil
        case value => Seq(("year" -> value))
      }
    }

    val response = utils.getDataFromApi(
      s"student_list/",
      Map(queryParams: _*), // Some funky type ascription scala magic :p
      "omniport"
    )

    val xmlTree = XMLTree.fromString(
      getStudentListXML(
        utils.getListFromResponse(response, "studentList"),
        programLabel(xmlNode)
      )
    )

    val childrenSpec = xmlTree.generateCompleteSpec()

    new StudentList(List(childrenSpec))
  }

}
