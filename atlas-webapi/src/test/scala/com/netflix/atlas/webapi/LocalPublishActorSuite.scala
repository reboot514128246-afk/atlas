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
package com.netflix.atlas.webapi

import com.netflix.atlas.core.db.MemoryDatabase
import com.netflix.atlas.core.model.DatapointTuple
import com.netflix.atlas.core.model.ItemId
import com.netflix.spectator.api.DefaultRegistry
import com.typesafe.config.ConfigFactory
import munit.FunSuite

class LocalPublishActorSuite extends FunSuite {

  private val config = ConfigFactory.parseString("""
    atlas.core.db {
      block-size = 60
      num-blocks = 12
      rebuild-frequency = 10s
      test-mode = true
    }
  """)
  private val registry = new DefaultRegistry()

  test("DatapointProcessor update") {
    val db = new MemoryDatabase(registry, config.getConfig("atlas.core.db"))
    val processor = new LocalPublishActor.DatapointProcessor(registry, db)

    val ts = registry.clock().wallTime()
    val dp1 = DatapointTuple(ItemId("1234567890abcdef1234567890abcdef"), Map("name" -> "foo", "ds-type" -> "gauge"), ts, 42.0)
    val dp2 = DatapointTuple(ItemId("abcdef1234567890abcdef1234567890"), Map("name" -> "bar", "ds-type" -> "counter"), ts, 1.0)

    processor.update(List(dp1, dp2))

    // Verification: check if the metrics were added to the memory database
    db.rebuildIndex()
    assertEquals(db.index.size, 2)
  }

  test("DatapointProcessor ds-type handling") {
    val db = new MemoryDatabase(registry, config.getConfig("atlas.core.db"))
    val processor = new LocalPublishActor.DatapointProcessor(registry, db)
    val ts = registry.clock().wallTime()

    val types = List("gauge", "counter", "rate", "sum", "unknown")
    val dps = types.zipWithIndex.map { case (t, i) =>
      val id = ItemId(f"$i%032x")
      DatapointTuple(id, Map("name" -> t, "ds-type" -> t), ts, 1.0)
    }

    processor.update(dps)
    db.rebuildIndex()
    assertEquals(db.index.size, 5)
  }
}
