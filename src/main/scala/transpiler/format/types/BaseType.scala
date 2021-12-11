package transpiler.format.types

import transpiler.format.specs.Component

import transpiler.format.StringLanguageOutputWriter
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

  def writeHeader(ioWriter: StringLanguageOutputWriter): Unit = ???

  def writeFooter(ioWriter: StringLanguageOutputWriter): Unit = ???

  def writeHtml(ioWriter: StringLanguageOutputWriter, innerHtml: String): Unit =
    ???

  def write(
      ioWriter: StringLanguageOutputWriter,
      component: Component
  ): Unit = {

    writeHeader(ioWriter)

    ioWriter.inc

    component match {
      case parentNode: ParentNodeComponent => {
        parentNode.getChildren.foreach { child =>
          {
            child.rawType match {
              case Some(typObj) => typObj.write(ioWriter, child)
              case None => throw CustomException("Type Object Not found")
            }
          }

        }

        writeHtml(ioWriter, parentNode.getInnerHtml)
      }

      case leafNode: LeafNodeComponent =>

    }

    ioWriter.dec

    writeFooter(ioWriter)

  }

}
/*
<SampleTag>
  innerHtml
  <Children1>
  <children2>
</SampleTag>

 */
