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
RawType is a trait every rawType for a component inherits from.
This method writes
 */
abstract class RawType {

  def styleClass: String = ???

  def writeHeader(): Unit = ???

  def writeFooter(): Unit = ???

  def writeText(innerText: String): Unit =
    ???

  def write(
      component: Component
  ): Unit = {

    writeHeader()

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

        writeText(parentNode.getInnerText)
      }

      case leafNode: LeafNodeComponent =>

    }

    ioWriter.dec

    writeFooter()

  }

}
