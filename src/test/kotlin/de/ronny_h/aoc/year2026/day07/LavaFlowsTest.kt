package de.ronny_h.aoc.year2026.day07

import de.infix.testBalloon.framework.core.testSuite
import de.ronny_h.aoc.extensions.asList
import de.ronny_h.aoc.extensions.grids.Coordinates
import de.ronny_h.aoc.testballoon.testSuite
import io.kotest.matchers.shouldBe

val LavaFlowsTest by testSuite {

    val shovelExample = """
        A is at 10606,13707
        B is +17,-161 from A
        C is -91,+60 from D
        E is at 10379,13888
        G is +0,-0 from H
        SHOVEL is between F and C
        F is at 9960,13817
        D is between E and B
    """.asList()

    test("part 1: the coordinates of the SHOVEL") {
        LavaFlows().part1(shovelExample) shouldBe "10185,13797"
    }

    test("find the SHOVEL with the implementation for part 2") {
        shovelExample.findTheLocationOf("SHOVEL") shouldBe "10185,13797"
    }

    testSuite(
        "parseLocationInstructions",
        listOf(
            "X is at 123,456" to Instruction.At("X", Coordinates(123, 456)),
            "Y is -2,+8 from X" to Instruction.RelativeTo("Y", "X", Coordinates(-2, 8)),
            "Z is between X and Y" to Instruction.Between("Z", "X", "Y"),
        )
    ) { [line, instruction] ->
        listOf(line).parseLocationInstructions() shouldBe listOf(instruction)
    }

    // A=0, X=C+1, C=(X+A)/2 -> C=(C+1+A)/2 -> 2C=C+1+A -> C=A+1=1
    //                    and X-1=(X+A)/2   -> 2X-2=X+A -> X=A+2=2
    val solvableRules = """
            A is at 0,0
            X is +1,+1 from C
            C is between X and A
        """.asList()

    test("part 2: the coordinates of the X") {
        LavaFlows().part2(solvableRules) shouldBe "2,2"
    }

    test("part 2: the coordinates of the X with unsolvable rules") {
        val input = solvableRules + listOf(
            "D is +1,+1 from E",
            "E is +1,+1 from D",
        )
        LavaFlows().part2(input) shouldBe "2,2"
    }

    testSuite(
        "removeAt",
        listOf(
            Triple(mapOf("a" to listOf(0, 1)), 0, mapOf("a" to listOf(1))),
            Triple(mapOf("a" to listOf(0, 1)), 1, mapOf("a" to listOf(0))),
            Triple(mapOf("a" to listOf(0, 1, 2)), 1, mapOf("a" to listOf(0, 2))),
        )
    ) { [map, index, result] ->
        map.removeAt("a", index) shouldBe result
    }
}
