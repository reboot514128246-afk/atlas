package com.netflix.atlas.core.db

import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.Future
import scala.concurrent.Await
import scala.concurrent.duration.*

object BlockStoreConcurrencyDemonstration {
  def main(args: Array[String]): Unit = {
    val step = 60000L
    val blockSize = 60
    val numBlocks = 10

    val store = new MemoryBlockStore(step, blockSize, numBlocks)

    val numThreads = 50
    println(s"Starting $numThreads concurrent updates to trigger block creation race...")

    val updates = (1 to numThreads).map { i =>
      val timestamp = (i + 1) * step * blockSize + step
      Future {
        store.update(timestamp, 1.0)
      }
    }

    try {
      Await.result(Future.sequence(updates), 10.seconds)
      println("Concurrent updates completed without exception (unexpectedly).")
    } catch {
      case e: Exception =>
        println(s"CAUGHT EXPECTED EXCEPTION: ${e.getClass.getName}: ${e.getMessage}")
        e.printStackTrace()
    }
  }
}
