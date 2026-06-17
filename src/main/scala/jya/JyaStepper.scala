// src/main/scala/jya/JyaStepper.scala
package jya

import cats.data.State

// Aryabhata's Jya (Rsine difference) recurrence: 24 steps of 3.75 degrees
// span the quarter circle. J is the sine height, D its first difference
// (rate of change), E = -J/225 its second difference (acceleration).
object JyaStepper {
  val divisor: Double      = 225.0
  val angleStepDeg: Double = 90.0 / 24.0

  def acceleration(j: Double): Double = -j / divisor

  val step: State[JyaState, JyaPoint] = State { s =>
    val nCurrent = s.n
    val jCurrent = s.j
    val dCurrent = s.d
    val eCurrent = acceleration(jCurrent)
    val dNext    = dCurrent + eCurrent
    val jNext    = jCurrent + dNext
    val point    = JyaPoint(nCurrent, nCurrent * angleStepDeg, jCurrent, dCurrent, eCurrent)
    (JyaState(nCurrent + 1, jNext, dNext), point)
  }
}
