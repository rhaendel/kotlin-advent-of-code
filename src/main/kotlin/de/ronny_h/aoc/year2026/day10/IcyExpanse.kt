package de.ronny_h.aoc.year2026.day10

import de.ronny_h.aoc.AdventOfCode
import de.ronny_h.aoc.extensions.collections.split
import de.ronny_h.aoc.extensions.grids.SimpleCharGrid

fun main() = IcyExpanse().run(60345040896, 0)

class IcyExpanse : AdventOfCode<Long>(2026, 10) {
    override fun part1(input: List<String>): Long = input
        .split()
        .map(::Map)
        .fold(1) { product, map -> product * map.findShortestPathsToShelters() }

    override fun part2(input: List<String>): Long {
        return 0
    }
}

class Map(input: List<String>) : SimpleCharGrid(input, CHRYSTAL) {

    private val robots = findAll(ROBOT)
    private val shelters = findAll(SHELTER)

    fun findShortestPathsToShelters() = robots.sumOf {
        shortestPaths(it, shelters, stopAfterMinimalPathsAreFound = true).first().distance
    }

    companion object {
        private const val CHRYSTAL = '#'
        private const val ROBOT = '@'
        private const val SHELTER = 'S'
    }
}
