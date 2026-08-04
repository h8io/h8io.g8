import Dependencies.*
import h8io.sbt.dependencies.*

val ProjectName = "$name;format="norm,word"$"
val SiteRoot = s"https://\$ProjectName.h8.io/"

inThisBuild(
  List(
    organization := "io.h8",
    organizationName := "H8IO",
    organizationHomepage := Some(url("https://github.com/h8io/")),
    homepage := Some(url(SiteRoot)),
    scmInfo := Some(ScmInfo(url(s"https://github.com/h8io/\$ProjectName"), s"scm:git@github.com:h8io/\$ProjectName.git")),
    licenses := List("Apache-2.0" -> url("http://www.apache.org/licenses/LICENSE-2.0.txt")),
    developers := List(
      Developer(
        id = "eshu",
        name = "Pavel",
        email = "tjano.xibalba@gmail.com",
        url = url("https://github.com/eshu/")))
  ))

ThisBuild / scalaVersion := "2.13.18"
ThisBuild / crossScalaVersions += "2.12.21"
ThisBuild / javacOptions ++= Seq("--release", "11")

ThisBuild / versionScheme := Some("semver-spec")
ThisBuild / dynverSonatypeSnapshots := true
ThisBuild / dynverSeparator := "-"

ThisBuild / scalacOptions ++=
  Seq("-Xsource:3", "-language:higherKinds", "--deprecation", "--feature", "--unchecked", "-Xlint:_",
    "-Xfatal-warnings", "-opt:l:inline", "-opt-warnings")
ThisBuild / scalacOptions ++=
  (CrossVersion.partialVersion(scalaVersion.value) match {
    case Some((2, 13)) => Seq("--explain-types", "--language:_", "-Wunused:_", "-Wdead-code")
    case Some((2, 12)) => Seq("-Ywarn-unused", "-Ywarn-dead-code", "-Ywarn-unused:-nowarn", "-Ypartial-unification")
    case _ => Nil
  })

ThisBuild / coverageSummaryStmtLowThreshold := 100
ThisBuild / coverageSummaryStmtHighThreshold := 100
ThisBuild / coverageSummaryBranchLowThreshold := 100
ThisBuild / coverageSummaryBranchHighThreshold := 100

ThisBuild / libraryDependencies ++= TestBundle % Test

val root = (project in file("."))
  .settings(name := ProjectName)
  .enablePlugins(ScoverageSummaryPlugin)

val pages = (project in file("pages"))
  .settings(
    name := s"\$ProjectName-pages",
    publish / skip := true,
    publishLocal / skip := true,
    tlSiteApiUrl := Some(url(s"\${SiteRoot}api/scala-2.13/")),
    tlSiteHelium ~= { _.site.mainNavigation(depth = 3) }
  )
  .dependsOn(root)
  .enablePlugins(ScalaUnidocPlugin, TypelevelSitePlugin)
