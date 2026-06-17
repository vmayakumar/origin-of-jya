// src/main/scala/jya/JyaSimulation.scala
package jya

import cats.implicits._

object JyaSimulation {
  // J1 = 0 (sine of 0 degrees), D1 = 225 (first Rsine difference)
  val initial: JyaState = JyaState(n = 0, j = 0.0, d = 225.0)

  def run(steps: Int = 24): List[JyaPoint] = {
    val (finalState, points) = JyaStepper.step.replicateA(steps).run(initial).value
    points :+ JyaPoint(
      finalState.n,
      finalState.n * JyaStepper.angleStepDeg,
      finalState.j,
      finalState.d,
      JyaStepper.acceleration(finalState.j)
    )
  }
}
