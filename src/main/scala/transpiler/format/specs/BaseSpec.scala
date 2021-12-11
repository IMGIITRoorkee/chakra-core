package transpiler.format.specs

import transpiler.format.types._

/* A trait representing all components */
sealed trait Component {
  def componentName: String
  def rawType: Option[RawType]

}

/* This abstrace class represents every component which can possibly have a child */
abstract class ParentNodeComponent(
    children: Seq[Component],
    innerHtml: String
) extends Component {

  def validChildren: Seq[String]

  def getChildren: Seq[Component] = children

  def isChildValid(child: Component): Boolean = {
    return validChildren.contains(child.componentName)
  }

  def getInnerHtml: String = innerHtml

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
abstract class LeafNodeComponent(parent: ParentNodeComponent, innerHtml: String)
    extends Component
