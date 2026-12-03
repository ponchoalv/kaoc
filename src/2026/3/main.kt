import aoc.*
import kotlin.time.measureTime

fun getSquares(data: CharArray, x: Int, y: Int, height: Int, width: Int): Int {
	val xside = width - x
	val yside = height - y
	val sqside = minOf(xside, yside)
	var sqcount = 0

	for (i in 1 until sqside) {
		val tr = data[y * width + x+i] == '#'
		val bl = data[(y+i) * width + x] == '#'
		val br = data[(y+i) * width + x+i] == '#'

		if (tr && bl && br) sqcount++
	}
	return sqcount
}

fun getSquaresRotated(data: CharArray, x: Int, y: Int, height: Int, width: Int): Int {
	var sqcount = 0

	for (dy in 0 until (height - y)) {
		for (dx in 1 until (width - x)) {
			val tr = data[(y + dy) * width + x + dx] == '#'

			if ((x-dy) < 0) break
			if (y + dx >= height) break
			val bl = data[(y+dx) * width + x-dy] == '#'

			if (x + dx - dy < 0) break
			if (y + dy + dx >= height) break
			val br = data[(y + dy + dx) * width + x + dx - dy] == '#'
			// val tr = true

			if (tr && bl && br) sqcount++
		}
	}
	return sqcount
}

fun solve(filePath: String) {
    val lines = readLines(filePath)
    val height = lines.size
    val width = lines[0].length
    val data = lines.joinToString("").toCharArray()
    var part1 = 0
    var part2 = 0
    for (y in 0 until height) {
    	for (x in 0 until width) {
    		if (data[y * width + x] == '#') {
    			part1 += getSquares(data, x, y, height, width)
    			part2 += getSquaresRotated(data, x, y, height, width)
    		}
    	}
    }
    // println("height $height, width $width")
    println("part 1 result: $part1")
    println("part 2 result: $part2")

}

fun main(args: Array<String>) {
    if (args.isEmpty()) {
        fail("Error: No input provided, please provide one.")
    }

    val input = args.first()

    val elapsedPart1 = measureTime {
        solve(input)
    }
    println("Part 1 and part 2 took: $elapsedPart1")
}
