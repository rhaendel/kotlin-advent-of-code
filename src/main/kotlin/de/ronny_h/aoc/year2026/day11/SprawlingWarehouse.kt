package de.ronny_h.aoc.year2026.day11

import de.ronny_h.aoc.AdventOfCode
import de.ronny_h.aoc.year2026.day11.WarehouseEmulator.Comparison.GREATER_THAN
import de.ronny_h.aoc.year2026.day11.WarehouseEmulator.Comparison.SMALLER_THAN
import de.ronny_h.aoc.year2026.day11.WarehouseEmulator.Operation.MINUS
import de.ronny_h.aoc.year2026.day11.WarehouseEmulator.Operation.PLUS
import kotlin.math.abs

fun main() = SprawlingWarehouse().run(6106578, 0)

class SprawlingWarehouse : AdventOfCode<Long>(2026, 11) {
    override fun part1(input: List<String>): Long = WarehouseEmulator(input).runFor(2026)

    override fun part2(input: List<String>): Long = WarehouseEmulator(input).numberOfLocationIdsProducing(2026)
}

class WarehouseEmulator(input: List<String>) {
    private var acc = 0L

    private val program = parseProgram(input)

    fun runFor(itemNumber: Long): Long {
        acc = itemNumber
        program.forEach { (val op, val value, val condition) ->
            if (condition.appliesTo(acc)) {
                when (op) {
                    PLUS -> acc += value
                    MINUS -> acc = value - acc
                }
            }
        }
        return acc
    }

    fun numberOfLocationIdsProducing(itemNumber: Long): Long {
        // since the program always adds or subtracts, we have an upper bound
        val upperBound = itemNumber + program.sumOf { inst ->
            abs(inst.value)
        }
        println("upper bound: $upperBound")

        var count = 0L
        // assuming positive location IDs
        (0..upperBound).forEach { locationId ->
            if (runFor(locationId) == itemNumber) count++
            if (locationId % 1_000_000L == 0L) println("$locationId: $count")
        }

        // In the output for my puzzle input we see that for 1_000_000 locationId increase the number of matching
        // itemNumbers increases by the same amount. It is: `count = locationId - 7_000_000 + 893423`
        // - upper bound is quite large: 295_418_704_808_531
        // - in the range of `upperBound / 10` count is still increasing
        // -> no chance to try them all out -> need to analyze the puzzle input
        // - if we knew the exact maximum, we could calculate the rest

        return count
    }

    fun parseProgram(input: List<String>) = input.map { line ->
        if (line.startsWith("acc = acc + ")) {
            val value = line.substringAfter("acc = acc + ").substringBefore(' ').toLong()
            Instruction(PLUS, value, line.parseCondition())
        } else {
            check(line.contains(" - acc"))
            val value = line.substringAfter("acc = ").substringBefore(' ').toLong()
            Instruction(MINUS, value, line.parseCondition())
        }
    }

    private fun String.parseCondition(): Condition? = if (contains("if")) {
        val [comp, value] = substringAfter(" if acc ").split(" ")
        Condition(
            comp = if (comp == "<") SMALLER_THAN else GREATER_THAN,
            value = value.toLong(),
        )
    } else null

    data class Instruction(val op: Operation, val value: Long, val condition: Condition? = null)
    data class Condition(val comp: Comparison, val value: Long)

    private fun Condition?.appliesTo(acc: Long): Boolean = this?.comp?.let {
        when (comp) {
            SMALLER_THAN -> acc < value
            GREATER_THAN -> acc > value
        }
    } ?: true

    enum class Operation {
        PLUS, MINUS
    }

    enum class Comparison {
        SMALLER_THAN, GREATER_THAN
    }
}
