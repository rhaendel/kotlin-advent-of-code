package de.ronny_h.aoc.extensions

import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

val CountingTest by testSuite {
    test("A predicate returning true immediately is invoked once") {
        countUntil { true } shouldBe 1
    }

    test("A counting predicate is invoked the right number of times") {
        var count = 0
        countUntil { ++count == 10 } shouldBe 10
    }
}
