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

    // Only the first slide is visible at load; the rest download when the carousel reaches them.
    val slides = children.zipWithIndex.map {
      case (image: FluidImage, index) if index > 0 => image.withLazyLoad
      case (child, _)                               => child
    }
    return new Carousel(slides)

  }

}
