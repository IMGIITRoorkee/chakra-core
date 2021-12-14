package transpiler.format.utils

object SpecUtils {

  def getAttrib(xmlNode: xml.Node, attrib: String): String = {
    xmlNode.attribute(attrib) match {
      case Some(value) => value.text
      case None        => ""
    }

  }

  def getBooleanAttrib(xmlNode: xml.Node, attrib: String): Boolean = {
    getAttrib(xmlNode, attrib) match {
      case "true" => true
      case _      => false
    }
  }

  def getInverted(
      xmlNode: xml.Node
  ): Boolean = {
    getAttrib(xmlNode, "inverted") match {
      case "true" => true
      case ""     => false
    }
  }
}
