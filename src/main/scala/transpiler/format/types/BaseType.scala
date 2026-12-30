package transpiler.format.types

import transpiler.format.specs.Component

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.utils.HtmlSafe
import transpiler.format.specs.{
  Component,
  ParentNodeComponent,
  LeafNodeComponent,
  TextPart,
  ComponentPart
}
import transpiler.format.CustomException

import scala.io.Source

import scalacache._
import scalacache.modes.try_._
import scalacache.memcached._
import scalacache.serialization.binary._

import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.duration.Duration
import java.util.concurrent.TimeUnit

import scala.util.Failure
import scala.util.Success
import scala.util.Try

/*
RawType is an abstract class every rawType for a component inherits from.
It has a styleClass list for the css classes that it uses
 */
abstract class RawType(cssClasses: List[String], id: String = "") {

  def htmlTag = "div"

  // Empty and null CSS classes are dropped so the class attribute has no blank gaps.
  // A component of the wrong kind fails with both names instead of a bare MatchError.
  protected def unexpected(component: Component): Nothing =
    throw CustomException(
      s"${getClass.getSimpleName} cannot render <${component.componentName}>"
    )

  // Renderers that read children by position check the count first.
  protected def requireChildren(component: ParentNodeComponent, count: Int): Unit =
    if (component.getChildren.length < count)
      throw CustomException(
        s"<${component.componentName}> needs at least $count ${if (count == 1) "child" else "children"}, found ${component.getChildren.length}"
      )

  // Every child is written through here, so an error always says which one it came from.
  protected def writeChild(child: Component): Unit = RawType.write(child)

  def writeHeader(component: Component): Unit = {
    val header: StringBuilder = new StringBuilder
    header.append(
      s"<$htmlTag class=\"${HtmlSafe.classAttr(cssClasses)}\""
    )
    id match {
      case "" =>
      case _  => header.append(s" id=\"${HtmlSafe.attr(id)}\"")
    }
    header.append(s">")
    ioWriter.puts(header.result)
  }

  def writeFooter(): Unit = {
    ioWriter.puts(s"</$htmlTag>")
  }

  def writeText(
      innerText: String
  ): Unit = {
    ioWriter.puts(innerText)
  }

  def writeBody(component: Component): Unit = {

    component match {
      case parentNode: ParentNodeComponent => {
        parentNode.getChildren.foreach(writeChild)
      }

      case leafNode: LeafNodeComponent =>

    }

  }

  private val inlineLeadingPunctuation: Set[Char] =
    Set('.', ',', ';', ':', '!', '?', ')', ']', '\u0964')

  private lazy val usesDefaultWriteBody: Boolean =
    getClass
      .getMethod("writeBody", classOf[Component])
      .getDeclaringClass == classOf[RawType]

  protected def writeParts(component: Component): Unit = {
    component match {
      case parentNode: ParentNodeComponent if usesDefaultWriteBody =>
        parentNode.getParts match {
          case Some(parts)
              if parts.exists(_.isInstanceOf[TextPart]) &&
                parts.exists(_.isInstanceOf[ComponentPart]) =>
            var afterComponent = false
            parts.foreach {
              case TextPart(text) =>
                if (
                  afterComponent &&
                  text.nonEmpty &&
                  inlineLeadingPunctuation.contains(text.head) &&
                  text
                    .dropWhile(inlineLeadingPunctuation.contains)
                    .headOption
                    .forall(_.isWhitespace)
                ) {
                  ioWriter.appendInline(text)
                } else {
                  writeText(text)
                }
                afterComponent = false
              case ComponentPart(child) =>
                writeChild(child)
                afterComponent = true
            }
          case _ =>
            writeBody(component)
            writeText(component.getInnerText)
        }
      case _ =>
        writeBody(component)
        writeText(component.getInnerText)
    }
  }

  def write(
      component: Component
  ): Unit = {

    writeHeader(component)

    ioWriter.inc
    writeParts(component)
    ioWriter.dec

    writeFooter()

  }

}

object RawType {

  def write(component: Component): Unit = writeWith(component)(_.write(component))

  /* For a parent that does more than write the whole child. */
  def writeWith(component: Component)(write: RawType => Unit): Unit =
    CustomException.locate(component.location) {
      component.rawType match {
        case Some(rawType) => write(rawType)
        case None =>
          throw CustomException(
            s"Type Object Not found for ${component.componentName}"
          )
      }
    }
}

abstract class CachedType(cssClasses: List[String], id: String = "")
    extends RawType(cssClasses, id) {

  // Connect To Memcache server

  //TODO: Generalize this cache to any custom type
  implicit val memcachedCache: Cache[String] = MemcachedCache("localhost:11211")

  def fetchFromAPI(
      url: String
  ): String = {
    val source = Source.fromURL(url, "UTF-8")
    val strResponse: String =
      try source.mkString
      finally source.close()
    strResponse
  }
  def cacheResult(
      key: String,
      apiUrl: String,
      ttl: Int = 100
  ): String = {
    try {
      val result =
        memcachedCache.caching(key)(ttl =
          Some(Duration(ttl, TimeUnit.MINUTES))
        )(
          fetchFromAPI(apiUrl)
        )
      val output: String = result match {
        case Failure(exception) => {
          println(s"Error Caching Content: ${exception.getMessage()}")
          fetchFromAPI(apiUrl)
        }
        case Success(value) => {
          value match {
            case output: String => output
            case _ =>
              throw new CustomException(
                s"Some Unexpected Error Occured during caching $key"
              )
          }
        }
      }
      output
    } finally memcachedCache.close()
  }
}
