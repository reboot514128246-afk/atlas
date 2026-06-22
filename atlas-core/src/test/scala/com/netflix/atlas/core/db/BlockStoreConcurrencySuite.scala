package com.netflix.atlas.core.db

import munit.FunSuite
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.Future
import scala.concurrent.Await
import scala.concurrent.duration.*

class BlockStoreConcurrencySuite extends FunSuite {
  test("MemoryBlockStore concurrency - block creation race") {
    val step = 60000L
    val blockSize = 60
    val numBlocks = 10

    val store = new MemoryBlockStore(step, blockSize, numBlocks)

    val numThreads = 50
    val updates = (1 to numThreads).map { i =>
      val timestamp = (i + 1) * step * blockSize + step
      Future {
        store.update(timestamp, 1.0)
      }
    }

    // This should no longer throw ArrayIndexOutOfBoundsException
    Await.result(Future.sequence(updates), 30.seconds)

    val blockCount = store.blocks.count(_ != null)
    println(s"Block count: $blockCount")
  }
}
