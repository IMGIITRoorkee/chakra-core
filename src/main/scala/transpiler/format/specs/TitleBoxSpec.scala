package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class TitleBox(
    children: Seq[Component]
) extends ParentNodeComponent(children, "", false) {

  override def componentName = "TitleBox"

  override def rawType = Some(
    new TitleBoxType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren = Seq("Breadcrumb", "TypographyText")

}

object TitleBox {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): TitleBox = {

    return new TitleBox(children)

  }

}
