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
abstract class RawType(cssClasses: List[String]) {

  def htmlTag = "div"

  def writeHeader(component: Component): Unit = {
    ioWriter.puts(s"<$htmlTag class=\"${cssClasses.mkString(" ")}\" >")
  }

  def writeFooter(): Unit = {
    ioWriter.puts(s"</$htmlTag>")
  }

  def writeText(
      innerText: String
  ): Unit = {
    ioWriter.puts(innerText)
  }

  def write(
      component: Component
  ): Unit = {

    writeHeader(component)

    ioWriter.inc

    component match {
      case parentNode: ParentNodeComponent => {
        parentNode.getChildren.foreach { child =>
          {
            child.rawType match {
              case Some(typObj) => typObj.write(child)
              case None => throw CustomException("Type Object Not found")
            }
          }

        }
      }

      case leafNode: LeafNodeComponent =>

    }

    writeText(component.getInnerText)
    ioWriter.dec

    writeFooter()

  }

}
