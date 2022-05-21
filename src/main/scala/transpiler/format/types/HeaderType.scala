package transpiler.format.types

import transpiler.format.specs.Header
import transpiler.format.specs.Component

import transpiler.format.utils.{
  JSONConfig,
  StringLanguageOutputWriter => ioWriter
}
import transpiler.format.CustomException

class HeaderType(cssClasses: List[String]) extends CachedType(cssClasses) {

  // Headers are fixed components, and difficult to make.
  // So we simply copy the HTML Content given in a file and paste it here

  override def writeHeader(component: Component): Unit = {}
  override def writeFooter(): Unit = {}

  override def writeBody(component: Component): Unit = {

    component match {
      case headerSpec: Header => {
        var headerURL: String =
          headerSpec.headerURL match {
            case "" => headerSpec.defaultHeaderURL
            case url =>
              url
          }
        val header: String = cacheResult(headerURL, headerURL)
        ioWriter.puts(header)
      }
      case _: Component => throw CustomException("Wrong component")
    }

  }

}
