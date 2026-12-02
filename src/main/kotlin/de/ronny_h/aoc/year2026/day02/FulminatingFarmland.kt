package de.ronny_h.aoc.year2026.day02

import de.ronny_h.aoc.AdventOfCode
import de.ronny_h.aoc.extensions.collections.MutableRingList.Companion.mutableRingListOf
import de.ronny_h.aoc.extensions.countUntil

fun main() = FulminatingFarmland().run(3880, 6391)

class FulminatingFarmland : AdventOfCode<Int>(2026, 2) {
    override fun part1(input: List<String>): Int = input.single().toList().runProgram()

    override fun part2(input: List<String>): Int {
        val program = input.single().toList()
        // put start color r to the end and sort the program descending by that order
        // -> leads to the next color always being the furthest away
        val colors = "oygbvr".toList()
        return program.sortedByDescending { colors.indexOf(it) }.runProgram()
    }

    private fun List<Char>.runProgram(): Int {
        val waypoints = mutableRingListOf("roygbv")
        return fold(0) { distance, instruction ->
            distance + countUntil { waypoints.next() == instruction }
        }
    }
}
