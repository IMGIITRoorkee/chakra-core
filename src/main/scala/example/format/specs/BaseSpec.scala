package example.format.specs

import example.format.types._

/* A trait representing all components */
sealed trait Component {
  def componentName: String
  def rawType: Option[RawType]
}

/* This abstrace class represents every component which can possibly have a child */
abstract class ParentNodeComponent(
    children: Seq[Component]
) extends Component {

  def validChildren: Seq[String]

  def isChildValid(child: Component): Boolean = {
    return validChildren.contains(child.componentName)
  }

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
abstract class LeafNodeComponent(parent: ParentNodeComponent) extends Component
