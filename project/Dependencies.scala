import sbt._

object Dependencies {
  lazy val scalaTest = "org.scalatest" %% "scalatest" % "3.2.8"
  lazy val scopt = "com.github.scopt" %% "scopt" % "4.0.1"
  lazy val scalaXml = "org.scala-lang.modules" %% "scala-xml" % "2.0.0"
  lazy val json4s = "org.json4s" %% "json4s-native" % "4.0.3"
  lazy val json4sJackson = "org.json4s" %% "json4s-jackson" % "4.0.3"
  lazy val httpClient = "org.apache.httpcomponents" % "httpclient" % "4.5.13"
  lazy val htmlSanitizer = "com.googlecode.owasp-java-html-sanitizer" % "owasp-java-html-sanitizer" % "20240325.1"
}
