package de.ronny_h.aoc.extensions

/**
 * Calls the given [predicate] until it returns `true`.
 * @return The number of invocations it took to fulfill the [predicate].
 */
inline fun countUntil(predicate: () -> Boolean): Int {
    var count = 0
    do {
        count++
    } while (!predicate())
    return count
}
