package de.ronny_h.aoc.year2026.day07

import de.ronny_h.aoc.AdventOfCode
import de.ronny_h.aoc.extensions.grids.Coordinates
import de.ronny_h.aoc.extensions.grids.times
import de.ronny_h.aoc.year2026.day07.Instruction.*

fun main() = LavaFlows().run("11063,10112", "")

class LavaFlows : AdventOfCode<String>(2026, 7) {
    override fun part1(input: List<String>): String = find("SHOVEL", input)

    override fun part2(input: List<String>): String = find("X", input, true)

    private fun find(name: String, input: List<String>, includeInverseSearch: Boolean = false): String {
        val (known, unknown) = input.parseLocationInstructions().partition { it is At }
        val knownLocations = known.associate {
            it as At
            it.name to it.location
        }.toMutableMap()
        val unknownLocations = unknown.associate { it.name to mutableListOf(it) }.toMutableMap()

        if (includeInverseSearch) {
            // TODO build equations and use a library (z3-turnkey) to solve them
            unknown.forEach { instruction ->
                when (instruction) {
                    is RelativeTo -> unknownLocations.computeIfAbsent(instruction.other) { mutableListOf() }
                        .add(
                            RelativeTo(
                                name = instruction.other,
                                other = instruction.name,
                                offset = -instruction.offset,
                            )
                        )

                    is Between -> {
                        // a between b and c ->     a.loc = (b.loc + c.loc) / 2
                        //                   -> 2 * a.loc = b.loc + c.loc
                        //                   ->     b.loc = 2 * a.loc - c.loc  (I)
                        //                   and    c.loc = 2 * a.loc - b.loc
                        unknownLocations.computeIfAbsent(instruction.first) { mutableListOf() }
                            .add(
                                Beside(
                                    instruction.first,
                                    instruction.name,
                                    instruction.second
                                )
                            )
                        unknownLocations.computeIfAbsent(instruction.second) { mutableListOf() }
                            .add(
                                Beside(
                                    instruction.second,
                                    instruction.name,
                                    instruction.first
                                )
                            )
                    }

                    is At -> error("unknown should not contain 'At' $instruction")
                    is Beside -> error("unknown should not contain 'Besides' $instruction")
                }
            }
        }

        val (x, y) = findLocationOf(name, knownLocations, unknownLocations)!!
        return "$x,$y"
    }
}

sealed interface Instruction {
    val name: String

    data class At(override val name: String, val location: Coordinates) : Instruction {
        companion object {
            val pattern = " is at ".toPattern()
        }
    }

    data class RelativeTo(override val name: String, val other: String, val offset: Coordinates) : Instruction {
        companion object {
            val pattern = " is | from ".toPattern()
        }
    }

    data class Between(override val name: String, val first: String, val second: String) : Instruction {
        companion object {
            val pattern = " is between | and ".toPattern()
        }
    }

    data class Beside(override val name: String, val first: String, val second: String) : Instruction
}

fun List<String>.parseLocationInstructions(): List<Instruction> =
    mapNotNull { line ->
        when {
            line.contains(" at ") -> {
                val (name, coord) = line.split(At.pattern)
                val coordinates = coord.split(",").map(String::toInt)
                At(name, Coordinates(coordinates[0], coordinates[1]))
            }

            line.contains(" from ") -> {
                val (name, off, other) = line.split(RelativeTo.pattern)
                val offset = off.split(",").map(String::toInt)
                RelativeTo(name, other, Coordinates(offset[0], offset[1]))
            }

            line.contains(" is between ") -> {
                val (name, first, second) = line.split(Between.pattern)
                Between(name, first, second)
            }

            else -> null
        }
    }

fun findLocationOf(
    name: String,
    knownLocations: MutableMap<String, Coordinates>,
    unknownLocations: Map<String, List<Instruction>>,
    level: Int = 0,
): Coordinates? {
    knownLocations[name]?.let { return it }

    val options = unknownLocations[name] ?: return null
    for ((i, instruction) in options.withIndex()) {
        val remainingUnknowns = unknownLocations.removeAt(name, i)
        when (instruction) {
            is RelativeTo -> {
                println("searching for $name relative to ${instruction.other}", level)
                val other = findLocationOf(instruction.other, knownLocations, remainingUnknowns, level + 1)
                    .also { println(it, level) }
                    ?: continue
                val location = other + instruction.offset
                knownLocations[instruction.name] = location
                return location
            }

            is Between -> {
                println("searching for $name between ${instruction.first} and ${instruction.second}", level)
                val first = findLocationOf(instruction.first, knownLocations, remainingUnknowns, level + 1)
                    .also { println(it, level) }
                    ?: continue
                val second = findLocationOf(instruction.second, knownLocations, remainingUnknowns, level + 1)
                    .also { println(it, level) }
                    ?: continue
                val location = (first + second) / 2
                knownLocations[instruction.name] = location
                return location
            }

            is Beside -> {
                println("searching for $name beside ${instruction.first} and ${instruction.second}", level)
                val first = findLocationOf(instruction.first, knownLocations, remainingUnknowns, level + 1)
                    .also { println(it, level) }
                    ?: continue
                val second = findLocationOf(instruction.second, knownLocations, remainingUnknowns, level + 1)
                    .also { println(it, level) }
                    ?: continue
                val location = 2 * first - second  // see (I)
                knownLocations[instruction.name] = location
                return location
            }

            is At -> error("instructions should not contain 'At' $instruction")
        }
    }
    return null
}

fun <T> Map<String, List<T>>.removeAt(name: String, index: Int): Map<String, List<T>> {
    get(name)?.let { list ->
        val map = if (list.size == 1) {
            this - name
        } else {
            this - name + (name to list.dropLast(list.size - index) + list.drop(index + 1))
        }
        return map
    }
    return this
}

private fun <T> repeatIfNull(block: () -> T?): T? {
    repeat(2) {
        block()?.let { return it }
    }
    return null
}

private fun String.indent(level: Int) = " ".repeat(level) + this

private fun println(message: Any?, level: Int) {
    println(message.toString().indent(level))
}
