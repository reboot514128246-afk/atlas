package com.netflix.atlas.core.model

import munit.FunSuite

class QueryInterruptionSuite extends FunSuite {
  test("regex interruption") {
    val regex = ("a?" * 30) + ("a" * 30)
    val input = "a" * 30
    val q = Query.Regex("name", regex)

    val t = new Thread(new Runnable {
      override def run(): Unit = {
        q.matches(Map("name" -> input))
      }
    })

    t.start()
    Thread.sleep(500)
    t.interrupt()
    t.join(5000)
    assert(!t.isAlive, "Thread should have stopped after interruption")
  }
}
