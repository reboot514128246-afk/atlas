package com.netflix.atlas.hardening

import com.netflix.atlas.core.stacklang.*

object StandardVocabulary_393_HIGH_PickCrash {
  def main(args: Array[String]): Unit = {
    val interpreter = Interpreter(StandardVocabulary.allWords)
    val query = "a,b,2,:pick"
    println(s"Executing: $query")
    try {
      interpreter.execute(query)
      throw new RuntimeException("Should have failed with unknown word or no match")
    } catch {
      case e: IllegalStateException if e.getMessage.contains("no matches for word ':pick'") =>
        println(s"Caught expected exception: $e")
    }
  }
}
