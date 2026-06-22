/*
 * Copyright 2014-2026 Netflix, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.netflix.atlas.hardening

import com.netflix.atlas.core.stacklang.*

object StandardVocabulary_534_HIGH_RollCrash {

  def main(args: Array[String]): Unit = {
    val interpreter = Interpreter(StandardVocabulary.allWords)
    val query = "a,b,2,:roll"
    println(s"Executing: $query")
    try {
      interpreter.execute(query)
      throw new RuntimeException("Should have failed with unknown word or no match")
    } catch {
      case e: IllegalStateException if e.getMessage.contains("no matches for word ':roll'") =>
        println(s"Caught expected exception: $e")
    }
  }
}
