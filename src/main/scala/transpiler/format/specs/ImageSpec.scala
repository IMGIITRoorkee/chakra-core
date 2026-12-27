package transpiler.format.specs

import scala.xml
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.types._
import transpiler.format.utils.{JSONConfig => config, SpecUtils => utils}
import transpiler.format.CustomException

abstract class ImageSpec(innerText: String, val src: String, val alt: String, val contentLink: String = "")
    extends LeafNodeComponent(innerText) {}

class Image(innerText: String, src: String, alt: String, contentLink:String = "")
    extends ImageSpec(innerText, src, alt, contentLink) {

  override def componentName: String = "Image"

  override def rawType: Option[RawType] = Some(
    new ImageType(getCSSClasses(config.getCSSClasses(componentName)))
  )

}

object Image {

  def parseNode(xmlNode: xml.Node): Image = {

    var src = utils.getAttrib(xmlNode, "src")
    if (utils.replaceAssets == true) {
      src = src.replace(
        config.getLibraryConfig("dummy_assets_host"),
        config.getLibraryConfig("assets_host")
      )
    }

    return new Image(
      "",
      src,
      utils.getAttrib(xmlNode, "alt", "There is an image here"),
      utils.getAttrib(xmlNode, "contentLink"),
    )

  }
}

abstract class FluidImageSpec(
  innerText: String, 
  val src: String, 
  val alt: String,
  children: Seq[Component],
  val contentLink: String = "", 
  val lazyLoad: Boolean = false,
  )
    extends ParentNodeComponent(children) {}
class FluidImage(
  innerText: String, 
  src: String, 
  alt: String, 
  children: Seq[Component], 
  contentLink: String = "",
  lazyLoad: Boolean = false,
  )
    extends FluidImageSpec(innerText, src, alt, children, contentLink, lazyLoad) {

  def withLazyLoad: FluidImage =
    new FluidImage("", src, alt, getChildren, contentLink, lazyLoad = true).locatedAt(location)

  override def componentName: String = "FluidImage"

  override def rawType: Option[RawType] = Some(
    new ImageType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  override def validChildren = Seq("TypographyText")

}

object FluidImage {

  def parseNode(xmlNode: xml.Node, children: Seq[Component]): FluidImage = {

    var src = utils.getAttrib(xmlNode, "src")
    if (utils.replaceAssets == true) {
      src = src.replace(
        config.getLibraryConfig("dummy_assets_host"),
        config.getLibraryConfig("assets_host")
      )
    }

    return new FluidImage(
      "",
      src,
      utils.getAttrib(xmlNode, "alt", "There is an image here"),
      children,
      utils.getAttrib(xmlNode, "contentLink"),
    )

  }

}

// An icon with no alt is decorative, so screen readers skip it.
class Icon(val dataIcon: String, val dataIconSize: String, val alt: String = "")
    extends LeafNodeComponent {

  override def componentName: String = "Icon"

  override def rawType: Option[RawType] = Some(
    new IconType(getCSSClasses(config.getCSSClasses(componentName)))
  )

  def validIcons: Seq[String] = Seq(
    "blue_arrow",
    "bulls_eye",
    "centres",
    "contact",
    "convo_hat",
    "covid",
    "departments",
    "download",
    "downward_polygon",
    "dropdown",
    "email",
    "facebook_logo",
    "filter_list",
    "floating_button",
    "faculty",
    "heart",
    "hygiene",
    "hospital",
    "instagram_logo",
    "linkedin_logo",
    "location",
    "microphone",
    "phone",
    "research",
    "right_arrow",
    "right_arrow_breadcrumb_dark",
    "schools",
    "search",
    "share",
    "students",
    "twitter_logo",
    "up_arrow",
    "visitors",
    "web_logo",
    "wellness",
    "youtube_logo",
    "lecturer",
    "ledger",
    "id_card"
  )

  def validIconsSize: Seq[String] = Seq(
    "1rem",
    "2rem",
    "3rem",
    "4rem"
  )

}

object Icon {

  def parseNode(xmlNode: xml.Node): Icon = {

    return new Icon(
      utils.getAttrib(xmlNode, "data-icon"),
      utils.getAttrib(xmlNode, "data-icon-size"),
      utils.getAttrib(xmlNode, "alt")
    )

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
    "web_icon",
    "telegram_icon"
  )
}

object SocialIcon {

  def parseNode(xmlNode: xml.Node): SocialIcon = {
    var link = utils.getAttrib(xmlNode, "link")
    var iconType = utils.getAttrib(xmlNode, "type")
    return new SocialIcon(link, iconType)

  }

}
