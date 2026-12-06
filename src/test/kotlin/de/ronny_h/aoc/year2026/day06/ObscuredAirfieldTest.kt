package de.ronny_h.aoc.year2026.day06

import de.infix.testBalloon.framework.core.testSuite
import de.ronny_h.aoc.extensions.asList
import de.ronny_h.aoc.extensions.grids.Coordinates
import de.ronny_h.aoc.year2026.day06.GridOfLights.Condition
import io.kotest.matchers.shouldBe

val ObscuredAirfieldTest by testSuite {

    val input = """
        7-8
        6-9,8
        1-4,6
        5-7,6,2
        9-2,4
        3-1
        8-3
    """.asList()

    test("part 1: the ID of the light which is exactly in the middle of the grid") {
        ObscuredAirfield().part1(input) shouldBe "6"
    }

    test("part 2: the coordinates of the light with ID 7") {
        GridOfLights(input).coordinatesOfIdWhenRotatedRight(
            7, listOf(
                Condition(1, Coordinates(11, 20)),
                Condition(2, Coordinates(10, 22)),
                Condition(3, Coordinates(12, 20)),
            )
        ) shouldBe "12,22"
    }
}
