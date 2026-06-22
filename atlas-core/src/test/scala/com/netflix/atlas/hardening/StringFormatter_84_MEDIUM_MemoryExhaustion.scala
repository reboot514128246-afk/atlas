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
