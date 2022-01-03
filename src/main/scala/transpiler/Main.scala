package transpiler

import java.io.File
import java.io.PrintWriter

import scopt.OParser
import java.lang.Runtime.Version
import scala.xml._

import format.XMLTree
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.specs.LeafNodeComponent

import transpiler.format.utils.{
  StringLanguageOutputWriter => ioWriter,
  JSONConfig
}
/* This is the main object which is run. We parse command line options to get
the filename to transpile into HTML/CSS here. Magic begins!!
 */
object Main {

  // This is the config class that is parsed from the command line
  // arguments that the transpiler gets. Right now contains just a
  // single filename

  case class ExecConfig(
      xmlFilename: String = "", // XML Filename input
      outFilename: String = "",
      xmlHeaderSpec: String = "",
      xmlFooterSpec: String = "",
      configFile: String = "",
      writeToStdout: Boolean = false,
      readFromStdin: Boolean = false
  )

  val builder = OParser.builder[ExecConfig]

  def parseCommandLine(args: Array[String]): Option[ExecConfig] = {

    val parser = {
      import builder._

      OParser.sequence(
        programName("cms-transpiler"),
        head("CMS Transpiler 0.1.0"),
        opt[String]('i', "input-spec")
          .required()
          .action((x, c) => c.copy(xmlFilename = x))
          .text("provide your xml file"),
        opt[String]('o', "outfile")
          .required()
          .action((x, c) => c.copy(outFilename = x))
          .text("Output HTML File required"),
        opt[String]('h', "header-spec")
          .required()
          .action((x, c) => c.copy(xmlHeaderSpec = x))
          .text("Header Spec for the page required"),
        opt[String]('f', "footer-spec")
          .required()
          .action((x, c) => c.copy(xmlFooterSpec = x))
          .text("Footer Spec for the page required"),
        opt[String]('c', "config-file")
          .required()
          .action((x, c) => c.copy(configFile = x))
          .text("YAML config for the component library required"),
        opt[Unit]("write-stdout")
          .optional()
          .action((_, c) => c.copy(writeToStdout = true))
          .text("Write transpiled HTML to stdout"),
        opt[Unit]("stdin-input")
          .optional()
          .action((_, c) => c.copy(readFromStdin = true))
          .text("Read input String as XML rather than filename")
      )
    }

    OParser.parse(parser, args, ExecConfig())
  }

  def main(args: Array[String]): Unit = {
    var execConfig = parseCommandLine(args) match {
      case Some(config) => {

        var xmlTree: XMLTree = config.readFromStdin match {
          case true  => XMLTree.fromString(config.xmlFilename)
          case false => XMLTree.fromFile(config.xmlFilename)
        }

        JSONConfig.createConfig(config.configFile)

        var componentSpec = xmlTree.generateCompleteSpec()

        componentSpec.rawType match {
          case Some(typObj) => typObj.write(componentSpec)
          case None         =>
        }

        if (config.writeToStdout == true) {
          System.out.println(ioWriter.result)
          System.exit(0)
        }
        val writer = new PrintWriter(new File(config.outFilename))
        writer.write(ioWriter.result)
        writer.close
        println(
          s"Your XML has been transpiled and saved at ${config.outFilename}"
        )
        System.exit(0)

      }
      case None => System.exit(1)

    }
  }

}
