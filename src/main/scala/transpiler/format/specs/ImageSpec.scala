package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}
import transpiler.format.CustomException

abstract class ImageSpec(innerText: String, val src: String, val alt: String)
    extends LeafNodeComponent(innerText) {}

class Image(innerText: String, src: String, alt: String)
    extends ImageSpec(innerText, src, alt) {

  override def componentName: String = "Image"

  override def rawType: Option[RawType] = Some(
    new ImageType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object Image {

  def parseNode(xmlNode: xml.Node): Image = {

    var src = utils.getAttrib(xmlNode, "src")
    src = src.replace(
      config.getLibraryConfig("dummy_assets_host"),
      config.getLibraryConfig("assets_host")
    )

    return new Image(
      "",
      src,
      utils.getAttrib(xmlNode, "alt", "There is an image here")
    )

  }
}

class FluidImage(innerText: String, src: String, alt: String)
    extends ImageSpec(innerText, src, alt) {

  override def componentName: String = "FluidImage"

  override def rawType: Option[RawType] = Some(
    new ImageType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object FluidImage {

  def parseNode(xmlNode: xml.Node): FluidImage = {

    var src = utils.getAttrib(xmlNode, "src")
    src = src.replace("./assets", config.getLibraryConfig("assets_host"))
    return new FluidImage(
      "",
      src,
      utils.getAttrib(xmlNode, "alt", "There is an image here")
    )

  }

}

class Icon(val dataIcon: String) extends LeafNodeComponent {

  override def componentName: String = "Icon"

  override def rawType: Option[RawType] = Some(
    new IconType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  def validIcons: Seq[String] = Seq(
    "search",
    "dropdown",
    "carouselright",
    "carouselleft",
    "arrow",
    "hospital",
    "heart",
    "phone",
    "email",
    "contact",
    "compass",
    "download",
    "microphone",
    "sort",
    "wellness",
    "share",
    "homepage_hygiene",
    "arrow_dark",
    "bullet_point_dark",
    "departments_dark",
    "stats_students_dark",
    "stats_faculty_dark",
    "centres_dark",
    "contact_dark",
    "filter_list_dark",
    "schools_dark",
    "stats_staff_dark",
    "stats_patents_dark",
    "for_students",
    "for_students_hover",
    "for_faculty",
    "for_faculty_hover",
    "for_visitors",
    "for_visitors_hover",
    "floating_button",
    "floating_button_hover",
    "committee",
    "google_icon_1",
    "location",
    "facebook_logo",
    "twitter_logo",
    "linkedin_logo",
    "youtube_logo",
    "instagram_logo",
    "web_logo",
    "mail_contact",
    "phone_contact",
    "research",
    "right_arrow",
    "right_arrow_inverted",
    "right_arrow_breadcrumb"
  )

}

object Icon {

  def parseNode(xmlNode: xml.Node): Icon = {

    return new Icon(utils.getAttrib(xmlNode, "data-icon"))

  }

}

class SocialIcon(val link: String, val socialIconType: String)
    extends LeafNodeComponent {

  override def componentName: String = "SocialIcon"

  override def getCSSClasses(confCSSClasses: List[String]): List[String] = {
    if (validSocialIcons.contains(socialIconType)) {
      return super.getCSSClasses(confCSSClasses) ++ Seq(socialIconType)
    } else {
      throw CustomException(
        s"Invalid typography type found - ${socialIconType}"
      )
    }
  }

  override def rawType: Option[RawType] = Some(
    new SocialIconType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  def validSocialIcons: Seq[String] = Seq(
    "facebook_icon",
    "youtube_icon",
    "instagram_icon",
    "twitter_icon",
    "linkedin_icon",
    "web_icon"
  )
}

object SocialIcon {

  def parseNode(xmlNode: xml.Node): SocialIcon = {
    var link = utils.getAttrib(xmlNode, "link")
    var iconType = utils.getAttrib(xmlNode, "type")
    return new SocialIcon(link, iconType)

  }

}
