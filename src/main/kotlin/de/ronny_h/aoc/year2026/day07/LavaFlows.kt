package de.ronny_h.aoc.year2026.day07

import com.microsoft.z3.*
import de.ronny_h.aoc.AdventOfCode
import de.ronny_h.aoc.extensions.grids.Coordinates
import de.ronny_h.aoc.year2026.day07.Instruction.*

fun main() = LavaFlows().run("11063,10112", "")

class LavaFlows : AdventOfCode<String>(2026, 7) {
    override fun part1(input: List<String>): String = findShovel(input)

    override fun part2(input: List<String>): String = findTheBigX(input)

    private fun findShovel(input: List<String>): String {
        val (known, unknown) = input.parseLocationInstructions().partition { it is At }
        val knownLocations = known.associate {
            it as At
            it.name to it.location
        }.toMutableMap()
        val unknownLocations = unknown.associate { it.name to listOf(it) }

        val (x, y) = findLocationOf("SHOVEL", knownLocations, unknownLocations)!!
        return "$x,$y"
    }
}

sealed interface Instruction {
    val name: String

    data class At(override val name: String, val location: Coordinates) : Instruction
    data class RelativeTo(override val name: String, val other: String, val offset: Coordinates) : Instruction
    data class Between(override val name: String, val first: String, val second: String) : Instruction
}

private val atPattern = " is at ".toPattern()
private val fromPattern = " is | from ".toPattern()
private val betweenPattern = " is between | and ".toPattern()

fun List<String>.parseLocationInstructions(): List<Instruction> =
    mapNotNull { line ->
        when {
            line.contains(" at ") -> {
                val (name, coord) = line.split(atPattern)
                val coordinates = coord.split(",").map(String::toInt)
                At(name, Coordinates(coordinates[0], coordinates[1]))
            }

            line.contains(" from ") -> {
                val (name, off, other) = line.split(fromPattern)
                val offset = off.split(",").map(String::toInt)
                RelativeTo(name, other, Coordinates(offset[0], offset[1]))
            }

            line.contains(" is between ") -> {
                val (name, first, second) = line.split(betweenPattern)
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

            is At -> error("instructions should not contain 'At' $instruction")
        }
    }
    return null
}

/*
    Use the Z3 Theorem Prover to solve the equations.
    - the C/C++ implementation: https://github.com/Z3Prover/z3/
    - packaged for Java by https://github.com/tudo-aqua/z3-turnkey
 */
private fun findTheBigX(input: List<String>): String {
    val instructions = input.parseLocationInstructions()
    // TODO Filter instructions connected to "X". All the others are too much so that the system has no solution.

    Context().use { ctx ->
        with(Vec2Solver(ctx)) {

            instructions.forEach { instruction ->
                when (instruction) {
                    is At -> {
                        eq(
                            variable(instruction.name),
                            constant(instruction.location.x, instruction.location.y),
                        )
                    }

                    is Between -> {
                        // a between b and c ->     a.loc = (b.loc + c.loc) / 2
                        //                   -> 2 * a.loc = b.loc + c.loc
                        eq(
                            mul(variable(instruction.name), 2),
                            add(variable(instruction.first), variable(instruction.second)),
                        )
                    }

                    is RelativeTo -> {
                        eq(
                            variable(instruction.name),
                            add(variable(instruction.other), constant(instruction.offset.x, instruction.offset.y)),
                        )
                    }
                }
            }

            val solution = solve()
            if (solution != null) {
                solution.get("X")?.let { (x, y) -> return "$x,$y" }
            } else {
                println("System is unsatisfiable (no exact integer solution exists).")
            }
            return ""
        }
    }
}


data class Vec2(val x: ArithExpr<IntSort>, val y: ArithExpr<IntSort>)

class Vec2Solver(private val ctx: Context) {
    private val solver: Solver = ctx.mkSolver()
    private val variables = mutableMapOf<String, Vec2>()

    /** Retrieves an existing named vector variable or creates a new one. */
    fun variable(name: String): Vec2 = variables.getOrPut(name) {
        Vec2(ctx.mkIntConst("${name}_x"), ctx.mkIntConst("${name}_y"))
    }

    /** Creates an unnamed literal 2D integer vector constant. */
    fun constant(x: Int, y: Int): Vec2 =
        Vec2(ctx.mkInt(x), ctx.mkInt(y))

    /** Vector addition: a + b */
    fun add(a: Vec2, b: Vec2): Vec2 =
        Vec2(ctx.mkAdd(a.x, b.x), ctx.mkAdd(a.y, b.y))

    /** Scalar multiplication: v * s */
    fun mul(v: Vec2, scalar: Int): Vec2 {
        val s = ctx.mkInt(scalar)
        return Vec2(ctx.mkMul(v.x, s), ctx.mkMul(v.y, s))
    }

    /** Adds an equality constraint (lhs == rhs) to the system of equations. */
    fun eq(lhs: Vec2, rhs: Vec2) {
        solver.add(ctx.mkEq(lhs.x, rhs.x))
        solver.add(ctx.mkEq(lhs.y, rhs.y))
    }

    /** Solves the system and returns a lookup function for any variable name. */
    fun solve(): SolvedModel? {
        if (solver.check() != Status.SATISFIABLE) return null
        return SolvedModel(solver.model, variables)
    }
}

class SolvedModel(
    private val model: Model,
    private val variables: Map<String, Vec2>,
) {
    fun get(name: String): Coordinates? {
        val solution = variables[name] ?: return null
        val x = (model.evaluate(solution.x, true) as IntNum).int
        val y = (model.evaluate(solution.y, true) as IntNum).int
        return Coordinates(x, y)
    }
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

private fun String.indent(level: Int) = " ".repeat(level) + this

private fun println(message: Any?, level: Int) {
    println(message.toString().indent(level))
}
