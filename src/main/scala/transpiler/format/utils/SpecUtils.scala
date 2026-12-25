package transpiler.format.utils

import scala.collection.immutable.ListSet
import scala.language.postfixOps

import org.apache.http.client.config.RequestConfig
import org.apache.http.client.methods.HttpGet
import org.apache.http.impl.client.HttpClients
import org.apache.http.util.EntityUtils
import org.json4s._
import org.json4s.jackson.JsonMethods._

import java.net.URLEncoder

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.utils.JSONConfig
import transpiler.format.CustomException
import scala.util.matching.Regex

object SpecUtils {

  var replaceAssets: Boolean = false

  // Pre Populate this ListSet only with the JS files you have to compulsarily load and that too
  // only if In a fixed order. And write it in the reverse order in which they are loaded.
  private val defaultJs: ListSet[String] =
    ListSet(
      "icon-library.js",
      "social-icon.js",
      "color_change.js",
      "menu.js",
      "search.js"
    )

  val headJs: ListSet[String] = ListSet("header.js")
  var js: ListSet[String] = defaultJs

  // Every page links the same URL for an asset, so browsers and CDNs can share one cached copy.
  def assetQuery(): String =
    JSONConfig.getOptionalLibraryConfig("asset_version") match {
      case ""      => ""
      case version => s"?v=${URLEncoder.encode(version, "UTF-8")}"
    }

  def importJS(jsFiles: ListSet[String]): Unit = {
    jsFiles.foldRight()((a, b) =>
      ioWriter.puts(
        s"<script src=\"${JSONConfig.getLibraryJSConfig()}${a}${assetQuery()}\"> </script>"
      )
    )
  }

  private val defaultCss: Set[String] = Set("index.css")

  var css: Set[String] = defaultCss

  // Restores the mutable transpile state that accumulates across a run.
  def reset(): Unit = {
    replaceAssets = false
    js = defaultJs
    css = defaultCss
  }

  def importCSS(cssFiles: Set[String]): Unit = {
    {
      cssFiles.foreach(cssFile =>
        ioWriter.puts(
          s"<link rel=\"stylesheet\" href=\"${JSONConfig
            .getLibraryCSSConfig()}${cssFile}${assetQuery()}\">"
        )
      )
    }
  }

  def getAttrib(
      xmlNode: xml.Node,
      attrib: String,
      default: String = ""
  ): String = {
    xmlNode.attribute(attrib) match {
      case Some(value) => {
        value.text
      }
      case None => default
    }

  }

  def getBooleanAttrib(xmlNode: xml.Node, attrib: String): Boolean = {
    getAttrib(xmlNode, attrib) match {
      case "true" => true
      case _      => false
    }
  }

  def getInverted(
      xmlNode: xml.Node
  ): Boolean = {
    getAttrib(xmlNode, "inverted") match {
      case "true" => true
      case ""     => false
    }
  }

  /* Below are helper methods for dynamic components, which use requests and responses
   */

  // This method assumes that the base of the API call(till the app path) is in the components.json file, so you only need to give
  // data post that.
  def getDataFromApi(
      apiName: String,
      queryParams: Map[String, String],
      base: String
  ): Map[String, Any] = {

    val baseKey = Array(base, "base_url").mkString("_").toLowerCase()
    val baseUrlMap = JSONConfig.getLibraryConfigMap("base_urls")
    val baseUrl = baseUrlMap(baseKey)
    val url = new StringBuilder
    // TODO: Use URIBuilder here
    url.append(
      s"$baseUrl/${URLEncoder.encode(apiName, "UTF-8").replace("+", "%20")}"
    )
    var first = true;
    // Iterate over the map to add all the qeury params to the url
    queryParams.foreach {
      case (k, v) => {
        url.append(s"${first match {
          case true => {
            // If this is first query param, we need a ? else we need a &. Functional goes brrr
            first = false
            "?"
          }
          case false => "&"
        }}$k=${URLEncoder.encode(v, "UTF-8").replace("+", "%20")}")
      }
    }

    // We add the Auth header required by our omniport API here!
    val data = getStringFromUrl(
      url.result(),
      Map("Authorization" -> JSONConfig.getLibraryConfig("secret_token"))
    )

    implicit val formats = org.json4s.DefaultFormats

    parse(data).extract[Map[String, Any]]

  }

  // GETs a URL and returns the body; any non-2xx status throws, and the client is always closed.
  def getStringFromUrl(
      url: String,
      headers: Map[String, String] = Map(),
      connectTimeoutMs: Int = 3000,
      socketTimeoutMs: Int = 10000
  ): String = {
    val requestConfig = RequestConfig
      .custom()
      .setConnectTimeout(connectTimeoutMs)
      .setConnectionRequestTimeout(connectTimeoutMs)
      .setSocketTimeout(socketTimeoutMs)
      .build()
    val client = HttpClients.custom().setDefaultRequestConfig(requestConfig).build()
    try {
      val httpGet = new HttpGet(url)
      headers.foreach { case (name, value) => httpGet.addHeader(name, value) }
      val response = client.execute(httpGet)
      try {
        if (response.getStatusLine.getStatusCode / 100 != 2) {
          throw CustomException(
            s"Error Making the request to $url, Status line is ${response.getStatusLine}"
          )
        }
        val entity = response.getEntity
        if (entity == null) "" else EntityUtils.toString(entity, "UTF-8")
      } finally response.close()
    } finally client.close()
  }

  // Helper methods to get data from parsed JSON Response.

  // This method returns a string value from the JSON
  def getStringFromResponse(
      jsonResponse: Map[String, Any],
      field: String
  ): String = {
    var x: String = jsonResponse.get(field) match {
      case Some(value) => {
        value match {
          case str: String =>
            str
          case n: Int =>
            n.toString
          case n: Long =>
            n.toString
          case n: Double =>
            n.toString
          case n: Boolean =>
            n.toString
          case n: BigInt =>
            n.toString.replaceAll("&", "&amp;")
          case null => ""
          case _ =>
            throw CustomException(s"Error Parsing key in Config $field")
        }
      }
      case None => ""
    }
    // regex for excluding all html escaped characters like &nbsp; &ndash; etc.
    getXMLSafeString(x)
  }

  // The five XML entities and numeric references, decoded before escaping so escaping is idempotent.
  private val xmlEntityRef =
    """&(amp|lt|gt|quot|apos|#[0-9]{1,7}|#[xX][0-9a-fA-F]{1,6});""".r

  private def isXmlChar(codePoint: Int): Boolean =
    codePoint == 0x9 || codePoint == 0xa || codePoint == 0xd ||
      (codePoint >= 0x20 && codePoint <= 0xd7ff) ||
      (codePoint >= 0xe000 && codePoint <= 0xfffd) ||
      (codePoint >= 0x10000 && codePoint <= 0x10ffff)

  private def decodeXmlEntity(name: String): String = name match {
    case "amp"  => "&"
    case "lt"   => "<"
    case "gt"   => ">"
    case "quot" => "\""
    case "apos" => "'"
    case ref =>
      val codePoint =
        if (ref.startsWith("#x") || ref.startsWith("#X"))
          Integer.parseInt(ref.drop(2), 16)
        else Integer.parseInt(ref.drop(1))
      if (isXmlChar(codePoint)) new String(Character.toChars(codePoint))
      else ""
  }

  // Every & < > " ' is escaped, so the result is safe in XML text and in either kind of quoted attribute.
  def getXMLSafeString(
      unsafeStr: String
  ): String = {
    val decoded = xmlEntityRef.replaceAllIn(
      unsafeStr,
      m => Regex.quoteReplacement(decodeXmlEntity(m.group(1)))
    )
    val escaped = new StringBuilder
    decoded.foreach {
      case '&'  => escaped.append("&amp;")
      case '<'  => escaped.append("&lt;")
      case '>'  => escaped.append("&gt;")
      case '"'  => escaped.append("&quot;")
      case '\'' => escaped.append("&apos;")
      case c    => escaped.append(c)
    }
    // unicode characters will be added as it fails into this character class
    val invalidUnicodeChars =
      """[\u0000-\u0008\u000B\u000C\u000E-\u001F]+""".r
    invalidUnicodeChars.replaceAllIn(escaped.result(), "")
  }
  // This method returns a List field from Response
  def getListFromResponse(
      jsonResponse: Map[String, Any],
      field: String
  ): List[Any] = {
    jsonResponse.get(field) match {
      case Some(srcList: List[Any]) =>
        srcList
      case Some(singleObject: String) =>
        List(singleObject.replaceAll("&", "&amp;"))
      case None =>
        List()
      case unknown =>
        throw CustomException("Unable to get List From response")
    }
  }

  // This method returns a Map field from Response
  def getMapFromResponse(
      jsonResponse: Map[String, Any],
      field: String
  ): Map[Any, Any] = {
    jsonResponse.get(field) match {
      case Some(map: Map[Any, Any] @unchecked) => map
      case None                                => Map()
      case unknown => throw CustomException("Unable to get Map from response")
    }
  }

  def getStrMapFromResponse(
      jsonResponse: Map[String, Any],
      field: String
  ): Map[String, Any] = {
    jsonResponse.get(field) match {
      case Some(map: Map[String, Any] @unchecked) => map
      case None                                   => Map()
      case unknown => throw CustomException("Unable to get Map from response")
    }
  }

  def getMapFromAny(
      instance: Any
  ): Map[String, Any] = {
    instance match {
      case map: Map[String, Any] @unchecked => map
      case None                             => Map()
      case unknown => throw CustomException("Can't parse to map")
    }
  }

  def formatCountryResponse(country: String): String = {
    country.split("_").map(_.toLowerCase.capitalize).mkString(" ")
  }

  def getCommaSeparatedString(items: Array[String]): String = {
    var result: Array[String] = Array()
    for(item <- items) {
      if(item != "" && item != "null" && item != "None") result :+= item
    }
    result.mkString(", ")
  } 
}
