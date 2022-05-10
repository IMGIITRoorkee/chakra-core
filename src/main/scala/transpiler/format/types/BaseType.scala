package transpiler.format.types

import transpiler.format.specs.Component

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.{
  Component,
  ParentNodeComponent,
  LeafNodeComponent
}
import transpiler.format.CustomException

/*
RawType is an abstract class every rawType for a component inherits from.
It has a styleClass list for the css classes that it uses
 */
abstract class RawType(cssClasses: List[String], id: String = "") {

  def htmlTag = "div"

  // Filtering out the listif it contains "" or null beacuse of a
  // option atribute not present in the XML Component to avoid blank
  // spaces in class name and then converting List to String
  def writeHeader(component: Component): Unit = {
    val header: StringBuilder = new StringBuilder
    header.append(
      s"<$htmlTag class=\"${cssClasses.filter(p => p != null && !p.equals("")).mkString(" ")}\""
    )
    id match {
      case "" =>
      case _  => header.append(s"id=\"$id\"")
    }
    header.append(s">")
    ioWriter.puts(header.result)
  }

  def writeFooter(): Unit = {
    ioWriter.puts(s"</$htmlTag>")
  }

  def writeText(
      innerText: String
  ): Unit = {
    ioWriter.puts(innerText)
  }

  def writeBody(component: Component): Unit = {

    component match {
      case parentNode: ParentNodeComponent => {
        parentNode.getChildren.foreach { child =>
          {
            child.rawType match {
              case Some(typObj) => typObj.write(child)
              case None =>
                throw CustomException(
                  s"Type Object Not found for ${child.componentName}"
                )
            }
          }

        }
      }

      case leafNode: LeafNodeComponent =>

    }

  }

  def write(
      component: Component
  ): Unit = {

    writeHeader(component)

    ioWriter.inc
    writeBody(component)
    writeText(component.getInnerText)
    ioWriter.dec

    writeFooter()

  }

}
