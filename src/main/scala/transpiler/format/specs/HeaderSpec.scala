package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class Header(val headerURL: String) extends LeafNodeComponent("") {
  override def componentName: String = "Header"

  val defaultHeaderURL: String = config.getLibraryConfig("default_header_url")

  override def rawType = Some(
    new HeaderType(config.getCSSClasses(componentName))
  )

}

object Header {
  def parseNode(xmlNode: xml.Node): Header = {

    return new Header(
      utils.getAttrib(xmlNode, "header-url")
    )

  }
}
