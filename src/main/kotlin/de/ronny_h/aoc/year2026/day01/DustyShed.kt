package de.ronny_h.aoc.year2026.day01

import de.ronny_h.aoc.AdventOfCode
import de.ronny_h.aoc.extensions.numbers.productOf

fun main() = DustyShed().run(114404778, 301848182)

class DustyShed : AdventOfCode<Long>(2026, 1) {
    override fun part1(input: List<String>): Long =
        parse(input).countGrouped().entries.sortedByDescending { it.value }.take(3).productOf { it.key }

    override fun part2(input: List<String>): Long =
        parse(input).countGrouped().entries.sortedBy { it.value }.take(3).productOf { it.key }

    private fun parse(input: List<String>) = input.map(String::toInt)

    private fun List<Int>.countGrouped() = groupingBy { it }.eachCount()
}
