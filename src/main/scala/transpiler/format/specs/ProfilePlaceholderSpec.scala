package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class ProfilePlaceholder(
    children: Seq[Component],
    val link: String
) extends ParentNodeComponent(children, "") {

  override def componentName = "ProfilePlaceholder"

  override def rawType = Some(
    new ProfilePlaceholderType(
      getCSSClasses(config.getCSSClasses(componentName))
    )
  )

  override def validChildren = Seq("Description", "Icon", "FullWidthContainer")

}

object ProfilePlaceholder {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): ProfilePlaceholder = {

    return new ProfilePlaceholder(
      children,
      utils.getAttrib(xmlNode, "link")
    )

  }

}
