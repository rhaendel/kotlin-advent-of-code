package de.ronny_h.aoc.year2026.day06

import de.ronny_h.aoc.AdventOfCode
import de.ronny_h.aoc.extensions.grids.Coordinates
import de.ronny_h.aoc.year2026.day06.GridOfLights.Condition

fun main() = ObscuredAirfield().run("1298", "44,57")

class ObscuredAirfield : AdventOfCode<String>(2026, 6) {
    override fun part1(input: List<String>): String = GridOfLights(input).lightInTheMiddle()

    override fun part2(input: List<String>): String = GridOfLights(input).coordinatesOfIdWhenRotatedRight(
        2026, listOf(
            Condition(1, Coordinates(47, 30)),
            Condition(2, Coordinates(29, 59)),
            Condition(3, Coordinates(56, 35)),
        )
    )
}

class GridOfLights(input: List<String>) {
    private val neighbors = mutableMapOf<Int, List<Int>>()
    private val grid = mutableMapOf<Coordinates, Int>()
    private val assignedLights = mutableSetOf<Int>()
    private var gridSize: Int = 0

    private operator fun set(x: Int, y: Int, value: Int) {
        grid[Coordinates(x, y)] = value
        assignedLights.add(value)
    }

    init {
        input.forEach { line ->
            val (from, to) = line.split("-")
            val fromId = from.toInt()
            val directNeighbours = to.split(',').map(String::toInt)
            // connections are provided undirected -> we have to collect both directions
            neighbors.compute(fromId) { _, currentNeighbours ->
                if (currentNeighbours == null) directNeighbours else (currentNeighbours + directNeighbours)
            }
            directNeighbours.forEach {
                neighbors.compute(it) { _, currentNeighbours ->
                    if (currentNeighbours == null) listOf(fromId) else (currentNeighbours + fromId)
                }
            }
        }
    }

    fun lightInTheMiddle(): String {
        puzzleOutTheGridOfLights()
        return grid.get(gridSize / 2, gridSize / 2).toString()
    }

    data class Condition(val id: Int, val at: Coordinates)
    data class Translation(val dx: Int, val dy: Int)

    fun coordinatesOfIdWhenRotatedRight(id: Int, conditions: List<Condition>): String {
        puzzleOutTheGridOfLights()
        val alignedGrid = rotateAndFlipAccordingTo(conditions)
        val translation = alignedGrid.calculateTranslation(conditions)
        val coordinates = alignedGrid.entries.single { it.value == id }.key.translateBy(translation)
        return "${coordinates.x},${coordinates.y}"
    }

    private fun rotateAndFlipAccordingTo(conditions: List<Condition>): Map<Coordinates, Int> {
        listOf({ grid }, { grid.flip() }).forEach {
            var alignedGrid = it()
            if (alignedGrid.isOrientedRight(conditions)) return alignedGrid
            repeat(3) {
                alignedGrid = alignedGrid.rotate()
                if (alignedGrid.isOrientedRight(conditions)) return alignedGrid
            }
        }
        error("unable to find the right orientation")
    }

    private fun Map<Coordinates, Int>.isOrientedRight(conditions: List<Condition>): Boolean {
        // the grid is rotated right if the order of the x and y values are the same
        val idsByConditionX = conditions.sortedBy { it.at.x }.map { it.id }
        val idsByConditionY = conditions.sortedBy { it.at.y }.map { it.id }

        val idsByFoundX = conditions.sortedBy { find(it.id).x }.map { it.id }
        val idsByFoundY = conditions.sortedBy { find(it.id).y }.map { it.id }

        return idsByConditionX == idsByFoundX && idsByConditionY == idsByFoundY
    }

    private fun Map<Coordinates, Int>.get(x: Int, y: Int) = getValue(Coordinates(x, y))
    private fun Map<Coordinates, Int>.find(id: Int): Coordinates = entries.single { it.value == id }.key

    private fun Map<Coordinates, Int>.calculateTranslation(conditions: List<Condition>): Translation {
        // a + c = r -> a = r - c
        val a = find(conditions[0].id) - conditions[0].at

        check(a + conditions[1].at == find(conditions[1].id))
        check(a + conditions[2].at == find(conditions[2].id))
        return Translation(a.x, a.y)
    }

    private fun Coordinates.translateBy(t: Translation) = Coordinates(x - t.dx, y - t.dy)

    private fun Map<Coordinates, Int>.rotate() = transform { x, y -> Coordinates(gridSize - 1 - y, x) }
    private fun Map<Coordinates, Int>.flip() = transform { x, y -> Coordinates(gridSize - 1 - x, y) }

    private fun Map<Coordinates, Int>.transform(transformer: (x: Int, y: Int) -> Coordinates) = buildMap {
        for (x in 0..<gridSize) {
            for (y in 0..<gridSize) {
                this[transformer(x, y)] = this@transform.get(x, y)
            }
        }
    }

    private fun puzzleOutTheGridOfLights() {
        walkAlongOneEdge()
        gridSize = grid.size
        fillTheRemainingRows()
    }

    private fun walkAlongOneEdge() {
        // start with any corner (a light with only 2 neighbors)
        val corner = neighbors.firstNotNullOf { entry ->
            if (entry.value.size == 2) entry else null
        }

        // the first row: follow the edge (neighbors with only 3 neighbors) until the next corner
        val x = 0
        var y = 0
        this[x, y] = corner.key
        var prev = corner.key
        var directNeighbors = corner.value
        do {
            y++
            val edgeLight = directNeighbors.first { neighbors.getValue(it).size < 4 }
            this[x, y] = edgeLight
            directNeighbors = neighbors.getValue(edgeLight) - prev
            prev = edgeLight
        } while (directNeighbors.size == 2)
    }

    private fun fillTheRemainingRows() {
        // the remaining rows: follow the lights with already known neighbors
        for (x in 1..<gridSize) {
            for (y in 0..<gridSize - 1) {
                val currentNeighbor = grid.get(x - 1, y)
                val nextNeighbor = grid.get(x - 1, y + 1)
                val currentNeighbors = neighbors.getValue(currentNeighbor) - assignedLights
                val nextNeighbors = neighbors.getValue(nextNeighbor) - assignedLights
                val nextNeighborsNeighbors = nextNeighbors.flatMap { neighbors.getValue(it) }.toSet() - assignedLights
                this[x, y] = currentNeighbors.first { it in nextNeighborsNeighbors }
            }
            // the last y has no nextNeighbor, in the last row it's a corner
            val lastNeighborCount = if (x < gridSize - 1) 3 else 2
            val currentNeighbor = grid.get(x - 1, gridSize - 1)
            val currentNeighbors = neighbors.getValue(currentNeighbor) - assignedLights
            this[x, gridSize - 1] = currentNeighbors.first { neighbors.getValue(it).size == lastNeighborCount }
        }
    }
}
