import aoc.*
import kotlin.time.measureTime

fun getMinInstructionLen(barcode: String): Int {
	var expectedForCol = '?'
	val barcodeLen = barcode.length
	col_loop@for (instlen in 1..barcode.length) {
		for (col in 0 until barcodeLen) {
			expectedForCol = '?'
			for (i in col until barcodeLen step instlen) {
				val c = barcode[i]
				if (c != '?') {
					if (expectedForCol == '?') {
						expectedForCol = c
					} else if (expectedForCol != c) {
						continue@col_loop
					}
				}
			}
		}
		return instlen
	}
	return -1
}

fun solvePart1(filePath: String) {
	// Read Input to a block of String
	val result = readLines(filePath)
					.map(::getMinInstructionLen).reduce(Int::plus)

	println("part 1 result: ${result}")
}

fun solvePart2(filePath: String) {
	val result = getMinInstructionLen(readLines(filePath).joinToString(""))
	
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