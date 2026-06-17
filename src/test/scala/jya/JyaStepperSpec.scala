// src/test/scala/jya/JyaStepperSpec.scala
package jya

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class JyaStepperSpec extends AnyFunSuite with Matchers {

  test("step from initial state produces correct next JyaState") {
    val initial = JyaState(n = 0, j = 0.0, d = 225.0)
    val (nextState, _) = JyaStepper.step.run(initial).value
    assert(nextState.n === 1)
    assert(nextState.j === 225.0 +- 1e-10)        // J2 = J1 + D1 = 0 + 225
    assert(nextState.d === 225.0 +- 1e-10)         // D2 = D1 + E1 = 225 + 0 (E1 = -J1/225 = 0)
  }

  test("step from initial state emits correct JyaPoint") {
    val initial = JyaState(n = 0, j = 0.0, d = 225.0)
    val (_, point) = JyaStepper.step.run(initial).value
    assert(point.n        === 0)
    assert(point.angleDeg === 0.0 +- 1e-10)
    assert(point.j        === 0.0 +- 1e-10)
    assert(point.d        === 225.0 +- 1e-10)
    assert(point.e        === 0.0 +- 1e-10)        // E1 = -J1/225 = -0/225
  }

  test("second step computes E from the new J and decreases D") {
    val s = JyaState(n = 1, j = 225.0, d = 225.0)
    val (nextState, point) = JyaStepper.step.run(s).value
    assert(point.e        === -1.0 +- 1e-10)       // E2 = -225/225 = -1
    assert(nextState.d    === 224.0 +- 1e-10)      // D3 = D2 + E2 = 225 - 1
    assert(nextState.j    === 449.0 +- 1e-10)      // J3 = J2 + D3 = 225 + 224
  }

  test("angleStepDeg divides 90 degrees into 24 equal parts") {
    assert(JyaStepper.angleStepDeg * 24 === 90.0 +- 1e-10)
  }
}
