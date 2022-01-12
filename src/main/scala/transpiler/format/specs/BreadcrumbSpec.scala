package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class Breadcrumb(
    children: Seq[Component]
) extends ParentNodeComponent(children, "", false) {

  override def componentName = "Breadcrumb"

  override def rawType = Some(
    new BreadcrumbType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren = Seq("Icon", "TextLink")

}

object Breadcrumb {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): Breadcrumb = {

    return new Breadcrumb(children)

  }

}
