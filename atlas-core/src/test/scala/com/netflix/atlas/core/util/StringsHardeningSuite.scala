package com.netflix.atlas.core.util

import munit.FunSuite

class StringsHardeningSuite extends FunSuite {
  test("unescape partial unicode") {
    assertEquals(Strings.unescape("foo\\u12"), "foo\\u12")
    assertEquals(Strings.unescape("\\u12"), "\\u12")
    assertEquals(Strings.unescape("\\u1234"), "\u1234")
  }

  test("substitute unclosed variable") {
    val input = "$(unclosed"
    assertEquals(Strings.substitute(input, Map.empty[String, String]), "$unclosed")
  }

  test("substitute invalid simple variable") {
    val input = "$!"
    assertEquals(Strings.substitute(input, Map.empty[String, String]), "$!")
  }
}
