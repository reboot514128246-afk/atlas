package com.netflix.atlas.json3

object JsonNestingDemonstration {
  def main(args: Array[String]): Unit = {
    val depth = 20000
    val nested = "[" * depth + "]" * depth
    println(s"Testing JSON nesting depth of $depth...")

    try {
      Json.decode[List[Any]](nested)
      println("Successfully decoded deeply nested JSON (unexpected).")
    } catch {
      case e: StackOverflowError =>
        println("VULNERABILITY CONFIRMED: StackOverflowError triggered by deep JSON nesting.")
      case _: Throwable =>
        println("Gracefully handled nesting depth (expected after fix).")
    }
  }
}
