package de.ronny_h.aoc.extensions.numbers

import kotlin.experimental.ExperimentalTypeInference
import kotlin.math.floor

/**
 * Checks if a Double number is integral.
 */
fun Double.isIntegral() = floor(this) == this

/**
 * Checks if a String can be converted to an Int.
 */
fun String.isInt(): Boolean = try {
    val _ = this.toInt()
    true
} catch (_: NumberFormatException) {
    false
}

fun sumOfFirstNaturalNumbers(n: Int): Long = (n * (n + 1).toLong()) / 2

fun Long.toIntChecked(): Int {
    if (this > Int.MAX_VALUE || this < Int.MIN_VALUE) {
        throw IllegalArgumentException("$this exceeds Int range")
    }
    return this.toInt()
}

fun Int.squared() = this * this
fun Long.squared() = this * this

/**
 * @return This Int to the power of [power].
 */
fun Int.pow(power: Int): Int {
    if (power == 0) return 1
    var result = this
    repeat(power - 1) {
        result *= this
    }
    return result
}

@OptIn(ExperimentalTypeInference::class)
@OverloadResolutionByLambdaReturnType
@JvmName("intProductOf")
inline fun <T> Collection<T>.productOf(selector: (T) -> Int): Long =
    fold(1L) { acc, n -> Math.multiplyExact(acc, selector(n)) }

@OptIn(ExperimentalTypeInference::class)
@OverloadResolutionByLambdaReturnType
@JvmName("longProductOf")
inline fun <T> Collection<T>.productOf(selector: (T) -> Long): Long =
    fold(1L) { acc, n -> Math.multiplyExact(acc, selector(n)) }

val Collection<String>.integers
    get() = map(String::toInt)

val Collection<String>.longs
    get() = map(String::toLong)
