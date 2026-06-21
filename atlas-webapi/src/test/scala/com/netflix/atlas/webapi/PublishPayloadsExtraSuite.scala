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

import munit.FunSuite

class PublishPayloadsExtraSuite extends FunSuite {

  test("decodeList") {
    val json = """[{"tags":{"name":"foo"},"timestamp":12345,"value":42.0}]"""
    val result = PublishPayloads.decodeList(json)
    assertEquals(result.size, 1)
    assertEquals(result.head.tags, Map("name" -> "foo"))
    assertEquals(result.head.timestamp, 12345L)
    assertEquals(result.head.value, 42.0)
  }

  test("encodeList") {
    val data = PublishPayloads.decodeList("""[{"tags":{"name":"foo"},"timestamp":12345,"value":42.0}]""")
    val json = PublishPayloads.encodeList(data)
    val result = PublishPayloads.decodeList(json)
    assertEquals(result, data)
  }

  test("decodeCompactBatch") {
    val data = List(
      PublishPayloads.decodeDatapoint("""{"tags":{"name":"foo","cluster":"bar"},"timestamp":12345,"value":42.0}""")
    )
    val compactJson = PublishPayloads.encodeCompactBatch(data)
    val result = PublishPayloads.decodeCompactBatch(compactJson)
    assertEquals(result.size, 1)
    assertEquals(result.head.tags, Map("name" -> "foo", "cluster" -> "bar"))
    assertEquals(result.head.timestamp, 12345L)
    assertEquals(result.head.value, 42.0)
  }

  test("decodeBatchDatapoints") {
    val json = """{"tags":{"cluster":"bar"},"metrics":[{"tags":{"name":"foo"},"timestamp":12345,"value":42.0}]}"""
    val result = PublishPayloads.decodeBatchDatapoints(json)
    assertEquals(result.size, 1)
    assertEquals(result.head.tags, Map("cluster" -> "bar", "name" -> "foo"))
    assertEquals(result.head.timestamp, 12345L)
    assertEquals(result.head.value, 42.0)
  }
}
