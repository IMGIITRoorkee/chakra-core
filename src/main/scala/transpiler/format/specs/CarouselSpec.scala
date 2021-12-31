package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class Carousel(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "Carousel"

  override def rawType = Some(
    new FlexBoxType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren = Seq("FluidImage")

}

object Carousel {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): Carousel = {

    return new Carousel(children)

  }

}
