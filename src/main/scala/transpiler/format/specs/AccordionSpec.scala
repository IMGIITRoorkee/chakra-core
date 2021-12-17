package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class Accordion(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "Accordion"

  override def rawType = Some(
    new AccordionType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] =
    config.getPossibleChildren(componentName)

}

object Accordion {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): Accordion = {
    return new Accordion(children)
  }
}

class Category(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "Category"

  override def rawType = Some(
    new CategoryType(
      getCSSClasses(config.getCSSClasses(componentName))
    )
  )

  override def validChildren: Seq[String] =
    config.getPossibleChildren(componentName)

}

object Category {
  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): Category = {

    return new Category(children)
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
