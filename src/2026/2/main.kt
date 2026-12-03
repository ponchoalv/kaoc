import aoc.*
import kotlin.time.measureTime

private val CHAR_TO_VAL = IntArray(128) { -1 }.apply {
    "oygbvr".forEachIndexed { index, c -> this[c.code] = index }
}

fun solvePart1(filePath: String) {
	val input = readAll(filePath).trim()
	    val counts = IntArray(6)
    var cur = 5
    var part1 = 0

    for (i in 0 until input.length) {
        val code = input[i].code
        if (code >= 128) continue
        
        val next = CHAR_TO_VAL[code]
        if (next == -1) continue // Ignora saltos de línea (\n, \r) o espacios

        val p = next - cur - 1
        part1 += if (p < 0) (7 + p) else (p + 1)
        counts[next]++
        cur = next
    }

    var part2 = 0
    cur = 5
    for (next in 5 downTo 0) {
        val c = counts[next]
        if (c > 0) {
            val p = next - cur - 1
            // Primer salto desde el grupo anterior
            part2 += if (p < 0) (7 + p) else (p + 1)
            // Los (c - 1) saltos restantes son del mismo color a sí mismo (costo = 6)
            part2 += (c - 1) * 6
            cur = next
        }
    }

	println("part 1 result: $part1")
	println("part 2 result: $part2")
}

fun main(args: Array<String>) {
	if (args.isEmpty()) {
        fail("Error: No input provided, please provide one.")
    }

	val input = args.first()

	val elapsedPart1 = measureTime {
        solvePart1(input)
    }
    println("Part 1 and 2 took: $elapsedPart1")
}