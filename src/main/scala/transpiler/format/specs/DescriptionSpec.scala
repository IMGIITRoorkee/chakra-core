package transpiler.format.specs

import scala.xml
import transpiler.format.specs.LeafNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class Description(
    innerText: String,
    val alignment: String,
    val font: String
) extends LeafNodeComponent(innerText) {

  override def componentName: String = "Description"

  override def rawType: Option[RawType] = Some(
    new DescriptionType(
      getCSSClasses(config.getCSSClasses(componentName)) :+ alignment :+ font
    )
  )
}

object Description {
  def parseNode(xmlNode: xml.Node, innerText: String): Description = {
    return new Description(
      innerText,
      utils.getAttrib(xmlNode, "alignment"),
      utils.getAttrib(xmlNode, "font")
    )

  }
}
