package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class TitleBar(
    children: Seq[Component]
) extends ParentNodeComponent(children) {

  override def componentName = "TitleBar"

  override def rawType = Some(
    new TitleBarType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren = config.getPossibleChildren(componentName)

}

object TitleBar {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): TitleBar = {

    return new TitleBar(children)

  }

}
