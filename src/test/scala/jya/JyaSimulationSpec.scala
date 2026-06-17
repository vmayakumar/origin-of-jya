// src/test/scala/jya/JyaSimulationSpec.scala
package jya

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class JyaSimulationSpec extends AnyFunSuite with Matchers {

  test("run(24) returns 25 points (24 steps + final appended point)") {
    val points = JyaSimulation.run(24)
    assert(points.length === 25)
  }

  test("first point starts at angle 0, J=0, D=225 (the first Rsine difference)") {
    val points = JyaSimulation.run(24)
    assert(points.head.angleDeg === 0.0 +- 1e-10)
    assert(points.head.j        === 0.0 +- 1e-10)
    assert(points.head.d        === 225.0 +- 1e-10)
  }

  test("last point reaches angle 90 with D near zero and E at its most negative") {
    val points = JyaSimulation.run(24)
    val last   = points.last
    assert(last.angleDeg === 90.0 +- 1e-10)
    assert(last.j        === 3375.40729536156  +- 1e-6)
    assert(last.d        === 0.8643412912929911 +- 1e-6)
    assert(last.e        === -15.001810201606933 +- 1e-6)
  }

  test("rate of change D decreases monotonically toward 90 degrees") {
    val points = JyaSimulation.run(24)
    val ds     = points.map(_.d)
    ds.zip(ds.tail).foreach { case (prev, next) => assert(next <= prev) }
  }

  test("acceleration magnitude |E| grows monotonically, peaking near 90 degrees") {
    val points = JyaSimulation.run(24)
    val esAbs  = points.map(p => math.abs(p.e))
    esAbs.zip(esAbs.tail).foreach { case (prev, next) => assert(next >= prev) }
  }
}
