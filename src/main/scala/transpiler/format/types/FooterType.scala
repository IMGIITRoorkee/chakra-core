package transpiler.format.types

import transpiler.format.specs.Footer
import transpiler.format.specs.Component

import transpiler.format.utils.{
  JSONConfig,
  StringLanguageOutputWriter => ioWriter
}
import transpiler.format.CustomException

import java.nio.charset.StandardCharsets.UTF_8
import java.util.Base64
import org.json4s._
import org.json4s.jackson.JsonMethods._

class FooterType(cssClasses: List[String]) extends CachedType(cssClasses) {

  implicit val formats = org.json4s.DefaultFormats

  // Footers can be customized per department.
  // Footer config is passed as base64 JSON with contact details.
  override def writeHeader(component: Component): Unit = {}
  override def writeFooter(): Unit = {}
  override def writeBody(component: Component): Unit = {

    component match {
      case footerSpec: Footer => {
        // Always fetch the default footer template
        val footerURL = footerSpec.defaultFooterURL
        var footerHtml: String = cacheResult("footer_template", footerURL)
        
        // Parse footer config and replace placeholders
        if (footerSpec.footerConfig.nonEmpty) {
          try {
            val decodedConfig = new String(Base64.getDecoder.decode(footerSpec.footerConfig), UTF_8)
            val config = parse(decodedConfig).extract[Map[String, Any]]
            
            val contactPhone = config.getOrElse("contact_phone", "").toString
            val contactEmail = config.getOrElse("contact_email", "").toString
            val contactName = config.getOrElse("contact_name", "").toString
            
            // Replace placeholders in format {{PLACEHOLDER|default}}
            footerHtml = replacePlaceholder(footerHtml, "CONTACT_PHONE", contactPhone)
            footerHtml = replacePlaceholder(footerHtml, "CONTACT_PHONE_DISPLAY", contactPhone)
            footerHtml = replacePlaceholder(footerHtml, "CONTACT_EMAIL", contactEmail)
            footerHtml = replacePlaceholder(footerHtml, "CONTACT_EMAIL_DISPLAY", contactEmail)
            if (contactName.nonEmpty) {
              footerHtml = replacePlaceholder(footerHtml, "CONTACT_NAME", contactName)
            }
          } catch {
            case e: Exception =>
              // If parsing fails, just use the template with default values
              footerHtml = replaceWithDefaults(footerHtml)
          }
        } else {
          // No config provided, replace with defaults
          footerHtml = replaceWithDefaults(footerHtml)
        }
        
        ioWriter.puts(footerHtml)
      }
      case _: Component => throw CustomException("Wrong component type for Footer")
    }
  }
  
  // Replace placeholder with value, or use default if value is empty
  private def replacePlaceholder(html: String, placeholder: String, value: String): String = {
    val pattern = s"\\{\\{${placeholder}\\|([^}]*)\\}\\}".r
    pattern.replaceAllIn(html, m => {
      if (value.nonEmpty && value != "null") value else m.group(1)
    })
  }
  
  // Replace all placeholders with their default values
  private def replaceWithDefaults(html: String): String = {
    val pattern = "\\{\\{([A-Z_]+)\\|([^}]*)\\}\\}".r
    pattern.replaceAllIn(html, m => m.group(2))
  }
}
