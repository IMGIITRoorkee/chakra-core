package transpiler.format.specs

import transpiler.format.specs.LeafNodeComponent
import transpiler.format.types._
import transpiler.format.CustomException
import transpiler.format.utils.{SpecUtils => utils}

import transpiler.format.utils.{JSONConfig => config}

class FloatingButton(children: Seq[Component], innerText: String)
    extends ParentNodeComponent(children, innerText) {

  override def componentName = "FloatingButton"
  override def rawType = Some(
    new FloatingButtonType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq("Image")

}

object FloatingButton {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String
  ): FloatingButton = {

    return new FloatingButton(children, innerText)
  }

}

abstract class ButtonSpec(
    innerText: String,
    inverted: Boolean = false,
    val link: String
) extends LeafNodeComponent(innerText, inverted) {
  def getLink: String = link
}

class Button(innerText: String, inverted: Boolean = false, link: String)
    extends ButtonSpec(innerText, inverted, link) {
  override def componentName = "Button"
  override def rawType: Option[RawType] = Some(
    new ButtonType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object Button {

  def parseNode(
      xmlNode: xml.Node,
      innerText: String
  ): Button = {
    var link = utils.getAttrib(xmlNode, "link")
    link = link.replace("%3D", "=");
    return new Button(innerText, utils.getInverted(xmlNode), link)
  }

}

class TextLink(
    innerText: String,
    inverted: Boolean = false,
    link: String,
    isBlue: Boolean = false
) extends ButtonSpec(innerText, inverted, link) {
  override def componentName = "TextLink"
  override def rawType: Option[RawType] = Some(
    new SimpleLinkType(
      getCSSClasses(
        config.getCSSClasses(componentName)
      ) ++ (if (isBlue) List("blue") else List())
    )
  )
}

object TextLink {

  def parseNode(
      xmlNode: xml.Node,
      innerText: String
  ): TextLink = {
    var link = utils.getAttrib(xmlNode, "link")
    link = link.replace("%3D", "=");
    return new TextLink(
      innerText,
      utils.getInverted(xmlNode),
      link,
      utils.getBooleanAttrib(xmlNode, "blue")
    )
  }

}

class ArrowLink(
    innerText: String,
    inverted: Boolean = false,
    link: String,
    isBlue: Boolean = false
) extends ButtonSpec(innerText, inverted, link) {

  override def componentName = "ArrowLink"
  override def rawType: Option[RawType] = Some(
    new SimpleLinkType(
      getCSSClasses(
        config.getCSSClasses(componentName)
      ) ++ (if (isBlue) List("blue") else List())
    )
  )
}

object ArrowLink {

  def parseNode(
      xmlNode: xml.Node,
      innerText: String
  ): ArrowLink = {
    var link = utils.getAttrib(xmlNode, "link")
    link = link.replace("%3D", "=");
    return new ArrowLink(
      innerText,
      utils.getInverted(xmlNode),
      link,
      utils.getBooleanAttrib(xmlNode, "blue")
    )
  }

}

class MultiButton(children: Seq[Component], inverted: Boolean = false)
    extends ParentNodeComponent(children, "", inverted) {

  override def componentName = "MultiButton"
  override def rawType = Some(
    new MultiButtonType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren: Seq[String] = Seq("Button")

}

object MultiButton {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component]
  ): MultiButton = {

    return new MultiButton(children)
  }

}
