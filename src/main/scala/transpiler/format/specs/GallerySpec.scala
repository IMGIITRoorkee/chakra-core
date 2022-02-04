package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class Gallery(
    children: Seq[Component]
) extends ParentNodeComponent(children) {
    override def componentName = "Gallery"
    
    override def rawType = Some(
    new GalleryType(getCSSClasses(config.getCSSClasses(componentName)))
    )
    
    override def validChildren = Seq("FluidImage")
}

object Gallery {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): Gallery = {

    return new Gallery(children)

  }

}