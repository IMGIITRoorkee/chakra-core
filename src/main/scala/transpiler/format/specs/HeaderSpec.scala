package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class Header(val headerType: String) extends LeafNodeComponent("") {
  override def componentName: String = "Header"

  override def rawType = Some(
    new HeaderType(config.getCSSClasses(componentName) ++ (headerType match {
      case "" => List("")
      case _  => List("department")
    }))
  )

}

object Header {
  def parseNode(xmlNode: xml.Node): Header = {

    return new Header(
      utils.getAttrib(xmlNode, "type")
    )

  }
}
