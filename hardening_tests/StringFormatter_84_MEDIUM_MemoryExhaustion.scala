package com.netflix.atlas.hardening

import com.netflix.atlas.core.util.StringFormatter

object StringFormatter_84_MEDIUM_MemoryExhaustion {
  def main(args: Array[String]): Unit = {
    // We demonstrate that the output length is now capped
    val pattern = "%256s" * 1000
    val arg = "a" * 256
    val args = List.fill(1000)(arg)

    try {
      StringFormatter.format(pattern, args: _*)
      throw new RuntimeException("Should have failed with length limit")
    } catch {
      case e: IllegalArgumentException if e.getMessage.contains("exceeds limit of 65536") =>
        println(s"Caught expected exception: $e")
    }
  }
}
