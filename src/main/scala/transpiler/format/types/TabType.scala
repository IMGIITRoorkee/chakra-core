package transpiler.format.types

import transpiler.format.specs.Component
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.Content
import java.nio.charset.StandardCharsets.UTF_8
import java.util.Base64
import transpiler.format.CustomException

class TabType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def write(component: Component): Unit = {
    writeHeader(component)

    ioWriter.inc
    writeText(component.getInnerText)
    ioWriter.dec

    writeFooter()

  }

}
class ContentType(cssClasses: List[String]) extends RawType(cssClasses) {
  val replaceMap: Map[String, String] =
    Map("&lt;" -> "<", "&gt;" -> ">", "&quot;" -> "\"", "&apos;" -> "'");
  override def write(
      component: Component
  ): Unit = {

    writeHeader(component)

    ioWriter.inc
    writeBody(component)
    val modifiedText = component match {
      case content: Content => {
        content.isBase64 match {
          case true => {
            var contentString: String = new String(
              Base64.getDecoder().decode(content.getInnerText),
              UTF_8
            )
            replaceMap.foreach {
              case (key, value) => {
                contentString = contentString.replaceAll(key, value)
              }
            }
            contentString
          }
          case false =>
            content.getInnerText
        }
      }
      case _ => throw new CustomException("Invalid component for ContentType")
    }
    writeText(modifiedText)
    ioWriter.dec

    writeFooter()

  }
}
