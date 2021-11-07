package example
import scopt.OParser
import java.lang.Runtime.Version
import scala.xml._

import format.XMLTree
import example.format.specs.ParentNodeComponent
import example.format.specs.LeafNodeComponent
/* This is the main object which is run. We parse command line options to get
the filename to transpile into HTML/CSS here. Magic begins!!
 */
object Main {

  // This is the config class that is parsed from the command line
  // arguments that the transpiler gets. Right now contains just a
  // single filename

  case class ExecConfig(
      xmlFilename: String = "", // XML Filename input
      outFilename: String = ""
  )

  val builder = OParser.builder[ExecConfig]

  def parseCommandLine(args: Array[String]): Option[ExecConfig] = {

    val parser = {
      import builder._

      OParser.sequence(
        programName("cms-transpiler"),
        head("HEAD of usage"),
        opt[String]('f', "file")
          .required()
          .action((x, c) => c.copy(xmlFilename = x))
          .text("provide your xml file"),
        opt[String]('o', "outfile")
          .required()
          .action((x, c) => c.copy(outFilename = x))
          .text("Output HTML File required")
      )
    }

    OParser.parse(parser, args, ExecConfig())
  }

  def main(args: Array[String]): Unit = {
    var execConfig = parseCommandLine(args) match {
      case Some(config) => {

        var xmlTree: XMLTree = XMLTree.fromFile(config.xmlFilename)

        var componentSpec = xmlTree.generateCompleteSpec()

        componentSpec.rawType match {
          case Some(value) => value.writeHtml()
          case None        =>
        }

      }
      case None => System.exit(1)

    }
  }

}
