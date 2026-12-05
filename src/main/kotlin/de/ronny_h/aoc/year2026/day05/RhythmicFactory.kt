package de.ronny_h.aoc.year2026.day05

import de.ronny_h.aoc.AdventOfCode
import de.ronny_h.aoc.extensions.allCombinationsOfMaxLength
import de.ronny_h.aoc.year2026.day05.Button.*
import de.ronny_h.aoc.year2026.day05.Button.Number

fun main() = RhythmicFactory().run(19872, 38115539)

class RhythmicFactory : AdventOfCode<Int>(2026, 5) {
    override fun part1(input: List<String>): Int = input
        .parseButtons()
        .allCombinationsOfMaxLength(3)
        .map {
            it.fold(0) { number, button ->
                button.press(number)
            }
        }
        .toSet()
        .sum()

    override fun part2(input: List<String>): Int = input.parseButtons().pressButtons(setOf(0)).sum()

    private fun List<Button>.pressButtons(startNumbers: Set<Int>, collected: Set<Int> = startNumbers): Set<Int> {
        if (startNumbers.isEmpty()) return emptySet()

        val results = mutableSetOf<Int>()
        for (button in this) {
            for (number in startNumbers) {
                val result = button.press(number)
                if (result < 10000 && result !in collected) {
                    results.add(result)
                }
            }
        }
        return results + pressButtons(results, results + collected)
    }
}

sealed interface Button {
    fun press(number: Int): Int

    data class Number(val value: Int) : Button {
        override fun press(number: Int): Int =
            if (number == 0) value else "$number$value".toInt()
    }

    data class Multiply(val value: Int) : Button {
        override fun press(number: Int): Int = number * value
    }

    data class Divide(val value: Int) : Button {
        override fun press(number: Int): Int = number / value
    }

    data class Replace(val value: Int, val by: Int) : Button {
        override fun press(number: Int): Int = "$number".replace("$value", "$by").toInt()
    }

    object ToOctal : Button {
        override fun press(number: Int): Int = number.toString(8).toInt()
    }

    object Backspace : Button {
        override fun press(number: Int): Int {
            val numberString = "$number".dropLast(1)
            return if (numberString.isEmpty()) 0 else numberString.toInt()
        }
    }
}

fun List<String>.parseButtons(): List<Button> = single().trim('[', ']').split("] [")
    .map {
        when {
            it == "bksp" -> Backspace
            it == "oct" -> ToOctal
            it.contains("->") -> {
                val (first, second) = it.split("->")
                Replace(first.toInt(), second.toInt())
            }

            it.startsWith("/") -> Divide(it.substring(1).toInt())
            it.startsWith("*") -> Multiply(it.substring(1).toInt())
            else -> Number(it.toInt())
        }
    }
