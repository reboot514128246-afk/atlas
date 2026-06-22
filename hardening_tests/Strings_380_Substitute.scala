package com.netflix.atlas.core.util

object StringsSubstituteDemonstration {
  def main(args: Array[String]): Unit = {
    val input = "$(unclosed"
    val result = Strings.substitute(input, Map.empty[String, String])
    println(s"Input: $input")
    println(s"Result: $result")
    if (result == "$unclosed") {
      println("VULNERABILITY CONFIRMED: unclosed variable expression was incorrectly parsed and modified.")
    } else {
      println(s"Result is $result")
    }
  }
}
