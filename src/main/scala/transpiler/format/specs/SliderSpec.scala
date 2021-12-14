package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class Slider(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "Slider"

  override def rawType = Some(
    new SliderType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren = Seq("Card")

}

object Slider {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): Slider = {
    return new Slider(children)
  }

}
