package de.ronny_h.aoc.year2026.day02

import de.infix.testBalloon.framework.core.testSuite
import de.ronny_h.aoc.testballoon.testSuite
import io.kotest.matchers.shouldBe

val FulminatingFarmlandTest by testSuite {

    testSuite(
        "part 1: The distance the program would cause the robot to travel",
        listOf(
            "obbvb" to 16,
            "roygbv" to 11,
            "vbgyor" to 30,
            "vvvvvv" to 35,
        )
    ) { (program, distance) ->
        FulminatingFarmland().part1(listOf(program)) shouldBe distance
    }

    testSuite(
        "part 2: The maximum distance the rearranged program would cause the robot to travel",
        listOf(
            "rybryb" to 32,
            "vrvbvg" to 33,
            "groovyyoyo" to 55,
            "roygbvroygbvroygbv" to 103,
        )
    ) { (program, distance) ->
        FulminatingFarmland().part2(listOf(program)) shouldBe distance
    }
}
