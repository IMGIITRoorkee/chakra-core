package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

class Tabs(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ParentNodeComponent(children, innerText, inverted) {

  override def componentName = "Tabs"

  override def rawType = Some(
    new TabsType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren = Seq("Tab")

}

object Tabs {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): Tabs = {

    return new Tabs(
      children,
      innerText,
      utils.getInverted(xmlNode)
    )

  }

}

class Tab(
    innerText: String,
    inverted: Boolean = false
) extends LeafNodeComponent(innerText, inverted) {

  override def componentName = "Tab"

  override def rawType = Some(
    new TabType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object Tab {

  def parseNode(
      xmlNode: xml.Node,
      innerText: String
  ): Tab = {

    return new Tab(innerText, utils.getInverted(xmlNode))

  }

}

class Contents(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ParentNodeComponent(children, innerText, inverted) {

  override def componentName = "Contents"

  override def rawType = Some(
    new ContentsType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren = Seq("Content")

}

object Contents {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): Contents = {

    return new Contents(children, innerText, utils.getInverted(xmlNode))

  }

}

class Content(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ParentNodeComponent(children, innerText, inverted) {

  override def componentName = "Content"

  override def rawType = Some(
    new ContentType(getCSSClasses(config.getCSSClasses(componentName)))
  )
  override def validChildren: Seq[String] = Seq("Typography", "Button", "FullWidthContainer")

}

object Content {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): Content = {

    return new Content(children, innerText, utils.getInverted(xmlNode))

  }

}
