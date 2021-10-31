package example.format

class XMLTree(rootDocumentNode: xml.Node, numComponents: Int) {

  // We'll implement methods for the initial XML tree here.

}

object XMLTree {

  def fromFile(xmlFilename: String): XMLTree = {

    var xmlFile = xml.XML.loadFile(xmlFilename)
    // Scala XML treats every newline as a Text Node So we trim it
    var xmlNode = xml.Utility.trim(xmlFile)
    return new XMLTree(xmlNode, xmlNode.child.length)
  }
}
