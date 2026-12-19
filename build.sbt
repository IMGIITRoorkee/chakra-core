import Dependencies._

ThisBuild / scalaVersion := "2.13.6"
ThisBuild / version := "0.2.0-SNAPSHOT"
ThisBuild / organization := "in.channeli.img"
ThisBuild / organizationName := "Information Management Group"

lazy val root = (project in file("."))
  .enablePlugins(JavaAppPackaging)
  .settings(
    name := "chakra-core",
    // The transpiler writes into global singletons, so suites cannot share a JVM concurrently.
    Test / parallelExecution := false,
    libraryDependencies += scalaTest % Test,
    libraryDependencies += scopt,
    libraryDependencies += scalaXml,
    libraryDependencies += json4s,
    libraryDependencies += json4sJackson,
    libraryDependencies += httpClient,
    libraryDependencies += htmlSanitizer,
    libraryDependencies += "com.github.cb372" %% "scalacache-memcached" % "0.28.0"
  )

// See https://www.scala-sbt.org/1.x/docs/Using-Sonatype.html for instructions on how to publish to Sonatype.
