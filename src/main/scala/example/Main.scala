package example
import scopt.OParser
import java.lang.Runtime.Version

/* This is the main object which is run. We parse command line options to get
the filename to transpile into HTML/CSS here. Magic begins!!
*/
object Main{

    // This is the config class that is parsed from the command line
    // arguments that the transpiler gets. Right now contains just a
    // single filename

    case class ExecConfig(
        xmlFilename: String = ""// XML Filename input
    )

    val builder = OParser.builder[ExecConfig]

    def parseCommandLine(args: Array[String]): ExecConfig = {

        val parser = {
            import builder._

            OParser.sequence(
            programName("cms-transpiler"),
            
            opt[String]('f', "file").required()
            .action((x, c) => c.copy(xmlFilename = x))
            .text("provide your xml file")
            )
        }

        OParser.parse(parser, args, ExecConfig()) match {
            case Some(execConfig) => 
                return execConfig
            case _ => 
                throw new Exception("Error parsing command line")
        }
        
    }

    def main(args: Array[String]): Unit = {
        parseCommandLine(args)
    }

}

