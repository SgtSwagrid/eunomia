import IdeSettings.packagePrefix
import org.scalajs.jsenv.nodejs.NodeJSEnv
import org.scalajs.sbtplugin.ScalaJSPlugin
import sbtunidoc.ScalaUnidocPlugin

ThisBuild / description :=
  "Filtering, ordering and paging of lists for full stack Scala websites."

ThisBuild / homepage := Some(uri("https://github.com/SgtSwagrid/eunomia"))

// Stated, as the git remote is the host's when built there.
ThisBuild / scmInfo := Some(ScmInfo(
  uri("https://github.com/SgtSwagrid/eunomia"),
  "scm:git:https://github.com/SgtSwagrid/eunomia.git",
))

ThisBuild / organization         := "com.alecdorrington"
ThisBuild / organizationName     := "SgtSwagrid"
ThisBuild / organizationHomepage := Some(uri("https://github.com/SgtSwagrid"))

// Still in beta: anything may change between minor versions until 1.0.0.
ThisBuild / versionScheme := Some("early-semver")

ThisBuild / licenses :=
  List("MIT" -> uri("https://opensource.org/licenses/MIT"))

ThisBuild / developers := List(Developer(
  id = "SgtSwagrid",
  name = "Alec Dorrington",
  email = "alecdorrington@gmail.com",
  url = uri("https://github.com/SgtSwagrid"),
))

// Developed within a larger private project, which includes this build by
// reference and syncs it here. Every project id is prefixed with the library's
// name, so that none clashes with the host's.

val scala3 = "3.9.0"

ThisBuild / scalaVersion := scala3

ThisBuild / scalacOptions ++= Seq(
  "-explain",
  "-explain-types",
  "-explain-cyclic",
)

val projectRoot = "com.alecdorrington.eunomia"

// Whatever is compiled to JavaScript runs in the Node.js that sbt downloads
// itself (see `ManagedNode`), never in one on the `PATH`.
ThisBuild / jsEnv := Def.uncached {
  val node = ManagedNode.nodeExecutable.value.getAbsolutePath
  NodeJSEnv(NodeJSEnv.Config().withExecutable(node))
}

// The matrices' sources sit in their packages' directories rather than under a
// package prefix, as IntelliJ never gives one to the sources the JVM and JS
// share.
lazy val eunomiaCore = projectMatrix
  .in(file("core"))
  .settings(
    name := "eunomia-core",

    // A matrix resolves its sources against the working directory, which is
    // not this build's own when a host includes it by reference.
    sourceDirectory := (ThisBuild / baseDirectory).value / "core" / "src",
    Dependencies.circe,
    Dependencies.cats,
    Dependencies.munit,
  )
  .jvmPlatform(scalaVersions = Seq(scala3))
  .jsPlatform(scalaVersions = Seq(scala3))

lazy val eunomiaTapir = projectMatrix
  .in(file("tapir"))
  .dependsOn(eunomiaCore)
  .settings(
    name := "eunomia-tapir",

    // Pinned to this build's own base, as for the core.
    sourceDirectory := (ThisBuild / baseDirectory).value / "tapir" / "src",
    Dependencies.tapir,
    Dependencies.munit,
  )
  // Only the JVM's tests serve an endpoint, in memory.
  .jvmPlatform(
    scalaVersions = Seq(scala3),
    axisValues = Nil,
    configure = _.settings(Dependencies.tapirStub),
  )
  .jsPlatform(scalaVersions = Seq(scala3))

lazy val eunomiaServer = project
  .in(file("server"))
  .dependsOn(eunomiaCore.jvm(scala3))
  .settings(
    name          := "eunomia-server",
    packagePrefix := s"$projectRoot.server",
    Dependencies.database,
    Dependencies.munit,
  )

lazy val eunomiaClient = project
  .in(file("client"))
  .dependsOn(eunomiaCore.js(scala3))
  .enablePlugins(ScalaJSPlugin)
  .settings(
    name          := "eunomia-client",
    packagePrefix := s"$projectRoot.client",
    Dependencies.scalajs,
    Dependencies.laminar,
    Dependencies.circe,
    Dependencies.munit,
  )

lazy val eunomia = project
  .in(file("."))
  .enablePlugins(ScalaUnidocPlugin)
  .aggregate(
    (eunomiaCore.projectRefs ++ eunomiaTapir.projectRefs ++
      Seq[ProjectReference](eunomiaServer, eunomiaClient)) *,
  )
  .settings(
    publish / skip := true,

    // Scaladoc comes from the JVM side alone, as the JS side would document
    // the shared sources twice.
    ScalaUnidoc / unidoc / unidocProjectFilter := inProjects(
      eunomiaCore.jvm(scala3),
      eunomiaTapir.jvm(scala3),
      eunomiaServer,
    ),
    // sbt already names the project to Scaladoc, after its artifact, so that
    // name is replaced: an option given twice is warned of.
    ScalaUnidoc / unidoc / scalacOptions ~= { options =>
      val (before, after) = options.span(_ != "-project")
      before ++ Seq("-project", "Eunomia") ++ after.drop(2)
    },
  )
