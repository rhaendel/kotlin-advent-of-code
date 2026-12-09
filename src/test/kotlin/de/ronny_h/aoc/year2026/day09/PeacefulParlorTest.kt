package de.ronny_h.aoc.year2026.day09

import de.infix.testBalloon.framework.core.testSuite
import de.ronny_h.aoc.extensions.asList
import de.ronny_h.aoc.testballoon.testSuite
import io.kotest.matchers.shouldBe

val PeacefulParlorTest by testSuite {

    testSuite(
        "part 1: the print duration of partially-repaired mainboards",
        listOf(
            """
                ...#..
                ......
                F...F.
                L..7..
                ......
                ...#..
            """ to 290521,
            """
                F-7
                |#|
                L-J
            """ to 50104,
            """
                ..........
                .|.F..|...
                ..|....-..
                ...L.F-..J
                L...#...-.
                .....-...|
                ..7#L..|..
                |.........
                ..||..-.-.
                ..........
            """ to 1853455,
            """
                F7F-.....7
                |||F..|L..
                ..||FJL-..
                ...LJF-..J
                L..7#L..-7
                F..JF-.F7|
                |F7#L..|||
                |||F...JLJ
                ||||..---7
                LJLJL----J
            """ to 1853455,
        ),
    ) { (input, microseconds) ->
        PeacefulParlor().part1(input.asList()) shouldBe microseconds
    }

    test("part 2") {
        val input = listOf("")
        PeacefulParlor().part2(input) shouldBe 0
    }
}
