package de.ronny_h.aoc.year2026.day05

import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

val RhythmicFactoryTest by testSuite {

    val input = listOf("[9] [*9] [/2] [1->9] [oct] [bksp]")

    test("part 1: the sum of every number reachable in at most three button presses") {
        RhythmicFactory().part1(input) shouldBe 4268
    }

    test("part 2: the sum of every number reachable in any number of button presses") {
        RhythmicFactory().part2(input) shouldBe 35332647
    }
}
