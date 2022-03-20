package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class Tab(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ParentNodeComponent(children, innerText, inverted) {

  override def componentName = "Tab"

  override def rawType = Some(
    new TabType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren = Seq("Content")

}

object Tab {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): Tab = {

    return new Tab(
      children,
      innerText,
      utils.getInverted(xmlNode)
    )

  }

}

class Content(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false,
    val isBase64: Boolean = true
) extends ParentNodeComponent(children, innerText, inverted) {

  override def componentName = "Content"

  override def rawType = Some(
    new ContentType(getCSSClasses(config.getCSSClasses(componentName)))
  )
  override def validChildren: Seq[String] =
    Seq("Typography", "Button", "FullWidthContainer")

}

object Content {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): Content = {
    val isBase64: Boolean = utils.getAttrib(xmlNode, "isBase64") match {
      case "true" => true
      case _      => false
    }
    return new Content(
      children,
      innerText,
      utils.getInverted(xmlNode),
      isBase64
    )

  }

}
