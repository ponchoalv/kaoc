import aoc.*
import kotlin.time.measureTime

fun solvePart1(filePath: String) {
    // Read Input to a block of String
    val result =
        readLines(filePath)
            .map { it.toInt() }
            .groupingBy { it }
            .eachCount()
            .toList()
            .sortedBy { (_, value) -> -value }
            .take(3)
            .map { (k, _) -> k }
            .reduce { acc, el -> acc * el }

    println("part 1 result: ${result}")
}

fun solvePart2(filePath: String) {
    // Read Input in lines
    val result =
        readLines(filePath)
            .map { it.toInt() }
            .groupingBy { it }
            .eachCount()
            .toList()
            .sortedBy { (_, value) -> value }
            .take(3)
            .map { (k, _) -> k }
            .reduce { acc, el -> acc * el }

    println("part 2 result: ${result}")
}

fun main(args: Array<String>) {
    if (args.isEmpty()) {
        fail("Error: No input provided, please provide one.")
    }

    val input = args.first()

    val elapsedPart1 = measureTime {
        solvePart1(input)
    }
    println("Part 1 took: $elapsedPart1")

    val elapsedPart2 = measureTime {
        solvePart2(input)
    }
    println("Part 2 took: $elapsedPart2")
}
