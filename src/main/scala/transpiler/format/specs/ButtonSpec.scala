package transpiler.format.specs

import transpiler.format.specs.LeafNodeComponent
import transpiler.format.types._

import transpiler.format.utils.{JSONConfig => config}

abstract class Button(children: Seq[Component], innerText: String)
    extends ParentNodeComponent(children, innerText) {}

class FloatingButton(children: Seq[Component], innerText: String)
    extends Button(children, innerText) {

  override def componentName = "FloatingButton"
  override def rawType = Some(
    new FloatingButtonType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq("Image")

}

object FloatingButton {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): FloatingButton = {

    return new FloatingButton(children, innerText)
  }

}
