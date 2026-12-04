package de.ronny_h.aoc.year2026.day04

import de.infix.testBalloon.framework.core.testSuite
import de.ronny_h.aoc.extensions.asList
import de.ronny_h.aoc.testballoon.testSuite
import io.kotest.matchers.shouldBe

val PerilousPierTest by testSuite {


    test("part 1: the total number of required instructions") {
        val input = """
            rgbrgbrgbr
            ?rv
            o??v???y
            ??bg?v??
            ??b?????
            ???
        """.asList()
        PerilousPier().part1(input) shouldBe 16
    }

    testSuite(
        "The minimum number of instructions for single barcodes",
        listOf(
            "rgbrgbrgbr" to 3,
            "?rv" to 2,
            "o??v???y" to 5,
            "??bg?v??" to 4,
            "??b?????" to 1,
            "???" to 1,
            "rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r" to 16,
        )
    ) { (barcode, expected) ->
        barcode.minNumberOfInstructions() shouldBe expected
    }

    testSuite(
        "matchesByRepeating tests if an instruction sequence matches a barcode",
        listOf(
            Triple("?", "?", true),
            Triple("?v", "?v", true),
            Triple("?v", "?vb", false),
            Triple("ab", "abab", true),
            Triple("ab", "ababa", true),
            Triple("o?yv?", "o??v???y", true),
            Triple("o??v?", "o??v???y", false),
            Triple("ovyvo", "o??v???y", true),
        ),
    ) { (pattern, barcode, expected) ->
        pattern.matchesByRepeating(barcode) shouldBe expected
    }

    test("part 2: fewest number of instructions for the giant barcode") {
        val input = """
            rro??
            ?g
            ?g???
            ??r?????
            ??g?
            ??
            yy?v?o
            ???v
            b?g??
            ?y??v?or
            ????r?o
            ??
            ?????
            ?r??v?r
        """.asList()
        PerilousPier().part2(input) shouldBe 16
    }
}
