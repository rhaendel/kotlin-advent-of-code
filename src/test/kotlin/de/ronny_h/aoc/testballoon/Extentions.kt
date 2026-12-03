package de.ronny_h.aoc.testballoon

import de.infix.testBalloon.framework.core.Test
import de.infix.testBalloon.framework.core.TestSuiteScope

fun <K, V> TestSuiteScope.test(
    values: Map<K, V>,
    action: suspend Test.ExecutionScope.(K, V) -> Unit,
) = values.forEach { (k, v) ->
    test("$k, $v") {
        action(k, v)
    }
}

fun <K, V> TestSuiteScope.testSuite(
    name: String,
    values: Map<K, V>,
    action: suspend Test.ExecutionScope.(K, V) -> Unit,
) = testSuite(name) {
    test(values, action)
}

fun <T> TestSuiteScope.test(
    values: Collection<T>,
    name: (Int, T) -> String = { _, it -> it.toString() },
    action: suspend Test.ExecutionScope.(T) -> Unit,
) = values.forEachIndexed { index, value ->
    test(name(index, value)) {
        action(value)
    }
}

fun <T> TestSuiteScope.testSuite(
    name: String,
    values: Collection<T>,
    eachName: (Int, T) -> String = { _, it -> it.toString() },
    action: suspend Test.ExecutionScope.(T) -> Unit,
) = testSuite(name) {
    test(values, eachName, action)
}
