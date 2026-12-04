package de.ronny_h.aoc.year2026.day04

import de.ronny_h.aoc.AdventOfCode

fun main() = PerilousPier().run(8135, 1782)

class PerilousPier : AdventOfCode<Int>(2026, 4) {
    override fun part1(input: List<String>): Int = input.sumOf(String::minNumberOfInstructions)

    override fun part2(input: List<String>): Int =
        input.joinToString("").minNumberOfInstructions()
}

fun String.minNumberOfInstructions(): Int {
    (1..length).forEach { patternLength ->
        var pattern = substring(0, patternLength)
        forEachIndexed { index, color ->
            val at = index % pattern.length
            if (pattern[at] == illegible) {
                pattern = pattern.replaceRange(at, at + 1, "$color")
            } else if (pattern[at] != color) {
                return@forEachIndexed
            }
        }
        if (pattern.matchesByRepeating(this)) return patternLength
    }
    return length
}

fun String.matchesByRepeating(barcode: String): Boolean {
    barcode.forEachIndexed { index, color ->
        val patternAt = this[index % length]
        if (color != patternAt && color != illegible) return false
    }
    return true
}

private const val illegible = '?'
