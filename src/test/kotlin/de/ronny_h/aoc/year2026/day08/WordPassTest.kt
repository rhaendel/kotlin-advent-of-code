package de.ronny_h.aoc.year2026.day08

import de.infix.testBalloon.framework.core.testSuite
import de.ronny_h.aoc.extensions.asList
import io.kotest.matchers.shouldBe

val WordPassTest by testSuite {

    val input = """
            Seed: abcde
            Password start: 60
            Password length: 8
        """.asList()
    test("part 1") {
        WordPass().part1(input) shouldBe "dceacbed"
    }

    test("part 2") {
        WordPass().part2(input) shouldBe "edebcaac"
    }
}
