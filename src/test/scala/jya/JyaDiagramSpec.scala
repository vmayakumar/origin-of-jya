// src/test/scala/jya/JyaDiagramSpec.scala
package jya

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class JyaDiagramSpec extends AnyFunSuite with Matchers {

  test("diagram uses Aryabhata's canonical radius for the first-quadrant circle") {
    val points  = JyaSimulation.run(24)
    val diagram = JyaDiagram.from(points)

    assert(diagram.radius === 3438.0 +- 1e-10)
  }

  test("diagram scales computed recurrence values into the canonical radius") {
    val points  = JyaSimulation.run(24)
    val diagram = JyaDiagram.from(points)

    assert(diagram.scale === 3438.0 / points.last.j +- 1e-10)
  }

  test("quarter-circle arc starts on the x-axis and ends on the y-axis") {
    val diagram = JyaDiagram.from(JyaSimulation.run(24))

    val first = diagram.arcPoints.head
    val last  = diagram.arcPoints.last

    assert(first.x === diagram.radius +- 1e-10)
    assert(first.y === 0.0 +- 1e-10)
    assert(last.x  === 0.0 +- 1e-10)
    assert(last.y  === diagram.radius +- 1e-10)
  }

  test("each Jya height is a vertical segment from the x-axis to the scaled computed height") {
    val points  = JyaSimulation.run(24)
    val diagram = JyaDiagram.from(points)

    diagram.heights.zip(points).foreach { case (height, point) =>
      assert(height.base.x === height.top.x +- 1e-10)
      assert(height.base.y === 0.0 +- 1e-10)
      assert(height.top.y  === point.j * diagram.scale +- 1e-10)
    }
  }

  test("final height reaches the top of the quadrant at 90 degrees") {
    val diagram = JyaDiagram.from(JyaSimulation.run(24))
    val finalHeight = diagram.heights.last

    assert(finalHeight.top.x === 0.0 +- 1e-10)
    assert(finalHeight.top.y === diagram.radius +- 1e-10)
  }

  test("scaled absolute acceleration is proportional to scaled Jya height") {
    val points  = JyaSimulation.run(24)
    val diagram = JyaDiagram.from(points)

    points.foreach { point =>
      val scaledJ = point.j * diagram.scale
      val scaledAbsE = math.abs(point.e * diagram.scale)

      assert(scaledAbsE * JyaStepper.divisor === scaledJ +- 1e-10)
    }
  }
}
