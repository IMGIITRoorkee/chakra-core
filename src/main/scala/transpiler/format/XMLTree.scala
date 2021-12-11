package transpiler.format

import transpiler.format.specs._

final case class CustomException(
    private val message: String = "",
    private val cause: Throwable = None.orNull
) extends Exception(message, cause)

case class XMLTree(rootDocumentNode: xml.Node, numComponents: Int) {

  /*
  This method takes a node of the tree and performs Bottom-up parsing on it to
  generate the XML Tree.
   */
  def generateComponentSpec(xmlNode: xml.Node): Component = {

    var children: Seq[Component] = Seq()
    var innerHtml: String = ""
    xmlNode.child.foreach { child =>
      {
        if (child.label == "#PCDATA"){
          innerHtml = child.toString()
        }else {
          children = children :+ generateComponentSpec(child)
        }

      }
    }

    // Big Switch Coming up!!
    xmlNode.label match {
      case "FullWidthContainer" => FullWidthContainer.parseNode(xmlNode, children, innerHtml)
      case "HalfWidthContainer" => HalfWidthContainer.parseNode(xmlNode, children, innerHtml)
      case "SixtyFortyContainer" => SixtyFortyContainer.parseNode(xmlNode, children, innerHtml)
      case "FortySixtyContainer" => FortySixtyContainer.parseNode(xmlNode, children, innerHtml)
      case _ =>
        throw CustomException("Component Not implemented in the transpiler!")
    }

  }

  def generateCompleteSpec(): ParentNodeComponent = {

    generateComponentSpec(rootDocumentNode) match {

      case rootComponent: ParentNodeComponent => rootComponent

      case _ =>
        throw CustomException("XML base didnt have a proper parent component")

    }

  }

}

object XMLTree {

  def fromFile(xmlFilename: String): XMLTree = {

    var xmlFile = xml.XML.loadFile(xmlFilename)
    // Scala XML treats every newline as a Text Node So we trim it
    var xmlNode = xml.Utility.trim(xmlFile)
    return new XMLTree(xmlNode, xmlNode.child.length)
  }
}
