package transpiler.format.types

import transpiler.format.specs.Component

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.{
  Component,
  ParentNodeComponent,
  LeafNodeComponent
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

  // Filtering out the listif it contains "" or null beacuse of a
  // option atribute not present in the XML Component to avoid blank
  // spaces in class name and then converting List to String
  def writeHeader(component: Component): Unit = {
    val header: StringBuilder = new StringBuilder
    header.append(
      s"<$htmlTag class=\"${cssClasses.filter(p => p != null && !p.equals("")).mkString(" ")}\""
    )
    id match {
      case "" =>
      case _  => header.append(s"id=\"$id\"")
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
        parentNode.getChildren.foreach { child =>
          {
            child.rawType match {
              case Some(typObj) => typObj.write(child)
              case None =>
                throw CustomException(
                  s"Type Object Not found for ${child.componentName}"
                )
            }
          }

        }
      }

      case leafNode: LeafNodeComponent =>

    }

  }

  def write(
      component: Component
  ): Unit = {

    writeHeader(component)

    ioWriter.inc
    writeBody(component)
    writeText(component.getInnerText)
    ioWriter.dec

    writeFooter()

  }

}

abstract class CachedType(cssClasses: List[String], id: String = "")
    extends RawType(cssClasses, id) {

  // Connect To Memcache server

  //TODO: Generalize this cache to any custom type
  implicit val memcachedCache: Cache[String] = MemcachedCache("localhost:11211")

  // Debug logging helper
  private def cacheDebugLog(msg: String): Unit = {
    System.err.println(s"[CACHE DEBUG] $msg")
  }

  def fetchFromAPI(
      url: String
  ): String = {
    cacheDebugLog(s"Fetching from API URL: $url")
    val source = Source.fromURL(url)
    val strResponse: String =
      try source.mkString
      finally source.close()
    cacheDebugLog(s"Fetched ${strResponse.length} chars from API")
    strResponse
  }
  def cacheResult(
      key: String,
      apiUrl: String,
      ttl: Int = 100
  ): String = {
    cacheDebugLog(s"cacheResult called with key='$key', apiUrl='$apiUrl', ttl=$ttl minutes")
    try {
      val result =
        memcachedCache.caching(key)(ttl =
          Some(Duration(ttl, TimeUnit.MINUTES))
        )(
          fetchFromAPI(apiUrl)
        )
      val output: String = result match {
        case Failure(exception) => {
          cacheDebugLog(s"Cache FAILURE for key '$key': ${exception.getClass.getName}: ${exception.getMessage}")
          println(s"Error Caching Content: ${exception.getMessage()}")
          fetchFromAPI(apiUrl)
        }
        case Success(value) => {
          cacheDebugLog(s"Cache SUCCESS for key '$key' - got value from cache or freshly fetched")
          value match {
            case output: String => 
              cacheDebugLog(s"Cached value length: ${output.length} chars")
              output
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
