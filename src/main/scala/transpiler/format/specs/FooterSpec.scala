package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class Footer() extends LeafNodeComponent("") {
  override def componentName: String = "Footer"

  override def rawType = Some(
    new FooterType(config.getCSSClasses(componentName))
  )

}

object Footer {
  def parseNode(xmlNode: xml.Node): Footer = {

    return new Footer()

  }
}
