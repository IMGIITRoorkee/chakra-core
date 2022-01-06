package transpiler.format.types

import transpiler.format.specs.Header
import transpiler.format.specs.Component

import transpiler.format.utils.{
  JSONConfig,
  StringLanguageOutputWriter => ioWriter
}
import transpiler.format.CustomException
import scala.io.Source

class HeaderType(cssClasses: List[String]) extends RawType(cssClasses) {

  // Headers are fixed components, and difficult to make.
  // So we simply copy the HTML Content given in a file and paste it here
  override def writeHeader(component: Component): Unit = {}
  override def writeFooter(): Unit = {}

  override def writeBody(component: Component): Unit = {

    component match {
      case headerSpec: Header => {

        var headerFileName: String = ""
        headerSpec.headerType match {
          case "" => headerFileName = JSONConfig.getLibraryConfig("header_main")
          case headerType =>
            headerFileName = JSONConfig.getLibraryConfig(headerType)
        }
        val source = Source.fromFile(headerFileName)
        val lines =
          try source.mkString
          finally source.close()

        ioWriter.puts(lines)

        var menuFileName: String = JSONConfig.getLibraryConfig("menu")
        val menuSource = Source.fromFile(menuFileName)
        val menuLines =
          try menuSource.mkString
          finally menuSource.close()

        ioWriter.puts(menuLines)
      }
      case _: Component => throw CustomException("Wrong component")
    }

  }

}
