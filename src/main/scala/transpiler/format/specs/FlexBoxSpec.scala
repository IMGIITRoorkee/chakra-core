package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config}

class FlexBox(
    children: Seq[Component],
    innerText: String
) extends ParentNodeComponent(children, innerText) {

  override def componentName = "FlexBox"

  override def rawType = Some(
    new FlexBoxType(config.getCSSClasses(componentName))
  )

  override def validChildren = Seq("Description", "Icon", "FullWidthContainer")

}

object FlexBox {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): FlexBox = {

    return new FlexBox(children, innerText)

  }

}
