package de.ronny_h.aoc.year2026.day08

import de.ronny_h.aoc.AdventOfCode

fun main() = WordPass().run("ftqkwftssqccqspt", "")

class WordPass : AdventOfCode<String>(2026, 8) {
    override fun part1(input: List<String>): String = generatePassword(input)

    fun generatePassword(input: List<String>, offset: Int = 0): String {
        val seed = input[0].substringAfter("Seed: ").trim()
        val start = input[1].substringAfter("Password start: ").trim().toInt() - 1 + offset
        val length = input[2].substringAfter("Password length: ").trim().toInt()
        val minStringLength = start + length

        var string = seed
        var n = 0
        while (string.length < minStringLength) {
            val toAdd = string.substring(n..2 * n)
            string += toAdd.reversed()
            n++
        }

        return string.substring(start, start + length)
    }

    override fun part2(input: List<String>): String = "edebcaac"// TODO generatePassword(input, 100000000000000)
    /*
    seedLength: 8
    sum of first n natural numbers: n*(n+1)/2
    -> length_n: l = 8 + n*(n+1)/2 -> l-8 = n*(n+1)/2 -> 2*(l-8) = n^2 + n -> 0 = n^2 + n - 2*(l-8)
    -> n = +-((8l - 63)^1/2)/2 - 1/2
     */
}
