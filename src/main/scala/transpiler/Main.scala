package transpiler

import java.io.PrintStream
import java.io.PrintWriter

import scopt.OParser
import java.lang.Runtime.Version
import scala.xml._

import format.XMLTree
import transpiler.format.CustomException
import transpiler.format.specs.Component
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.specs.LeafNodeComponent

import transpiler.format.utils.{
  StringLanguageOutputWriter => ioWriter,
  JSONConfig,
  SpecUtils => utils
}
/* This is the main object which is run. We parse command line options to get
the filename to transpile into HTML/CSS here. Magic begins!!
 */
object Main {

  // Config parsed from the transpiler's command line arguments.

  case class ExecConfig(
      xmlFilename: String = "", // XML Filename input
      outFilename: String = "",
      configFile: String = "",
      writeToStdout: Boolean = false,
      readFromStdin: Boolean = false,
      menu: String = "",
      header: String = "",
      footer: String = ""
  )

  val builder = OParser.builder[ExecConfig]

  def parseCommandLine(args: Array[String]): Option[ExecConfig] = {

    val parser = {
      import builder._

      OParser.sequence(
        programName("chakra-core"),
        head("Chakra Core 0.2.0"),
        opt[String]('i', "input-spec")
          .required()
          .action((x, c) => c.copy(xmlFilename = x))
          .text("provide your xml file"),
        opt[String]('o', "outfile")
          .optional()
          .action((x, c) => c.copy(outFilename = x))
          .text("Output HTML File required"),
        opt[String]('c', "config-file")
          .required()
          .action((x, c) => c.copy(configFile = x))
          .text("YAML config for the component library required"),
        opt[Unit]("write-stdout")
          .optional()
          .action((_, c) => c.copy(writeToStdout = true))
          .text(
            "Write transpiled HTML to stdout, mutually exclusive with outfile option"
          ),
        opt[Unit]("stdin-input")
          .optional()
          .action((_, c) => c.copy(readFromStdin = true))
          .text("Read input String as XML rather than filename"),
        opt[String]('m', "menu")
          .required()
          .action((x, c) => c.copy(menu = x))
          .text("Base64 json of menu for xml page"),
        opt[String]('h', "header")
          .optional()
          .action((x, c) => c.copy(header = x))
          .text("Link for header-url"),
        opt[String]('f', "footer")
          .optional()
          .action((x, c) => c.copy(footer = x))
          .text("Base64 JSON footer config (optional; default placeholders used if not provided)"),
        checkConfig(c => {
          // We pattern match on outfile to make sure that
          // write-stdout and outfile are mutually exclusive options
          (c.outFilename.matches(".+"), c.writeToStdout) match {
            case (false, false) =>
              failure("one of write-stdout or outfile options required")
            case (true, true) =>
              failure(
                "write-stdout and outfile options are mutually exclusive"
              )
            case (_, _) => success
          }
        })
      )
    }

    OParser.parse(parser, args, ExecConfig())
  }

  // Throws rather than return an empty page, so a publish fails instead of syncing a blank file.
  def render(componentSpec: Component): String = CustomException.locate(componentSpec.location) {
    componentSpec.rawType match {
      case Some(typObj) => typObj.write(componentSpec)
      case None =>
        throw CustomException(
          s"No renderer for the root <${componentSpec.componentName}>, nothing to write"
        )
    }
    val html = ioWriter.result
    if (html.trim.isEmpty) {
      throw CustomException(
        s"The root <${componentSpec.componentName}> rendered no HTML"
      )
    }
    html
  }

  def main(args: Array[String]): Unit = System.exit(run(args, System.err))

  /* Returns the exit code. An error in the page is one line, any other error keeps its stack trace. */
  def run(args: Array[String], err: PrintStream): Int =
    try transpile(args)
    catch {
      case error: CustomException =>
        new PrintStream(err, true, "UTF-8").println(error.oneLine)
        1
    }

  private def transpile(args: Array[String]): Int = {
    parseCommandLine(args) match {
      case Some(config) => {

        var xmlTree: XMLTree = config.readFromStdin match {
          case true  => XMLTree.fromString(config.xmlFilename)
          case false => XMLTree.fromFile(config.xmlFilename)
        }
        JSONConfig.createConfig(config.configFile)

        if (config.writeToStdout == true) {
          utils.replaceAssets = true
        }

        var componentSpec =
          xmlTree.generateCompleteSpec(config.menu, config.header, config.footer)
        val html = render(componentSpec)

        if (config.writeToStdout == true) {
          // Both output paths pin UTF-8; the JVM default follows the locale.
          new PrintStream(System.out, true, "UTF-8").println(html)
          return 0
        }
        val writer = new PrintWriter(config.outFilename, "UTF-8")
        writer.write(html)
        writer.close
        println(
          s"Your XML has been transpiled and saved at ${config.outFilename}"
        )
        0

      }
      case None => 1

    }
  }
}
