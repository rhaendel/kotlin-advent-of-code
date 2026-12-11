package de.ronny_h.aoc.year2026.day11

import de.infix.testBalloon.framework.core.testSuite
import de.ronny_h.aoc.extensions.asList
import de.ronny_h.aoc.testballoon.testSuite
import de.ronny_h.aoc.year2026.day11.WarehouseEmulator.Comparison.GREATER_THAN
import de.ronny_h.aoc.year2026.day11.WarehouseEmulator.Comparison.SMALLER_THAN
import de.ronny_h.aoc.year2026.day11.WarehouseEmulator.Condition
import de.ronny_h.aoc.year2026.day11.WarehouseEmulator.Instruction
import de.ronny_h.aoc.year2026.day11.WarehouseEmulator.Operation.MINUS
import de.ronny_h.aoc.year2026.day11.WarehouseEmulator.Operation.PLUS
import io.kotest.matchers.shouldBe

val SprawlingWarehouseTest by testSuite {

    val input = """
            acc = acc + 48 if acc < 460
            acc = 1538 - acc
            acc = 2109 - acc if acc > 1055
            acc = acc + 513
            acc = acc + -8 if acc > 1554
            acc = 3937 - acc
            acc = 4773 - acc if acc > 2385
            acc = acc + 1 if acc > 2380
            acc = 4765 - acc if acc < 2382
            acc = acc + -1 if acc < 2384
            acc = 4769 - acc if acc < 2385
            acc = acc + -359
        """.asList()

    test("part 1: the location ID for item number 2026") {
        SprawlingWarehouse().part1(input) shouldBe 3545
    }

    testSuite(
        "a program can be parsed",
        listOf(
            "acc = acc + 1" to Instruction(PLUS, 1),
            "acc = 1 - acc" to Instruction(MINUS, 1),
            "acc = acc + 1 if acc < 42" to Instruction(PLUS, 1, Condition(SMALLER_THAN, 42)),
            "acc = 1 - acc if acc > 42" to Instruction(MINUS, 1, Condition(GREATER_THAN, 42)),
        ),
    ) { [program, expected] ->
        WarehouseEmulator(emptyList()).parseProgram(listOf(program)) shouldBe listOf(expected)
    }

    testSuite(
        "a program can be run",
        listOf(
            Triple("acc = acc + 1", 100L, 101),
            Triple("acc = 1 - acc", 100L, -99),
            Triple("acc = acc + 1 if acc < 42", 40L, 41),
            Triple("acc = acc + 1 if acc < 42", 50L, 50),
            Triple("acc = 1 - acc if acc > 42", 50L, -49),
            Triple("acc = 1 - acc if acc > 42", 40L, 40),
        ),
    ) { [program, itemNumber, expected] ->
        WarehouseEmulator(listOf(program)).runFor(itemNumber) shouldBe expected
    }

    test("part 2: the number of location IDs producing item number 2026") {
        SprawlingWarehouse().part2(input) shouldBe 40
    }
}
