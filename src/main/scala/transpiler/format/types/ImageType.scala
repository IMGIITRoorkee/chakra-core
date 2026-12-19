package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.utils.HtmlSafe
import transpiler.format.specs.{Component, ImageSpec, FluidImageSpec, Icon}
import transpiler.format.CustomException
import transpiler.format.specs.SocialIcon

abstract class AbstractImageType(cssClasses: List[String])
    extends RawType(cssClasses)

class ImageType(cssClasses: List[String])
    extends AbstractImageType(cssClasses) {
  override def writeHeader(component: Component): Unit = {

    super.writeHeader(component)
    ioWriter.inc
    component match {
      case fluidSpec: FluidImageSpec =>
        writeImg(fluidSpec.src, fluidSpec.alt, fluidSpec.contentLink, fluidSpec.lazyLoad)
      case imageSpec: ImageSpec =>
        writeImg(imageSpec.src, imageSpec.alt, imageSpec.contentLink, lazyLoad = true)
      case other => unexpected(other)
    }
    ioWriter.dec
  }

  private def writeImg(src: String, alt: String, contentLink: String, lazyLoad: Boolean): Unit = {
    val loading = if (lazyLoad) " loading=\"lazy\"" else ""
    ioWriter.puts(
      s"<img src=\"${HtmlSafe.attr(src)}\" alt=\"${HtmlSafe.attr(alt)}\" contentLink=\"${HtmlSafe.urlAttr(contentLink)}\"$loading decoding=\"async\" />"
    )
  }
}

class IconType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def htmlTag: String = "img"

  override def writeHeader(component: Component) = {
    component match {
      case iconSpec: Icon =>
        ioWriter.puts(
          s"<$htmlTag data-icon=\"${HtmlSafe.attr(iconSpec.dataIcon)}\" height=\"${HtmlSafe.attr(iconSpec.dataIconSize)}\" width=\"${HtmlSafe.attr(iconSpec.dataIconSize)}\" alt=\"${HtmlSafe.attr(iconSpec.alt)}\" class=\"${HtmlSafe.classAttr(cssClasses)}\" >"
        )
      case other => unexpected(other)
    }
  }

  // img is a void element, so it takes no end tag.
  override def writeFooter(): Unit = {}
}

class SocialIconType(cssClasses: List[String]) extends RawType(cssClasses) {
  override def htmlTag: String = "a"
  override def writeHeader(component: Component) = {
    component match {
      case iconSpec: SocialIcon =>
        ioWriter.puts(
          s"<$htmlTag href=\"${HtmlSafe.urlAttr(iconSpec.link)}\" class=\"${HtmlSafe.classAttr(cssClasses)}\" >"
        )
      case other => unexpected(other)
    }
  }
}
