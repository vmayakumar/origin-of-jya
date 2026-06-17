name := "origin-of-jya"

scalaVersion := "2.13.12"

libraryDependencies ++= Seq(
  "org.typelevel" %% "cats-core"   % "2.10.0",
  "org.typelevel" %% "cats-effect" % "3.5.4",
  "org.scalatest" %% "scalatest"   % "3.2.18" % Test
)

fork := true
javaOptions += "-Dcats.effect.warnOnNonMainThreadDetected=false"
