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

import org.apache.pekko.actor.ActorSystem
import org.apache.pekko.actor.Props
import org.apache.pekko.testkit.TestKit
import org.apache.pekko.testkit.TestProbe
import com.netflix.atlas.core.db.MemoryDatabase
import com.netflix.atlas.core.model.EvalContext
import com.netflix.atlas.core.model.Query
import com.netflix.spectator.api.DefaultRegistry
import com.typesafe.config.ConfigFactory
import munit.FunSuite
import scala.util.Failure

class LocalDatabaseActorSuite extends FunSuite {

  private implicit val system: ActorSystem = ActorSystem("LocalDatabaseActorSuite")
  private val config = ConfigFactory.parseString("""
    atlas.core.db {
      block-size = 60
      num-blocks = 12
      rebuild-frequency = 10s
      test-mode = true
    }
  """)
  private val registry = new DefaultRegistry()

  override def afterAll(): Unit = {
    TestKit.shutdownActorSystem(system)
  }

  test("handle ListKeysRequest") {
    val db = new MemoryDatabase(registry, config.getConfig("atlas.core.db"))
    val actor = system.actorOf(Props(new LocalDatabaseActor(db)))
    val probe = TestProbe()

    probe.send(actor, TagsApi.ListKeysRequest(com.netflix.atlas.core.index.TagQuery(Some(Query.True))))
    probe.expectMsg(TagsApi.KeyListResponse(Nil))
  }

  test("handle DataRequest") {
    val db = new MemoryDatabase(registry, config.getConfig("atlas.core.db"))
    val actor = system.actorOf(Props(new LocalDatabaseActor(db)))
    val probe = TestProbe()

    val context = EvalContext(0, 60, 60)
    probe.send(actor, GraphApi.DataRequest(context, Nil))
    probe.expectMsg(GraphApi.DataResponse(60, Map.empty))
  }

  test("handle error") {
    val db = null // Will cause NPE
    val actor = system.actorOf(Props(new LocalDatabaseActor(db)))
    val probe = TestProbe()

    probe.send(actor, TagsApi.ListKeysRequest(com.netflix.atlas.core.index.TagQuery(Some(Query.True))))
    probe.expectMsgClass(classOf[Failure[Throwable]])
  }
}
