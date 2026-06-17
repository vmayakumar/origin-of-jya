// src/main/scala/jya/JyaDiagram.scala
package jya

case class DiagramCoord(x: Double, y: Double)

case class JyaHeight(base: DiagramCoord, top: DiagramCoord, point: JyaPoint)

case class JyaDiagram(radius: Double, scale: Double, arcPoints: Vector[DiagramCoord], heights: Vector[JyaHeight])

object JyaDiagram {
  val canonicalRadius: Double = 3438.0

  def from(
      points: List[JyaPoint],
      arcSamples: Int = 96,
      radius: Double = canonicalRadius
  ): JyaDiagram = {
    require(points.nonEmpty, "points must be non-empty")
    require(arcSamples > 0, "arcSamples must be positive")
    require(points.last.j != 0.0, "final Jya height must be non-zero")

    val scale = radius / points.last.j
    val arc = (0 to arcSamples).toVector.map { i =>
      val angleRad = math.toRadians(90.0 * i / arcSamples)
      DiagramCoord(radius * math.cos(angleRad), radius * math.sin(angleRad))
    }
    val heights = points.toVector.map { point =>
      val angleRad = math.toRadians(point.angleDeg)
      val x = radius * math.cos(angleRad)
      JyaHeight(
        base = DiagramCoord(x, 0.0),
        top = DiagramCoord(x, point.j * scale),
        point = point
      )
    }

    JyaDiagram(radius, scale, arc, heights)
  }
}
