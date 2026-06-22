package com.netflix.atlas.json3

import munit.FunSuite
import tools.jackson.core.exc.StreamConstraintsException

class JsonNestingSuite extends FunSuite {
  test("deeply nested json") {
    val depth = 1000
    val nested = "[" * depth + "]" * depth

    intercept[StreamConstraintsException] {
      Json.decode[List[Any]](nested)
    }
  }
}
