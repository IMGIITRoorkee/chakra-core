package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class NormalAccordion(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "NormalAccordion"

  override def rawType = Some(
    new NormalAccordionType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] =
    config.getPossibleChildren(componentName)

}

object NormalAccordion {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): NormalAccordion = {
    return new NormalAccordion(children)
  }
}

class Item(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "Item"

  override def rawType = Some(
    new ItemType(
      getCSSClasses(config.getCSSClasses(componentName))
    )
  )

  override def validChildren: Seq[String] =
    config.getPossibleChildren(componentName)

}

object Item {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): Item = {

    return new Item(children)
  }
}

class ImageAccordion(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName: String = "ImageAccordion"
  override def rawType: Option[RawType] = Some(
    new ImageAccordionType(getCSSClasses(config.getCSSClasses(componentName)))
  )
  override def validChildren: Seq[String] =
    config.getPossibleChildren(componentName)
}

object ImageAccordion {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): ImageAccordion = {

    return new ImageAccordion(children)
  }
}
