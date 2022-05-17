package transpiler.format.types

import transpiler.format.specs.Component

import transpiler.format.utils.{
  JSONConfig,
  StringLanguageOutputWriter => ioWriter
}
import transpiler.format.CustomException

// import scala.concurrent.Await

class FooterType(cssClasses: List[String]) extends CachedType(cssClasses) {

  // Headers are fixed components, and difficult to make.
  // So we simply copy the HTML Content given in a file and paste it here
  override def writeHeader(component: Component): Unit = {}
  override def writeFooter(): Unit = {}
  override def writeBody(component: Component): Unit = {

    val footerURL = JSONConfig.getLibraryConfig("default_footer_url")
    val footer: String = cacheResult("footer", footerURL)

    ioWriter.puts(footer)
  }

}
