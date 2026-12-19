package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.utils.HtmlSafe
import transpiler.format.specs.{
  ParentNodeComponent,
  Component,
  NumberedCard,
  LeafNodeComponent,
  SpotlightCard
}
import transpiler.format.CustomException
import transpiler.format.specs.CompleteInfoCard
import transpiler.format.specs.Info
import transpiler.format.specs.{FacultyCard, FacultyProfCard}
import transpiler.format.specs.QuoteCard
import transpiler.format.specs.ContactCard

abstract class CardType(cssClasses: List[String]) extends RawType(cssClasses) {}

class NumberedCardType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def write(
      component: Component
  ): Unit = {

    writeHeader(component)

    ioWriter.inc
    ioWriter.puts(s"<div class=\"heading\">")
    ioWriter.inc
    ioWriter.puts(s"<div class=\"number\">")
    ioWriter.puts("</div>")
    ioWriter.puts(s"<div class=\"ui title\">")

    component match {
      case numberCardSpec: NumberedCard => {
        ioWriter.puts(HtmlSafe.text(numberCardSpec.title))
        ioWriter.puts("</div>")
        ioWriter.dec
        ioWriter.puts("</div>")

        // Description
        requireChildren(numberCardSpec, 1)
        var child = numberCardSpec.getChildren(0)
        child.rawType match {
          case Some(typObj) => typObj.write(child)
          case None         => throw CustomException("Type Object Not found")
        }
      }
      case other => unexpected(other)
    }

    ioWriter.dec

    writeFooter()
  }

}

class IconCardType(cssClasses: List[String]) extends CardType(cssClasses) {}

// This is the Type for InfoSpec, an intermediate Spec made for diferent cards such as Stats, Complete-info etc

class InfoType(cssClasses: List[String]) extends RawType(cssClasses) {}

// TEXT CARD TYPE
class TextCardType(cssClasses: List[String]) extends CardType(cssClasses) {}

// IMAGE DESCRIPTION CARD TYPE
class ImageDescCardType(cssClasses: List[String])
    extends CardType(cssClasses) {}

// STATS CARD TYPE
class StatsCardType(cssClasses: List[String]) extends CardType(cssClasses) {}

// IMAGE CARD TYPE
class ImageCardType(cssClasses: List[String]) extends CardType(cssClasses) {}

// DEDSCRIPTION CARD TYPE
class DescriptionCardType(cssClasses: List[String])
    extends CardType(cssClasses) {}

// MINI IMAGE CARD TYPE (SPOTLIGHT)
class SpotlightCardType(cssClasses: List[String]) extends CardType(cssClasses) {

  override def writeHeader(component: Component): Unit = {

    component match {
      case spotlightSpec: SpotlightCard =>
        ioWriter.puts(
          s"<$htmlTag class=\"${HtmlSafe.classAttr(cssClasses)}\" onclick=\"{window.location = '${HtmlSafe.scriptUrlAttr(spotlightSpec.link)}'}\" >"
        )
      case other => unexpected(other)
    }

  }
  override def writeBody(component: Component): Unit = {

    component match {
      case miniImageCardComponent: SpotlightCard => {
        requireChildren(miniImageCardComponent, 1)
        var child = miniImageCardComponent.getChildren(0)
        child.rawType match {
          case Some(typObj) => typObj.write(child)
          case None =>
            throw CustomException(
              s"Type Object Not found for ${child.componentName}"
            )
        }

        ioWriter.puts(
          s"<div class=\"caption\">${HtmlSafe.text(miniImageCardComponent.caption)}</div>"
        )
      }
      case _ =>
    }
  }
}

// COMPLETEINFO CARD TYPE
class CompleteInfoCardType(cssClasses: List[String])
    extends CardType(cssClasses) {
  override def writeBody(component: Component): Unit = {
    ioWriter.inc
    component match {
      case completeInfoCard: CompleteInfoCard => {
        requireChildren(completeInfoCard, 3)

        ioWriter.puts("<div class=\"flex\">")
        ioWriter.inc
        var child = completeInfoCard.getChildren(0)
        child.rawType match {
          case Some(typObj) => typObj.write(child)
          case None =>
            throw CustomException(
              s"Type Object Not found for ${child.componentName}"
            )
        }
        child = completeInfoCard.getChildren(1)
        child.rawType match {
          case Some(typObj) => typObj.write(child)
          case None =>
            throw CustomException(
              s"Type Object Not found for ${child.componentName}"
            )
        }
        ioWriter.dec
        ioWriter.puts("</div>")
        child = completeInfoCard.getChildren(2)
        child.rawType match {
          case Some(typObj) => typObj.write(child)
          case None =>
            throw CustomException(
              s"Type Object Not found for ${child.componentName}"
            )
        }
      }
      case _ =>
    }
  }
}

// FACULTY CARD TYPE
class FacultyCardType(cssClasses: List[String]) extends CardType(cssClasses) {
  override def writeBody(component: Component): Unit = {
    ioWriter.inc
    ioWriter.puts("<div class=\"flex\">")

    component match {
      case facultyCardComponent: FacultyCard => {
        requireChildren(facultyCardComponent, 2)
        var child = facultyCardComponent.getChildren(0)
        child.rawType match {
          case Some(typObj) => typObj.write(child)
          case None =>
            throw CustomException(
              s"Type Object Not found for ${child.componentName}"
            )
        }
        child = facultyCardComponent.getChildren(1)
        child match {
          case infoSpec: Info => {
            infoSpec.rawType match {
              case Some(typObj) => {
                typObj.writeHeader(infoSpec)

                ioWriter.inc

                var a = 0;
                for (a <- 0 until 8) {
                  var className = ""
                  if (a == 0) {
                    className = "name"
                  } else if (a == 1) {
                    className = "designation"
                  } else {
                    className = "info-content"
                  }
                  if (Seq(0, 1, 2, 4, 6).contains(a)) {
                    ioWriter.puts(s"<div class=\"${className}\">")
                    ioWriter.inc
                  }

                  val children = infoSpec.getChildren
                  if (a < children.length) {
                    children(a).rawType match {
                      case Some(childTypeObj) =>
                        childTypeObj.write(children(a))
                      case _ =>
                    }
                  }

                  if (Seq(0, 1, 3, 5, 7).contains(a)) {
                    ioWriter.dec
                    ioWriter.puts("</div>")
                  }
                }

                ioWriter.dec
                typObj.writeFooter()
              }
              case None => throw CustomException("Type Matching returned None")
            }
          }
          case _ =>
        }
        ioWriter.dec
        ioWriter.puts("</div>")
        // The body holds the optional Description and the READ MORE link.
        val bodyChildren = facultyCardComponent.getChildren.drop(2)
        if (bodyChildren.nonEmpty) {
          ioWriter.puts("<div class=\"body\">")
          ioWriter.inc
          bodyChildren.foreach { bodyChild =>
            bodyChild.rawType match {
              case Some(typObj) => typObj.write(bodyChild)
              case None =>
                throw CustomException(
                  s"Type Object Not found for ${bodyChild.componentName}"
                )
            }
          }
          ioWriter.dec
          ioWriter.puts("</div>")
        }
      }
      case _ =>
    }

  }
}

class FacultyProfCardType(cssClasses: List[String])
    extends CardType(cssClasses) {}

// Quote CARD TYPE
class QuoteCardType(cssClasses: List[String]) extends CardType(cssClasses) {

  override def writeBody(component: Component): Unit = {
    ioWriter.inc
    component match {
      case quoteCard: QuoteCard => {
        requireChildren(quoteCard, 5)
        var i = 0
        for (i <- 0 until 5) {
          if (i == 0) {
            ioWriter.puts("<div class=\"quote\">")
            ioWriter.inc
          } else if (i == 1) { ioWriter.puts("<br/>") }
          else if (i == 2) {
            ioWriter.dec
            ioWriter.puts("</div>")
          } else if (i == 3) {
            ioWriter.puts("<div class=\"profile\">")
            ioWriter.inc
          }
          var child = quoteCard.getChildren(i)
          child.rawType match {
            case Some(typObj) => typObj.write(child)
            case None =>
              throw CustomException(
                s"Type Object Not found for ${child.componentName}"
              )
          }
          if (i == 4) {
            ioWriter.dec
            ioWriter.puts("</div>")
          }
        }
      }
      case _ =>
    }
    ioWriter.dec
  }
}

// Contact CARD TYPE
class ContactCardType(cssClasses: List[String]) extends CardType(cssClasses) {
  override def writeBody(component: Component): Unit = {
    ioWriter.inc
    ioWriter.inc
    component match {
      case contactCard: ContactCard => {
        requireChildren(contactCard, 8)
        var i = 0
        for (i <- 0 until 8) {
          if (i == 3) {
            ioWriter.puts("<br/>")
            ioWriter.puts("<div class=\"contact-info\">")
            ioWriter.inc
          } else if (i == 5) {
            ioWriter.dec
            ioWriter.puts("</div>")
            ioWriter.puts("<br/>")
            ioWriter.puts("<div class=\"contact-info\">")
            ioWriter.inc
          } else if (i == 7) {
            ioWriter.dec
            ioWriter.puts("</div>")
            ioWriter.puts("<br/>")
          }
          var child = contactCard.getChildren(i)
          child.rawType match {
            case Some(typObj) => typObj.write(child)
            case None =>
              throw CustomException(
                s"Type Object Not found for ${child.componentName}"
              )
          }
        }
      }
      case _ =>
    }
    ioWriter.dec
  }
}
