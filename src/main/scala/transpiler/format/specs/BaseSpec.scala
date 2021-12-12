package transpiler.format.specs

import transpiler.format.types._

/* A trait representing all components */
abstract class  Component(innerText: String) {
  def componentName: String
  def rawType: Option[RawType]
  def getInnerText: String = innerText
}

/* This abstrace class represents every component which can possibly have a child */
abstract class ParentNodeComponent(
    children: Seq[Component],
    innerText: String
) extends Component(innerText) {

  def validChildren: Seq[String]

  def getChildren: Seq[Component] = children

  def isChildValid(child: Component): Boolean = {
    return validChildren.contains(child.componentName)
  }

  // def getInnerText: String = innerText

  def isChildrenValid(): Boolean = {
    children.foreach { child =>
      {
        if (!isChildValid(child)) { return false }
      }
    }
    true
  }

}

/* This abstart class represent every compoennt which will be in the leaf node of tree */
abstract class LeafNodeComponent(parent: ParentNodeComponent, innerText: String)
    extends Component(innerText)
