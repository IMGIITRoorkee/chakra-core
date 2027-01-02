import Dependencies._

ThisBuild / scalaVersion := "2.13.6"
ThisBuild / version := "0.2.0-SNAPSHOT"
ThisBuild / organization := "in.channeli.img"
ThisBuild / organizationName := "Information Management Group"

// scalafmt looks only at the Scala files that differ from this ref, so old code is not reformatted.
Global / scalafmtFilter := s"diff-ref=${sys.env.getOrElse("SCALAFMT_BASE", "upstream/staging")}"
Global / scalafmtPrintDiff := true
// sbt does not see that the scalafmt tasks read the filter, and would warn that it is unused.
Global / excludeLintKeys += scalafmtFilter

lazy val root = (project in file("."))
  .enablePlugins(JavaAppPackaging)
  .settings(
    name := "chakra-core",
    // Resolve the archive beside the packaged jars, independent of the caller's working directory.
    bashScriptExtraDefines += """if [[ -r "$lib_dir/chakra-core.jsa" ]]; then
                                |  addJava "-XX:SharedArchiveFile=$lib_dir/chakra-core.jsa"
                                |fi""".stripMargin,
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
