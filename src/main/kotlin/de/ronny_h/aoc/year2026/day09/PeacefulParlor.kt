package de.ronny_h.aoc.year2026.day09

import de.ronny_h.aoc.AdventOfCode
import de.ronny_h.aoc.extensions.grids.Coordinates
import de.ronny_h.aoc.extensions.grids.Direction.*
import de.ronny_h.aoc.extensions.grids.SimpleCharGrid

fun main() = PeacefulParlor().run(7906983895, 0)

class PeacefulParlor : AdventOfCode<Long>(2026, 9) {
    override fun part1(input: List<String>): Long = Mainboard(input).deduceShapeOfTraces().calculatePrintDuration()

    override fun part2(input: List<String>): Long {
        return 0
    }
}

class Mainboard(input: List<String>) : SimpleCharGrid(input, OBSTRUCTION) {

    fun deduceShapeOfTraces(): Mainboard {
        var changed: Boolean
        do {
            changed = false
            forEachCoordinates { pos, tile ->
                if (tile == DAMAGED) {
                    when {
                        pos.belowToRightFits() -> {
                            this[pos] = BELOW_TO_RIGHT
                            changed = true
                        }

                        pos.belowToLeftFits() -> {
                            this[pos] = BELOW_TO_LEFT
                            changed = true
                        }

                        pos.aboveToRightFits() -> {
                            this[pos] = ABOVE_TO_RIGHT
                            changed = true
                        }

                        pos.aboveToLeftFits() -> {
                            this[pos] = ABOVE_TO_LEFT
                            changed = true
                        }

                        pos.horizontalFits() -> {
                            this[pos] = HORIZONTAL
                            changed = true
                        }

                        pos.verticalFits() -> {
                            this[pos] = VERTICAL
                            changed = true
                        }
                    }
                }
            }.last()
        } while (changed)
        return this
    }

    fun calculatePrintDuration(): Long {
        var sum = 0L
        forEachElement { x, y, tile ->
            sum += printDuration.getOrDefault(tile, 0) * (1 + y + 1000 * x)
        }.last()
        return sum
    }

    private fun Coordinates.belowToRightFits(): Boolean =
        (this@Mainboard[this + NORTH] in blockingNorth && this@Mainboard[this + WEST] in blockingWest &&
                this@Mainboard[this + EAST] in potentiallyConnectingEast && this@Mainboard[this + SOUTH] in potentiallyConnectingSouth) ||
                (this@Mainboard[this + EAST] in connectingEast && this@Mainboard[this + SOUTH] in connectingSouth)

    private fun Coordinates.belowToLeftFits(): Boolean =
        (this@Mainboard[this + NORTH] in blockingNorth && this@Mainboard[this + EAST] in blockingEast &&
                this@Mainboard[this + SOUTH] in potentiallyConnectingSouth && this@Mainboard[this + WEST] in potentiallyConnectingWest) ||
                (this@Mainboard[this + SOUTH] in connectingSouth && this@Mainboard[this + WEST] in connectingWest)

    private fun Coordinates.aboveToRightFits(): Boolean =
        (this@Mainboard[this + WEST] in blockingWest && this@Mainboard[this + SOUTH] in blockingSouth &&
                this@Mainboard[this + NORTH] in potentiallyConnectingNorth && this@Mainboard[this + EAST] in potentiallyConnectingEast) ||
                (this@Mainboard[this + NORTH] in connectingNorth && this@Mainboard[this + EAST] in connectingEast)

    private fun Coordinates.aboveToLeftFits(): Boolean =
        (this@Mainboard[this + EAST] in blockingEast && this@Mainboard[this + SOUTH] in blockingSouth &&
                this@Mainboard[this + NORTH] in potentiallyConnectingNorth && this@Mainboard[this + WEST] in potentiallyConnectingWest) ||
                (this@Mainboard[this + NORTH] in connectingNorth && this@Mainboard[this + WEST] in connectingWest)

    private fun Coordinates.horizontalFits(): Boolean =
        (this@Mainboard[this + NORTH] in blockingNorth && this@Mainboard[this + SOUTH] in blockingSouth &&
                this@Mainboard[this + EAST] in potentiallyConnectingEast && this@Mainboard[this + WEST] in potentiallyConnectingWest) ||
                (this@Mainboard[this + EAST] in connectingEast && this@Mainboard[this + WEST] in connectingWest)

    private fun Coordinates.verticalFits(): Boolean =
        (this@Mainboard[this + EAST] in blockingEast && this@Mainboard[this + WEST] in blockingWest &&
                this@Mainboard[this + NORTH] in potentiallyConnectingNorth && this@Mainboard[this + SOUTH] in potentiallyConnectingSouth) ||
                (this@Mainboard[this + NORTH] in connectingNorth && this@Mainboard[this + SOUTH] in connectingSouth)

    private val blockingNorth = listOf(OBSTRUCTION, HORIZONTAL, ABOVE_TO_LEFT, ABOVE_TO_RIGHT)
    private val blockingSouth = listOf(OBSTRUCTION, HORIZONTAL, BELOW_TO_LEFT, BELOW_TO_RIGHT)
    private val blockingWest = listOf(OBSTRUCTION, VERTICAL, ABOVE_TO_LEFT, BELOW_TO_LEFT)
    private val blockingEast = listOf(OBSTRUCTION, VERTICAL, ABOVE_TO_RIGHT, BELOW_TO_RIGHT)
    private val connectingEast = listOf(HORIZONTAL, BELOW_TO_LEFT, ABOVE_TO_LEFT)
    private val connectingWest = listOf(HORIZONTAL, BELOW_TO_RIGHT, ABOVE_TO_RIGHT)
    private val connectingSouth = listOf(VERTICAL, ABOVE_TO_LEFT, ABOVE_TO_RIGHT)
    private val connectingNorth = listOf(VERTICAL, BELOW_TO_LEFT, BELOW_TO_RIGHT)

    private val potentiallyConnectingEast = listOf(HORIZONTAL, BELOW_TO_LEFT, ABOVE_TO_LEFT) + DAMAGED
    private val potentiallyConnectingWest = listOf(HORIZONTAL, BELOW_TO_RIGHT, ABOVE_TO_RIGHT) + DAMAGED
    private val potentiallyConnectingSouth = listOf(VERTICAL, ABOVE_TO_LEFT, ABOVE_TO_RIGHT) + DAMAGED
    private val potentiallyConnectingNorth = listOf(VERTICAL, BELOW_TO_LEFT, BELOW_TO_RIGHT) + DAMAGED

    companion object {
        private const val OBSTRUCTION = '#'
        private const val DAMAGED = '.'
        private const val VERTICAL = '|'
        private const val HORIZONTAL = '-'
        private const val BELOW_TO_RIGHT = 'F'
        private const val BELOW_TO_LEFT = '7'
        private const val ABOVE_TO_RIGHT = 'L'
        private const val ABOVE_TO_LEFT = 'J'

        private val printDuration = mapOf(
            VERTICAL to 2,
            HORIZONTAL to 3,
            BELOW_TO_RIGHT to 5,
            BELOW_TO_LEFT to 7,
            ABOVE_TO_RIGHT to 11,
            ABOVE_TO_LEFT to 13,
        )
    }
}
