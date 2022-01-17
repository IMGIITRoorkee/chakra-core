import Dependencies._

ThisBuild / scalaVersion := "2.13.6"
ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / organization := "in.channeli.img"
ThisBuild / organizationName := "Information Management Group"

lazy val root = (project in file("."))
  .enablePlugins(JavaAppPackaging)
  .settings(
    name := "cms-transpiler",
    libraryDependencies += scalaTest % Test,
    libraryDependencies += scopt,
    libraryDependencies += scalaXml,
    libraryDependencies += json4s,
    libraryDependencies += json4sJackson,
    libraryDependencies += httpClient
  )

// See https://www.scala-sbt.org/1.x/docs/Using-Sonatype.html for instructions on how to publish to Sonatype.
