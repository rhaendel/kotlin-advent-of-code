package de.ronny_h.aoc.year2026.day03

import de.ronny_h.aoc.AdventOfCode
import de.ronny_h.aoc.extensions.grids.Coordinates
import de.ronny_h.aoc.extensions.grids.Grid
import de.ronny_h.aoc.extensions.grids.MapGridBackend
import kotlin.math.min

fun main() = FoggyForest().run(343, 1413)

class FoggyForest : AdventOfCode<Int>(2026, 3) {
    override fun part1(input: List<String>): Int = Wood(input).countGridAlignedSquares()

    override fun part2(input: List<String>): Int = Wood(input).countRotatedSquares()
}

class Wood(input: List<String>) : Grid<Char>(0, 0, SOIL, grid = MapGridBackend(SOIL)) {

    init {
        input.forEachIndexed { y, line ->
            line.forEachIndexed { x, char ->
                if (char == TREE) grid[x, y] = char
            }
        }
    }

    fun countGridAlignedSquares(): Int = grid.entries.sumOf { it.first.countGridAlignedSquares() }

    fun countRotatedSquares(): Int = grid.entries.sumOf { it.first.countRotatedSquares() }

    private fun Coordinates.countGridAlignedSquares(): Int =
        (1..min(width - x, height - y)).count { length ->
            isTopOfRotatedSquareOfSize(length, 0)
        }

    private fun Coordinates.isTopOfRotatedSquareOfSize(length: Int, rotation: Int) =
        get(x + length - rotation, y + rotation) == TREE &&
                get(x - rotation, y + length - rotation) == TREE &&
                get(x + length - (2 * rotation), y + length) == TREE

    private fun Coordinates.countRotatedSquares(): Int =
        (1..min(width, height - y)).sumOf { length ->
            (0..<length).count { rotation ->
                isTopOfRotatedSquareOfSize(length, rotation)
            }
        }

    companion object {
        const val TREE = '#'
        const val SOIL = '.'
    }

    override fun Char.toElementType(): Char = this
}
