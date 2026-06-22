package com.netflix.atlas.webapi

import munit.FunSuite
import com.netflix.atlas.core.util.SortedTagMap

class PublishPayloadsLimitSuite extends FunSuite {
  test("decodeCompactBatch limit enforcement") {
    val numTags = 1000 // More than max-permitted-tags (30)
    val tagsList = (0 until numTags).flatMap(i => Seq(s"key$i", s"value$i")).toList
    val tagsArray = tagsList.toArray

    // ItemId must be 40 hex characters
    val id = "0" * 40

    val payload = PublishPayloads.encodeCompactBatch(
        List(com.netflix.atlas.core.model.DatapointTuple(
            com.netflix.atlas.core.model.ItemId(id),
            SortedTagMap(tagsArray),
            123456789L,
            1.0
        ))
    )

    intercept[IllegalArgumentException] {
      PublishPayloads.decodeCompactBatch(payload)
    }
  }
}
