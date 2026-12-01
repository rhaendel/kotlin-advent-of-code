package de.ronny_h.aoc.year2026.day01

import de.ronny_h.aoc.AdventOfCode
import kotlin.collections.Map.Entry

fun main() = DustyShed().run(114404778, 301848182)

class DustyShed : AdventOfCode<Int>(2026, 1) {
    override fun part1(input: List<String>): Int =
        parse(input).countUnique().entries.sortedByDescending { it.value }.take(3).productOf { it.key }

    override fun part2(input: List<String>): Int =
        parse(input).countUnique().entries.sortedBy { it.value }.take(3).productOf { it.key }

    private fun parse(input: List<String>) = input.map(String::toInt)

    private fun List<Int>.countUnique() = fold(emptyMap<Int, Int>()) { acc, id ->
        acc + (id to acc.getOrDefault(id, 0) + 1)
    }

    private fun List<Entry<Int, Int>>.productOf(value: (Entry<Int, Int>) -> Int) =
        fold(1) { acc, entry -> acc * value(entry) }
}
