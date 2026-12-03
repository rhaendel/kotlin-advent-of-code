package de.ronny_h.aoc.year2026.day03

import de.infix.testBalloon.framework.core.testSuite
import de.ronny_h.aoc.extensions.asList
import de.ronny_h.aoc.testballoon.testSuite
import io.kotest.matchers.shouldBe

val FoggyForestTest by testSuite {

    testSuite(
        "part 1: Counting grid-aligned squares in a Wood",
        listOf(
            """
                #...#
                .....
                .....
                .....
                #...#
            """ to 1,
            """
                #.###
                .##.#
                ##.##
                .#.#.
                .##.#
            """ to 1,
            """
                #..#
                .##.
                .##.
                #..#
            """ to 2,
            """
                #...#..
                .......
                ..#...#
                .......
                #...#..
                .......
                ..#...#
            """ to 2,
            """
                #.#.#
                .....
                #.#.#
                .....
                #.#.#
            """ to 5,
            """
                #####
                #####
                #####
                #####
                #####
            """ to 30,
        ),
        { i, pair -> "$i: ${pair.second}" }
    ) { (input, expected) ->
        FoggyForest().part1(input.asList()) shouldBe expected
    }

    testSuite(
        "part 2: Counting rotated squares in a Wood",
        listOf(
            """
                #...#
                .....
                .....
                .....
                #...#
            """ to 1,
            """
                .#...
                ....#
                .....
                #....
                ...#.
            """ to 1,
            """
                ..#..
                .....
                #...#
                .....
                ..#..
            """ to 1,
            """
                ....#..
                .......
                #......
                .......
                ......#
                .......
                ..#....
            """ to 1,
            """
                #..#..#
                .......
                .......
                #..#..#
                .......
                .......
                #..#..#
            """ to 6,
            """
                ..#....
                ....#..
                .#....#
                ...#...
                #....#.
                ..#....
                ....#..
            """ to 6,
            """
                #.###
                .##.#
                ##.##
                .#.#.
                .##.#
            """ to 5,
            """
                #######
                #######
                #######
                #######
                #######
                #######
                #######
            """ to 196,
        ),
        { i, pair -> "$i: ${pair.second}" }
    ) { (input, expected) ->
        FoggyForest().part2(input.asList()) shouldBe expected
    }

}
