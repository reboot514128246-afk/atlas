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

import com.netflix.atlas.core.model.Query
import munit.FunSuite

class TagsApiRequestSuite extends FunSuite {

  test("toDbRequest ListKeysRequest") {
    val req = TagsApi.Request(key = None, verbose = false)
    val dbReq = req.toDbRequest
    assert(dbReq.isInstanceOf[TagsApi.ListKeysRequest])
    assertEquals(dbReq.asInstanceOf[TagsApi.ListKeysRequest].q.query, Some(Query.True))
  }

  test("toDbRequest ListTagsRequest (verbose)") {
    val req = TagsApi.Request(key = None, verbose = true)
    val dbReq = req.toDbRequest
    assert(dbReq.isInstanceOf[TagsApi.ListTagsRequest])
    assertEquals(dbReq.asInstanceOf[TagsApi.ListTagsRequest].q.query, Some(Query.True))
  }

  test("toDbRequest ListValuesRequest (key present)") {
    val req = TagsApi.Request(key = Some("name"), verbose = false)
    val dbReq = req.toDbRequest
    assert(dbReq.isInstanceOf[TagsApi.ListValuesRequest])
    assertEquals(dbReq.asInstanceOf[TagsApi.ListValuesRequest].q.query, Some(Query.HasKey("name")))
  }

  test("toDbRequest ListTagsRequest (key present, verbose)") {
    val req = TagsApi.Request(key = Some("name"), verbose = true)
    val dbReq = req.toDbRequest
    assert(dbReq.isInstanceOf[TagsApi.ListTagsRequest])
    assertEquals(dbReq.asInstanceOf[TagsApi.ListTagsRequest].q.query, Some(Query.HasKey("name")))
  }

  test("toTagQuery with query string") {
    val req = TagsApi.Request(query = Some("name,cpu,:eq"), limit = 10)
    val tq = req.toTagQuery(Query.True)
    assertEquals(tq.query, Some(Query.And(Query.Equal("name", "cpu"), Query.True)))
    assertEquals(tq.limit, 10)
  }

  test("toTagQuery with offset") {
    val req = TagsApi.Request(offset = Some("name,cpu"), limit = 10)
    val tq = req.toTagQuery(Query.True)
    assertEquals(tq.offset, "name,cpu")
  }
}
