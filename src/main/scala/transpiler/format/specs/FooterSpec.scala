package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class Footer(val footerConfig: String) extends LeafNodeComponent("") {
  override def componentName: String = "Footer"

  val defaultFooterURL: String = config.getLibraryConfig("default_footer_url")

  override def rawType = Some(
    new FooterType(config.getCSSClasses(componentName))
  )

}

object Footer {
  def parseNode(xmlNode: xml.Node, footer: String = ""): Footer = {
    return new Footer(footer)
  }
}
