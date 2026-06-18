// src/main/scala/jya/JyaJson.scala
package jya

import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path, StandardOpenOption}
import java.util.Locale

case class JyaJsonPoint(
    n: Int,
    angleDeg: Double,
    jRaw: Double,
    dRaw: Double,
    eRaw: Double,
    j: Double,
    d: Double,
    e: Double,
    absE: Double,
    negativeJOver225: Double
)

case class JyaJsonData(
    radius: Double,
    scale: Double,
    divisor: Double,
    angleStepDeg: Double,
    points: Vector[JyaJsonPoint]
)

object JyaJson {
  val defaultOutput: Path = Path.of("docs", "data", "jya-points.json")

  def data(steps: Int = 24): JyaJsonData = {
    val points = JyaSimulation.run(steps)
    val diagram = JyaDiagram.from(points)
    val scaledPoints = points.toVector.map { point =>
      val j = point.j * diagram.scale
      val d = point.d * diagram.scale
      val e = point.e * diagram.scale
      JyaJsonPoint(
        n = point.n,
        angleDeg = point.angleDeg,
        jRaw = point.j,
        dRaw = point.d,
        eRaw = point.e,
        j = j,
        d = d,
        e = e,
        absE = math.abs(e),
        negativeJOver225 = -j / JyaStepper.divisor
      )
    }

    JyaJsonData(
      radius = diagram.radius,
      scale = diagram.scale,
      divisor = JyaStepper.divisor,
      angleStepDeg = JyaStepper.angleStepDeg,
      points = scaledPoints
    )
  }

  def writeTo(path: Path = defaultOutput, steps: Int = 24): Path = {
    val parent = path.getParent
    if (parent != null) Files.createDirectories(parent)
    Files.writeString(
      path,
      toJson(data(steps)),
      StandardCharsets.UTF_8,
      StandardOpenOption.CREATE,
      StandardOpenOption.TRUNCATE_EXISTING,
      StandardOpenOption.WRITE
    )
    path
  }

  def toJson(data: JyaJsonData): String = {
    val points = data.points.map(pointJson).mkString(",\n")
    s"""|{
        |  "radius": ${num(data.radius)},
        |  "scale": ${num(data.scale)},
        |  "divisor": ${num(data.divisor)},
        |  "angleStepDeg": ${num(data.angleStepDeg)},
        |  "points": [
        |$points
        |  ]
        |}
        |""".stripMargin
  }

  private def pointJson(point: JyaJsonPoint): String =
    s"""|    {
        |      "n": ${point.n},
        |      "angleDeg": ${num(point.angleDeg)},
        |      "jRaw": ${num(point.jRaw)},
        |      "dRaw": ${num(point.dRaw)},
        |      "eRaw": ${num(point.eRaw)},
        |      "j": ${num(point.j)},
        |      "d": ${num(point.d)},
        |      "e": ${num(point.e)},
        |      "absE": ${num(point.absE)},
        |      "negativeJOver225": ${num(point.negativeJOver225)}
        |    }""".stripMargin

  private def num(value: Double): String =
    java.lang.String.format(Locale.ROOT, "%.12f", Double.box(value))
}
