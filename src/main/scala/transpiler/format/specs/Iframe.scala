package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class Iframe(val src: String, val height: String, val title: String) extends LeafNodeComponent("") {
  override def componentName: String = "Iframe"

  override def rawType = Some(
    new IframeType(config.getCSSClasses(componentName))
  )

}

object Iframe {
  def parseNode(xmlNode: xml.Node): Iframe = {

    return new Iframe(
      utils.getAttrib(xmlNode, "src"),
      utils.getAttrib(xmlNode, "height"),
      utils.getAttrib(xmlNode, "title")
    )

  }
}
