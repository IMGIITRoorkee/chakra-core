package transpiler.format.utils

object SpecUtils {

  def getInverted(
      xmlNode: xml.Node
  ): Boolean = {
    xmlNode.attribute("inverted") match {
      case Some(value) =>
        return {
          value.text match {
            case "true" => true
            case _      => false
          }
        }
      case None => return false
    }
  }
}
