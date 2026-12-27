package transpiler.format.specs

import transpiler.format.specs.{ParentNodeComponent, LeafNodeComponent}
import transpiler.format.specs.dynamicComponents.FacultyProfile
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

    // If this page contains a FacultyProfile, override the Head's title/description
    // using the fresh data from Omniport present on the FacultyProfile component.
    def findFacultyIn(comp: Component): Option[FacultyProfile] = comp match {
      case fp: FacultyProfile => Some(fp)
      case p: ParentNodeComponent =>
        p.getChildren.view.flatMap(findFacultyIn).headOption
      case _ => None
    }

    val facultyOpt: Option[FacultyProfile] = children.view.flatMap(findFacultyIn).headOption

    val newChildren: Seq[Component] = (facultyOpt, children.find(_.componentName == "Head")) match {
      case (Some(fac), Some(h)) =>
        val originalHead = h.asInstanceOf[Head]

        // build overriding meta tags
        val metaTitle = new Meta("", "", fac.fullName, "", "title", "")
        val metaDesc = new Meta("", "", fac.designation, "", "description", "")
        val ogTitle = new Meta("", "", fac.fullName, "", "", "og:title")
        val ogDesc = new Meta("", "", fac.designation, "", "", "og:description")
        val twTitle = new Meta("", "", fac.fullName, "", "twitter:title", "")
        val twDesc = new Meta("", "", fac.designation, "", "twitter:description", "")

        val overrideKeysName = Set("title", "description", "twitter:title", "twitter:description")
        val overrideKeysProp = Set("og:title", "og:description")

        val remaining = originalHead.getChildren.filter {
          case m: Meta => !(overrideKeysName.contains(m.name) || overrideKeysProp.contains(m.property))
          case _      => true
        }

        // Keep charset first so the declaration stays in the first 1024 bytes.
        val (charsetMetas, otherChildren) = remaining.partition {
          case m: Meta => m.charset.nonEmpty
          case _       => false
        }

        val replacedHead = new Head(
          charsetMetas ++ Seq(metaTitle, metaDesc, ogTitle, ogDesc, twTitle, twDesc) ++ otherChildren,
          originalHead.getInnerText,
          fac.fullName
        ).locatedAt(originalHead.location)

        children.map {
          case _: Head => replacedHead
          case other   => other
        }

      case _ => children
    }

    val lang = utils.getAttrib(xmlNode, "lang").trim
    return new HTML(newChildren, innerText, if (lang.isEmpty) defaultLang else lang)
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
