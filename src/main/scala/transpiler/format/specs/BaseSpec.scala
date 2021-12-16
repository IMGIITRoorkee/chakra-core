package transpiler.format.specs

import transpiler.format.types._

/* A trait representing all components */
abstract class Component(innerText: String, inverted: Boolean = false) {
  def componentName: String
  def rawType: Option[RawType]
  def getInnerText: String = innerText
  def getCSSClasses(confCSSClasses: List[String]): List[String] = {
    if (inverted)
      return confCSSClasses ++ List("inverted")
    else
      return confCSSClasses
  }
}

/* This abstrace class represents every component which can possibly have a child */
abstract class ParentNodeComponent(
    children: Seq[Component],
    innerText: String = "",
    inverted: Boolean = false
) extends Component(innerText, inverted) {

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

/* This abstart class represent every component which will be in the leaf node of tree */
abstract class LeafNodeComponent(
    innerText: String = "",
    inverted: Boolean = false
) extends Component(innerText, inverted)
