package transpiler.format.types

import transpiler.format.specs.Footer
import transpiler.format.specs.Component

import transpiler.format.utils.{
  JSONConfig,
  StringLanguageOutputWriter => ioWriter
}
import transpiler.format.CustomException

import java.util.Base64
import org.json4s._
import org.json4s.jackson.JsonMethods._

class FooterType(cssClasses: List[String]) extends CachedType(cssClasses) {

  implicit val formats = org.json4s.DefaultFormats

  // Debug logging helper - writes to stderr so it doesn't interfere with HTML output
  private def debugLog(msg: String): Unit = {
    System.err.println(s"[FOOTER DEBUG] $msg")
  }

  // Footers can be customized per department.
  // Footer config is passed as base64 JSON with contact details.
  override def writeHeader(component: Component): Unit = {}
  override def writeFooter(): Unit = {}
  override def writeBody(component: Component): Unit = {

    component match {
      case footerSpec: Footer => {
        // Always fetch the default footer template
        val footerURL = footerSpec.defaultFooterURL
        debugLog(s"Footer URL: $footerURL")
        debugLog(s"Footer config received: '${footerSpec.footerConfig}'")
        debugLog(s"Footer config length: ${footerSpec.footerConfig.length}")
        debugLog(s"Footer config isEmpty: ${footerSpec.footerConfig.isEmpty}")
        debugLog(s"Footer config nonEmpty: ${footerSpec.footerConfig.nonEmpty}")
        
        var footerHtml: String = cacheResult("footer_template", footerURL)
        debugLog(s"Cached footer HTML length: ${footerHtml.length}")
        debugLog(s"Cached footer HTML preview (first 200 chars): ${footerHtml.take(200)}")
        
        // Parse footer config and replace placeholders
        if (footerSpec.footerConfig.nonEmpty) {
          debugLog("Entering footerConfig.nonEmpty branch - will parse config")
          try {
            val decodedConfig = new String(Base64.getDecoder.decode(footerSpec.footerConfig))
            debugLog(s"Decoded config: $decodedConfig")
            val config = parse(decodedConfig).extract[Map[String, Any]]
            debugLog(s"Parsed config map: $config")
            
            val contactPhone = config.getOrElse("contact_phone", "").toString
            val contactEmail = config.getOrElse("contact_email", "").toString
            val contactName = config.getOrElse("contact_name", "").toString
            debugLog(s"Extracted - Phone: '$contactPhone', Email: '$contactEmail', Name: '$contactName'")
            
            // Replace placeholders in format {{PLACEHOLDER|default}}
            footerHtml = replacePlaceholder(footerHtml, "CONTACT_PHONE", contactPhone)
            footerHtml = replacePlaceholder(footerHtml, "CONTACT_PHONE_DISPLAY", contactPhone)
            footerHtml = replacePlaceholder(footerHtml, "CONTACT_EMAIL", contactEmail)
            footerHtml = replacePlaceholder(footerHtml, "CONTACT_EMAIL_DISPLAY", contactEmail)
            if (contactName.nonEmpty) {
              footerHtml = replacePlaceholder(footerHtml, "CONTACT_NAME", contactName)
            }
            debugLog("Successfully replaced placeholders with config values")
          } catch {
            case e: Exception => 
              debugLog(s"ERROR parsing footer config: ${e.getClass.getName}: ${e.getMessage}")
              e.printStackTrace(System.err)
              // If parsing fails, just use the template with default values
              footerHtml = replaceWithDefaults(footerHtml)
              debugLog("Fell back to default values due to parsing error")
          }
        } else {
          // No config provided, replace with defaults
          debugLog("Footer config is EMPTY - using defaults")
          footerHtml = replaceWithDefaults(footerHtml)
        }
        
        debugLog(s"Final footer HTML length: ${footerHtml.length}")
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
