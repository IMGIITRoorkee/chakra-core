package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class FlexBox(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ParentNodeComponent(children, innerText, inverted) {

  override def componentName = "FlexBox"

  override def rawType = Some(
    new FlexBoxType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren =
    Seq("Description", "Icon", "FullWidthContainer", "MenuItem")

}

object FlexBox {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): FlexBox = {

    return new FlexBox(children, innerText, utils.getInverted(xmlNode))

  }

}
