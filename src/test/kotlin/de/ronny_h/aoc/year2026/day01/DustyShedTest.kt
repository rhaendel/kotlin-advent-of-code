package de.ronny_h.aoc.year2026.day01

import de.infix.testBalloon.framework.core.testSuite
import io.kotest.matchers.shouldBe

val DustyShedTest by testSuite {

    val input = listOf(
        "57",
        "57",
        "55",
        "57",
        "76",
        "78",
        "57",
        "45",
        "43",
        "78",
        "43",
        "76",
        "43",
        "78",
        "57",
        "45",
        "57",
        "76",
        "43",
        "43",
        "76",
    )

    test("part 1: product of the three most common IDs") {
        DustyShed().part1(input) shouldBe 186276
    }

    test("part 2: product of the three least common IDs") {
        DustyShed().part2(input) shouldBe 193050
    }
}
