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

    val lang = utils.getAttrib(xmlNode, "lang").trim
    return new HTML(children, innerText, if (lang.isEmpty) defaultLang else lang)
  }

  val defaultLang = "en"

  // Hindi pages are published from the Hindi folder directly under the XML root.
  def langForPath(path: String): String = {
    val folders = path.split("[/\\\\]").toSeq
    if (folders.sliding(2).contains(Seq("XML", "Hindi"))) "hi" else defaultLang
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

class Meta(
    innerText: String,
    val charset: String,
    val content: String,
    val httpEquiv: String,
    val name: String,
    val property: String
) extends LeafNodeComponent(innerText) {

  override def componentName: String = "Meta"

  override def rawType: Option[RawType] = Some(
    new MetaType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object Meta {

  def parseNode(
      xmlNode: xml.Node,
      innerText: String
  ): Meta = {

    return new Meta(
      innerText,
      utils.getAttrib(xmlNode, "charset"),
      utils.getAttrib(xmlNode, "content"),
      utils.getAttrib(xmlNode, "http-equiv"),
      utils.getAttrib(xmlNode, "name"),
      utils.getAttrib(xmlNode, "property")
    )

  }

}

class Head(children: Seq[Component], innerText: String, val title: String)
    extends ParentNodeComponent(children, innerText) {

  override def componentName: String = "Head"

  override def rawType: Option[RawType] = Some(
    new HeadType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq("Meta")

}

object Head {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): Head = {

    // Let's manually add a meta viewport child here. To override viewport settings!!

    val viewportMeta =
      new Meta("", "", "width=device-width, initial-scale=1.0", "", "viewport", "")
    // Charset leads the head so the declaration lands in the first 1024 bytes.
    val charsetMeta = new Meta("", "utf-8", "", "", "", "")
    return new Head(
      Seq(charsetMeta) ++ children ++ Seq(viewportMeta),
      innerText,
      utils.getAttrib(xmlNode, "title")
    )
  }

}
