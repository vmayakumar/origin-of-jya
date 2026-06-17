// src/test/scala/jya/JyaJsonSpec.scala
package jya

import java.nio.charset.StandardCharsets
import java.nio.file.Files

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class JyaJsonSpec extends AnyFunSuite with Matchers {

  test("data exports scaled Jya points with canonical radius endpoint") {
    val data = JyaJson.data()

    assert(data.radius === 3438.0 +- 1e-10)
    assert(data.divisor === 225.0 +- 1e-10)
    assert(data.points.length === 25)
    assert(data.points.last.angleDeg === 90.0 +- 1e-10)
    assert(data.points.last.j === data.radius +- 1e-10)
  }

  test("data includes absE and negativeJOver225 derived from scaled J") {
    val data = JyaJson.data()

    data.points.foreach { point =>
      assert(point.absE === math.abs(point.e) +- 1e-10)
      assert(point.negativeJOver225 === -point.j / data.divisor +- 1e-10)
    }
  }

  test("writeTo overwrites an existing json file") {
    val dir = Files.createTempDirectory("jya-json-spec")
    val path = dir.resolve("jya-points.json")
    Files.writeString(path, "stale", StandardCharsets.UTF_8)

    JyaJson.writeTo(path)

    val written = Files.readString(path, StandardCharsets.UTF_8)
    assert(!written.contains("stale"))
    assert(written.contains("\"radius\": 3438.000000000000"))
    assert(written.contains("\"points\""))
  }
}
