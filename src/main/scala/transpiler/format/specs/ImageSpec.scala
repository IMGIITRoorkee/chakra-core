package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

abstract class ImageSpec(innerText: String, val src: String)
    extends LeafNodeComponent(innerText) {}

class Image(innerText: String, src: String) extends ImageSpec(innerText, src) {

  override def componentName: String = "Image"

  override def rawType: Option[RawType] = Some(
    new ImageType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object Image {

  def parseNode(xmlNode: xml.Node): Image = {

    return new Image("", utils.getAttrib(xmlNode, "src"))

  }
}

class FluidImage(innerText: String, src: String)
    extends ImageSpec(innerText, src) {

  override def componentName: String = "FluidImage"

  override def rawType: Option[RawType] = Some(
    new ImageType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object FluidImage {

  def parseNode(xmlNode: xml.Node): FluidImage = {

    return new FluidImage("", utils.getAttrib(xmlNode, "src"))

  }

}

class Icon(val dataIcon: String) extends LeafNodeComponent {

  override def componentName: String = "Icon"

  override def rawType: Option[RawType] = Some(
    new IconType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  def validIcons: Seq[String] = Seq("research, download", "stats_students_dark")

}

object Icon {

  def parseNode(xmlNode: xml.Node): Icon = {

    return new Icon(utils.getAttrib(xmlNode, "data-icon"))

  }

}
