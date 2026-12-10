package de.ronny_h.aoc.year2026.day07

import com.microsoft.z3.*
import com.microsoft.z3.Status.SATISFIABLE
import com.microsoft.z3.Status.UNSATISFIABLE
import de.ronny_h.aoc.AdventOfCode
import de.ronny_h.aoc.extensions.grids.Coordinates
import de.ronny_h.aoc.year2026.day07.Instruction.*
import io.github.oshai.kotlinlogging.KotlinLogging


fun main() = LavaFlows().run("11063,10112", "19168,18757")

private val logger = KotlinLogging.logger {}

class LavaFlows : AdventOfCode<String>(2026, 7) {
    override fun part1(input: List<String>): String = findShovel(input)

    override fun part2(input: List<String>): String = input.findTheLocationOf("X")

    private fun findShovel(input: List<String>): String {
        val [known, unknown] = input.parseLocationInstructions().partition { it is At }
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
                val [name, coord] = line.split(atPattern)
                val coordinates = coord.split(",").map(String::toInt)
                At(name, Coordinates(coordinates[0], coordinates[1]))
            }

            line.contains(" from ") -> {
                val [name, off, other] = line.split(fromPattern)
                val offset = off.split(",").map(String::toInt)
                RelativeTo(name, other, Coordinates(offset[0], offset[1]))
            }

            line.contains(" is between ") -> {
                val [name, first, second] = line.split(betweenPattern)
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
    for ([i, instruction] in options.withIndex()) {
        val remainingUnknowns = unknownLocations.removeAt(name, i)
        when (instruction) {
            is RelativeTo -> {
                log("searching for $name relative to ${instruction.other}", level)
                val other = findLocationOf(instruction.other, knownLocations, remainingUnknowns, level + 1)
                    .also { log(it, level) }
                    ?: continue
                val location = other + instruction.offset
                knownLocations[instruction.name] = location
                return location
            }

            is Between -> {
                log("searching for $name between ${instruction.first} and ${instruction.second}", level)
                val first = findLocationOf(instruction.first, knownLocations, remainingUnknowns, level + 1)
                    .also { log(it, level) }
                    ?: continue
                val second = findLocationOf(instruction.second, knownLocations, remainingUnknowns, level + 1)
                    .also { log(it, level) }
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
fun List<String>.findTheLocationOf(name: String): String {
    val instructions = parseLocationInstructions()

    // "there are a lot of extra unrelated instructions in there for non-shovel things"
    // -> use only what is transitively connected to the specified name
    val connected = instructions.collectAllInstructionsConnectedTo(name)

    logger.debug { "original instructions: ${instructions.size}" }
    logger.debug { "instructions connected to $name: ${connected.size}" }

    Context(mapOf("unsat_core" to "true")).use { ctx ->
        with(Vec2Solver(ctx)) {

            connected.forEach { instruction ->
                when (instruction) {
                    is At -> {
                        eq(
                            instruction.name.v(),
                            instruction.location.c(),
                        )
                    }

                    is Between -> {
                        // a between b and c ->     a.loc = (b.loc + c.loc) / 2
                        //                   -> 2 * a.loc = b.loc + c.loc
                        eq(
                            instruction.name.v() * 2,
                            instruction.first.v() + instruction.second.v(),
                        )
                    }

                    is RelativeTo -> {
                        eq(
                            instruction.name.v(),
                            instruction.other.v() + instruction.offset.c(),
                        )
                    }
                }
            }

            return solve(name)?.let { (x, y) -> "$x,$y" }
                ?: error("System is unsatisfiable (no exact integer solution exists).")
        }
    }
}

private fun List<Instruction>.collectAllInstructionsConnectedTo(name: String): List<Instruction> {
    val collected = mutableSetOf<Instruction>()
    val collectedNames = mutableSetOf<String>()

    fun collectConnectedTo(name: String) {
        if (!collectedNames.add(name)) {
            // already seen
            return
        }
        forEach { instruction ->
            when (instruction) {
                is At -> if (instruction.name == name) {
                    // terminal, add and nothing more
                    collected.add(instruction)
                }

                is Between -> {
                    if (instruction.name == name) {
                        collected.add(instruction)
                        collectConnectedTo(instruction.first)
                        collectConnectedTo(instruction.second)
                    } else if (instruction.first == name) {
                        collected.add(instruction)
                        collectConnectedTo(instruction.name)
                        collectConnectedTo(instruction.second)
                    } else if (instruction.second == name) {
                        collected.add(instruction)
                        collectConnectedTo(instruction.name)
                        collectConnectedTo(instruction.first)
                    }
                }

                is RelativeTo -> {
                    if (instruction.name == name) {
                        collected.add(instruction)
                        collectConnectedTo(instruction.other)
                    } else if (instruction.other == name) {
                        collected.add(instruction)
                        collectConnectedTo(instruction.name)
                    }
                }
            }
        }
    }

    collectConnectedTo(name)
    return collected.toList()
}


data class Vec2(val x: ArithExpr<RealSort>, val y: ArithExpr<RealSort>)

class Vec2Solver(private val ctx: Context) {
    private val solver: Solver = ctx.mkSolver()
    private val variables = mutableMapOf<String, Vec2>()

    init {
        val p = ctx.mkParams()
        p.add("unsat_core", true)
        p.add("core.minimize", true)
        solver.setParameters(p)
    }

    /** Retrieves an existing named vector variable or creates a new one. */
    fun String.v(): Vec2 = variables.getOrPut(this) {
        Vec2(ctx.mkRealConst("${this}_x"), ctx.mkRealConst("${this}_y"))
    }

    /** Creates an unnamed literal 2D integer vector constant. */
    fun Coordinates.c(): Vec2 =
        Vec2(ctx.mkReal(x), ctx.mkReal(y))

    /** Vector addition: a + b */
    operator fun Vec2.plus(b: Vec2): Vec2 =
        Vec2(ctx.mkAdd(x, b.x), ctx.mkAdd(y, b.y))

    /** Scalar multiplication: v * s */
    operator fun Vec2.times(scalar: Int): Vec2 {
        val s = ctx.mkReal(scalar)
        return Vec2(ctx.mkMul(x, s), ctx.mkMul(y, s))
    }

    /** Adds an equality constraint (lhs == rhs) to the system of equations. */
    fun eq(lhs: Vec2, rhs: Vec2) {
        val trackX = ctx.mkBoolConst("${lhs.x} = ${rhs.x}")
        val trackY = ctx.mkBoolConst("${lhs.y} = ${rhs.y}")
        solver.assertAndTrack(ctx.mkEq(lhs.x, rhs.x), trackX)
        solver.assertAndTrack(ctx.mkEq(lhs.y, rhs.y), trackY)
    }

    /** Solves the system and returns the solution for the given variable [name]. */
    fun solve(name: String): Coordinates? {
        val (x, y) = variables[name] ?: return null
        solver.add(ctx.mkIsInteger(x))
        solver.add(ctx.mkIsInteger(y))
        val status = solver.check()

        logger.debug { "solver status: $status" }
        return when (status) {
            UNSATISFIABLE -> {
                // log the equations that make the system unsatisfiable
                for (coreExpr in solver.getUnsatCore()) {
                    logger.warn { coreExpr }
                }
                null
            }

            SATISFIABLE -> {
                val solution = variables[name] ?: return null
                val x = (solver.model.evaluate(solution.x, true) as RatNum)
                val y = (solver.model.evaluate(solution.y, true) as RatNum)
                Coordinates(x.numerator.int, y.numerator.int)
            }

            else -> null
        }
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

private fun log(message: Any?, level: Int) = logger.debug { message.toString().indent(level) }
