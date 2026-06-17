// src/main/scala/jya/JyaJsonMain.scala
package jya

import cats.effect.{IO, IOApp}

object JyaJsonMain extends IOApp.Simple {
  val run: IO[Unit] =
    IO.blocking(JyaJson.writeTo()).flatMap { path =>
      IO.println(s"Wrote ${path.toString}")
    }
}
