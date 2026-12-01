package de.ronny_h.aoc.year2015.day17

import de.ronny_h.aoc.AdventOfCode
import de.ronny_h.aoc.extensions.allSublistsOf
import de.ronny_h.aoc.extensions.numbers.integers

fun main() = NoSuchThingAsTooMuch().run(654, 57)

class NoSuchThingAsTooMuch : AdventOfCode<Int>(2015, 17) {
    override fun part1(input: List<String>): Int =
        differentCombinationsToStore(input.integers, 150)

    override fun part2(input: List<String>): Int =
        differentWaysToStoreWithMinimalNumberOfContainers(input.integers, 150)
}

fun differentCombinationsToStore(containers: List<Int>, capacity: Int): Int =
    allSublistsOf(containers).count { it.sum() == capacity }

fun differentWaysToStoreWithMinimalNumberOfContainers(containers: List<Int>, capacity: Int): Int {
    var minimalNumberOfContainers = containers.size
    var count = 0
    allSublistsOf(containers).forEach {
        if (it.sum() == capacity) {
            if (it.size < minimalNumberOfContainers) {
                minimalNumberOfContainers = it.size
                count = 1
            } else if (it.size == minimalNumberOfContainers) {
                count++
            }
        }
    }
    return count
}
