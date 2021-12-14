package transpiler.format.specs

import transpiler.format.specs.LeafNodeComponent
import transpiler.format.types._
import transpiler.format.CustomException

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

abstract class ButtonSpec(innerText: String, link: String)
    extends LeafNodeComponent(innerText) {
  def getLink: String = link
}

class Button(innerText: String, val link: String)
    extends ButtonSpec(innerText, link) {
  override def componentName = "Button"
  override def rawType: Option[RawType] = Some(
    new BasicButtonType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object Button {

  def parseNode(
      xmlNode: xml.Node,
      innerText: String
  ): Button = {
    var link = xmlNode.attribute("link") match {
      case Some(value) => value.text
      case None        => ""
    }
    return new Button(innerText, link)
  }

}

class TextLink(innerText: String, val link: String)
    extends ButtonSpec(innerText, link) {
  override def componentName = "TextLink"
  override def rawType: Option[RawType] = Some(
    new TextLinkType(getCSSClasses(config.getCSSClasses(componentName)))
  )
}

object TextLink {

  def parseNode(
      xmlNode: xml.Node,
      innerText: String
  ): TextLink = {
    var link = xmlNode.attribute("link") match {
      case Some(value) => value.text
      case None        => ""
    }
    return new TextLink(innerText, link)
  }

}

class ArrowLink(innerText: String, val link: String)
    extends ButtonSpec(innerText, link) {
  override def componentName = "ArrowLink"
  override def rawType: Option[RawType] = Some(
    new ArrowLinkType(getCSSClasses(config.getCSSClasses(componentName)))
  )
}

object ArrowLink {

  def parseNode(
      xmlNode: xml.Node,
      innerText: String
  ): ArrowLink = {
    var link = xmlNode.attribute("link") match {
      case Some(value) => value.text
      case None        => ""
    }
    return new ArrowLink(innerText, link)
  }

}

class InvertedButton(innerText: String, val link: String)
    extends ButtonSpec(innerText, link) {
  override def componentName = "InvertedButton"
  override def rawType: Option[RawType] = Some(
    new InvertedButtonType(getCSSClasses(config.getCSSClasses(componentName)))
  )
}

object InvertedButton {

  def parseNode(
      xmlNode: xml.Node,
      innerText: String
  ): InvertedButton = {
    var link = xmlNode.attribute("link") match {
      case Some(value) => value.text
      case None        => ""
    }
    return new InvertedButton(innerText, link)
  }

}

class MultiButton(children: Seq[Component])
    extends ParentNodeComponent(children) {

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
