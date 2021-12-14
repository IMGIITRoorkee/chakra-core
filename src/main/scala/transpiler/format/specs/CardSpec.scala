package transpiler.format.specs

import scala.xml
import transpiler.format.specs.LeafNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}
import transpiler.format.CustomException

abstract class CardSpec(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false
) extends ParentNodeComponent(children, innerText, inverted) {}

class NumberedCard(
    children: Seq[Component],
    innerText: String,
    inverted: Boolean = false,
    val title: String
) extends CardSpec(children, innerText, inverted) {

    override def componentName = "NumberedCard"

    override def rawType = Some(
    new NumberedCardType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren : Seq[String] = Seq("Description")

}

object NumberedCard {

  def parseNode(
      xmlNode: xml.Node,
      children: Seq[Component],
      innerText: String,
      inverted: Boolean = false,
  ): NumberedCard = {

    var title = xmlNode.attribute("title") match {
      case Some(value) => value.text
      case None => throw CustomException("Missing required argument title in Numbered Card")
    }

    return new NumberedCard(children, innerText, utils.getInverted(xmlNode), title)

  }

}
