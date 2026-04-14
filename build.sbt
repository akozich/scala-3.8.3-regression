
ThisBuild / scalaVersion     := "3.8.3"
ThisBuild / version          := "0.1.0-SNAPSHOT"
ThisBuild / organization     := "com.example"
ThisBuild / organizationName := "example"
ThisBuild / scalacOptions += "-Yexplicit-nulls"

lazy val root = (project in file("."))
  .settings(
    name := "Sentry Client App",
    libraryDependencies += "io.sentry" % "sentry" % "6.19.0",
    libraryDependencies += "org.slf4j" % "slf4j-api" % "2.0.17"
  )
