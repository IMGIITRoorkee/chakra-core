package transpiler.format.specs

import transpiler.format.specs.{ParentNodeComponent, LeafNodeComponent}
import transpiler.format.types._
import transpiler.format.CustomException
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}

/*
This spec contains all the common HTML Document elements
we'll have i.e The Head component, body component etc will
be implemented here.
 */
class HTML(children: Seq[Component], innerText: String, val lang: String)
    extends ParentNodeComponent(children, innerText) {

  def componentName: String = "HTML"
  def validChildren: Seq[String] = Seq("Head", "Body")
  def rawType: Option[RawType] = Some(
    new HTMLType(getCSSClasses(config.getCSSClasses(componentName)))
  )
}

object HTML {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): HTML = {

    return new HTML(children, innerText, utils.getAttrib(xmlNode, "lang"))
  }

}

class Body(children: Seq[Component], innerText: String)
    extends ParentNodeComponent(children, innerText) {
  override def componentName: String = "Body"

  override def rawType: Option[RawType] = Some(
    new BodyType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq()

}

object Body {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): Body = {

    return new Body(children, innerText)

  }

}
