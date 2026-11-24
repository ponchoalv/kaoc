import aoc.*
import kotlin.time.measureTime

typealias Operation = (memory: IntArray, a: Int, b: Int, c: Int) -> Unit
data class Instruction(val op: Operation, val r1: Int, val r2: Int, val r3: Int)
const val INSTRUCTION_JMP = 28
const val REGISTER_JMP = 4

fun parseInstruction(line: String): Instruction? {
	val parts = line.split(" ")
	if (parts.size == 4) {
		mapTofn[parts[0]]?.let {
			val r1 = parts[1].toInt();
			val r2 = parts[2].toInt();
			val r3 = parts[3].toInt();
			return Instruction(it, r1, r2, r3)
		}
	}
	return null
}

// Additions
val addr: Operation = { memory, a, b, c -> memory[c] = memory[a] + memory[b] }
/* addi (add immediate) stores longo register C the result of adding register A and value B. */
val addi: Operation = { memory, a, b, c -> memory[c] = memory[a] + b }

// Multiplication:
/* mulr (multiply register) stores longo register C the result of multiplying register A and register B. */
val mulr: Operation = { memory, a, b, c -> memory[c] = memory[a] * memory[b] }
/* muli (multiply immediate) stores longo register C the result of multiplying register A and value B. */
val muli: Operation = { memory, a, b, c -> memory[c] = memory[a] * b }

/* Bitwise AND: */
/* banr (bitwise AND register) stores longo register C the result of the bitwise AND of register A and register B. */
val banr: Operation = { memory, a, b, c -> memory[c] = memory[a] and memory[b] }
/* bani (bitwise AND immediate) stores longo register C the result of the bitwise AND of register A and value B. */
val bani: Operation = { memory, a, b, c -> memory[c] = memory[a] and b }

/* Bitwise OR: */
/* borr (bitwise OR register) stores longo register C the result of the bitwise OR of register A and register B. */
val borr: Operation = { memory, a, b, c -> memory[c] = memory[a] or memory[b] }
/* bori (bitwise OR immediate) stores longo register C the result of the bitwise OR of register A and value B. */
val bori: Operation = { memory, a, b, c -> memory[c] = memory[a] or b }

/* Assignment: */
/* setr (set register) copies the contents of register A longo register C. (Input B is ignored.) */
val setr: Operation = { memory, a, b, c -> memory[c] = memory[a] }
/* seti (set immediate) stores value A longo register C. (Input B is ignored.) */
val seti: Operation = { memory, a, b, c -> memory[c] = a }

/* Greater-than testing: */
/* gtir (greater-than immediate/register) sets register C to 1 if value A is greater than register B. Otherwise,
 * register C is set to 0. */
val gtir: Operation = { memory, a, b, c -> memory[c] = if (a > memory[b]) 1 else 0 }
/* gtri (greater-than register/immediate) sets register C to 1 if register A is greater than value B. Otherwise,
 * register C is set to 0. */
val gtri: Operation = { memory, a, b, c -> memory[c] = if (memory[a] > b) 1 else 0 }
/* gtrr (greater-than register/register) sets register C to 1 if register A is greater than register B. Otherwise,
 * register C is set to 0. */
val gtrr: Operation = { memory, a, b, c -> memory[c] = if (memory[a] > memory[b]) 1 else 0 }

/* Equality testing: */
/* eqir (equal immediate/register) sets register C to 1 if value A is equal to register B. Otherwise, register C is set
 * to 0. */
val eqir: Operation = { memory, a, b, c -> memory[c] = if (a == memory[b]) 1 else 0 }
/* eqri (equal register/immediate) sets register C to 1 if register A is equal to value B. Otherwise, register C is set
 * to 0. */
val eqri: Operation = { memory, a, b, c -> memory[c] = if (memory[a] == b) 1 else 0 }
/* eqrr (equal register/register) sets register C to 1 if register A is equal to register B. Otherwise, register C is
 * set to 0. */
val eqrr: Operation = { memory, a, b, c -> memory[c] = if (memory[a] == memory[b]) 1 else 0 }

val mapTofn =
    mapOf(
        "addr" to addr,
        "addi" to addi,
        "mulr" to mulr,
        "muli" to muli,
        "banr" to banr,
        "bani" to bani,
        "borr" to borr,
        "bori" to bori,
        "setr" to setr,
        "seti" to seti,
        "gtir" to gtir,
        "gtri" to gtri,
        "gtrr" to gtrr,
        "eqir" to eqir,
        "eqri" to eqri,
        "eqrr" to eqrr,
    )

fun parseProgram(lines: List<String>): Pair<MutableList<Instruction>, Int> {
	var ip = 0
	val program = mutableListOf<Instruction>()
	lines.forEachIndexed { i, line ->
    	// println("index $i, -> $line")
    	if (i == 0) {
    		val parts = line.split(" ")
    		ip = parts[1].toInt()
    	} else {
    		val ins = parseInstruction(line)
    		if (ins != null) {
    			program.add(ins)
    		}
    	}
    }
    return program to ip
}

fun solvePart1(filePath: String) {
    // Read Input to a block of String
    val lines = readLines(filePath)
    // var ip = 0
    val memory = IntArray(6)
    val (program, ip) = parseProgram(lines)
	
	var idx = memory[ip]
    var result = 0

    while (idx < program.size) {
    	memory[ip] = idx
    	program[idx].op(memory, program[idx].r1, program[idx].r2, program[idx].r3)
    	if (idx == INSTRUCTION_JMP) {
    		result = memory[REGISTER_JMP]
    		break
    	}
    	idx = memory[ip] + 1
    }

    println("part 1 result: ${result}")
}

fun solvePart2(filePath: String) {
    // Read Input in lines
    val lines = readLines(filePath)
    val (program, ip) = parseProgram(lines)

    val n   = program.size
    val r1s = IntArray(n) { program[it].r1 }
    val r2s = IntArray(n) { program[it].r2 }
    val r3s = IntArray(n) { program[it].r3 }
    val ops = Array<Operation>(n) { program[it].op }

    val memory = IntArray(6)
    val seen   = HashSet<Int>()

    var idx    = 0
    var result = 0
    var last   = 0

    while (idx in 0 until n) {
        memory[ip] = idx

        // little improve on performance
        val a = r1s[idx]
        val b = r2s[idx]
        val c = r3s[idx]

        ops[idx](memory, a, b, c)
        if (idx == INSTRUCTION_JMP) {
            val cur = memory[REGISTER_JMP]
            if(!seen.add(cur)) {
                result = last
                break
            }
            last = cur
        }

        idx = memory[ip] + 1
    }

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
