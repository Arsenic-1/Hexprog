package net.arsenic.hexprog.common.misc

import kotlin.math.*

sealed interface Value {
    data class Num(val v: Double) : Value
    data class Vector(val x: Double, val y: Double, val z: Double) : Value
}

private typealias Node = (Map<String, Value>) -> Value

class Equation private constructor(
    val source: String,
    val variables: Set<String>,
    private val left: Node,
    private val right: Node?,
) {
    fun accepts(answer: Value, vars: Map<String, Value>, tolerance: Double): Boolean {
        if (right == null) return distance(left(vars), answer) <= tolerance
        val bound = vars + (ANSWER to answer)
        return distance(left(bound), right.invoke(bound)) <= tolerance
    }

    override fun toString() = source

    companion object {
        const val ANSWER = "x"
        private const val MAX_LENGTH = 512

        fun parse(source: String): Equation {
            require(source.length <= MAX_LENGTH) { "Equation is longer than $MAX_LENGTH characters" }
            val parser = Parser(source)
            val left = parser.expression()
            val right = if (parser.eat('=')) parser.expression() else null
            parser.end()

            val used = parser.used.toMutableSet()
            val hasAnswer = used.remove(ANSWER)
            require(hasAnswer == (right != null)) {
                "Use '$ANSWER' for the caster's value in an equation with '=', and only there"
            }
            return Equation(source, used, left, right)
        }

        private fun distance(a: Value, b: Value): Double = when {
            a is Value.Num && b is Value.Num -> abs(a.v - b.v)
            a is Value.Vector && b is Value.Vector -> length(sub(a, b) as Value.Vector)
            else -> throw IllegalArgumentException("Can't compare a number with a vector")
        }
    }
}

private fun num(value: Value): Double =
    (value as? Value.Num)?.v ?: throw IllegalArgumentException("Expected a number")

private fun vec(value: Value): Value.Vector =
    value as? Value.Vector ?: throw IllegalArgumentException("Expected a vector")

private fun zip(a: Value, b: Value, op: (Double, Double) -> Double): Value = when {
    a is Value.Num && b is Value.Num -> Value.Num(op(a.v, b.v))
    a is Value.Vector && b is Value.Vector -> Value.Vector(op(a.x, b.x), op(a.y, b.y), op(a.z, b.z))
    else -> throw IllegalArgumentException("Can't mix a number and a vector here")
}

private fun add(a: Value, b: Value) = zip(a, b, Double::plus)
private fun sub(a: Value, b: Value) = zip(a, b, Double::minus)

private fun scale(a: Value.Vector, by: Double) = Value.Vector(a.x * by, a.y * by, a.z * by)

private fun times(a: Value, b: Value): Value = when {
    a is Value.Vector && b is Value.Num -> scale(a, b.v)
    a is Value.Num && b is Value.Vector -> scale(b, a.v)
    else -> Value.Num(num(a) * num(b))
}

private fun divide(a: Value, b: Value): Value =
    if (a is Value.Vector) scale(a, 1 / num(b)) else Value.Num(num(a) / num(b))

private fun dot(a: Value.Vector, b: Value.Vector) = a.x * b.x + a.y * b.y + a.z * b.z

private fun length(a: Value.Vector) = sqrt(dot(a, a))

private fun cross(a: Value.Vector, b: Value.Vector) =
    Value.Vector(a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x)

private class MathFunction(val arity: Int, val apply: (List<Value>) -> Value)

private fun unary(op: (Double) -> Double) = MathFunction(1) { Value.Num(op(num(it[0]))) }
private fun binary(op: (Double, Double) -> Double) = MathFunction(2) { Value.Num(op(num(it[0]), num(it[1]))) }

private val FUNCTIONS: Map<String, MathFunction> = mapOf(
    "sin" to unary(::sin), "cos" to unary(::cos), "tan" to unary(::tan),
    "asin" to unary(::asin), "acos" to unary(::acos), "atan" to unary(::atan),
    "sqrt" to unary(::sqrt), "abs" to unary(::abs), "exp" to unary(::exp),
    "ln" to unary(::ln), "log10" to unary(::log10),
    "floor" to unary(::floor), "ceil" to unary(::ceil), "round" to unary(::round),
    "atan2" to binary(::atan2),
    "min" to binary { a, b -> min(a, b) },
    "max" to binary { a, b -> max(a, b) },
    "mod" to binary { a, b -> a.mod(b) },
    "vec" to MathFunction(3) { Value.Vector(num(it[0]), num(it[1]), num(it[2])) },
    "dot" to MathFunction(2) { Value.Num(dot(vec(it[0]), vec(it[1]))) },
    "cross" to MathFunction(2) { cross(vec(it[0]), vec(it[1])) },
    "len" to MathFunction(1) { Value.Num(length(vec(it[0]))) },
    "dist" to MathFunction(2) { Value.Num(length(sub(vec(it[0]), vec(it[1])) as Value.Vector)) },
    "norm" to MathFunction(1) {
        val v = vec(it[0])
        val size = length(v)
        if (size == 0.0) v else scale(v, 1 / size)
    },
)

private val CONSTANTS = mapOf("pi" to PI, "e" to E, "tau" to 2 * PI)

private class Parser(private val text: String) {
    private var at = 0
    private var calculusDepth = 0
    var used = mutableSetOf<String>()
        private set

    private fun peek(): Char? {
        while (at < text.length && text[at].isWhitespace()) at++
        return text.getOrNull(at)
    }

    fun eat(c: Char): Boolean {
        if (peek() != c) return false
        at++
        return true
    }

    private fun expect(c: Char) = require(eat(c)) { "Expected '$c' at position $at of \"$text\"" }

    fun end() = require(peek() == null) { "Unexpected '${peek()}' at position $at of \"$text\"" }

    fun expression(): Node {
        var node = term()
        while (true) {
            val left = node
            node = when {
                eat('+') -> term().let { right -> { add(left(it), right(it)) } }
                eat('-') -> term().let { right -> { sub(left(it), right(it)) } }
                else -> return left
            }
        }
    }

    private fun term(): Node {
        var node = signed()
        while (true) {
            val left = node
            node = when {
                eat('*') -> signed().let { right -> { times(left(it), right(it)) } }
                eat('/') -> signed().let { right -> { divide(left(it), right(it)) } }
                eat('%') -> signed().let { right -> { Value.Num(num(left(it)).mod(num(right(it)))) } }
                else -> return left
            }
        }
    }

    private fun signed(): Node {
        if (!eat('-')) return power()
        val inner = signed()
        return { times(Value.Num(-1.0), inner(it)) }
    }

    private fun power(): Node {
        val base = postfix()
        if (!eat('^')) return base
        val exponent = signed()
        return { Value.Num(num(base(it)).pow(num(exponent(it)))) }
    }

    private fun postfix(): Node {
        var node = primary()
        while (eat('.')) {
            val inner = node
            node = when (identifier()) {
                "x" -> { vars -> Value.Num(vec(inner(vars)).x) }
                "y" -> { vars -> Value.Num(vec(inner(vars)).y) }
                "z" -> { vars -> Value.Num(vec(inner(vars)).z) }
                else -> throw IllegalArgumentException("Only .x, .y and .z can follow a '.'")
            }
        }
        return node
    }

    private fun identifier(): String {
        require(peek()?.isLetter() == true) { "Expected a name at position $at of \"$text\"" }
        val start = at
        while (at < text.length && text[at].isLetterOrDigit()) at++
        return text.substring(start, at)
    }

    private fun primary(): Node {
        if (eat('(')) return expression().also { expect(')') }

        val next = peek()
        if (next != null && next.isDigit()) {
            val start = at
            while (at < text.length && text[at].isDigit()) at++
            if (text.getOrNull(at) == '.' && text.getOrNull(at + 1)?.isDigit() == true) {
                at++
                while (at < text.length && text[at].isDigit()) at++
            }
            val value = Value.Num(text.substring(start, at).toDouble())
            return { value }
        }

        val name = identifier()
        if (eat('(')) return call(name)
        CONSTANTS[name]?.let { constant -> return { Value.Num(constant) } }
        used.add(name)
        return { it[name] ?: throw IllegalArgumentException("Nothing is known about '$name'") }
    }

    private fun call(name: String): Node {
        if (name == "deriv" || name == "integral") return calculus(name)

        val function = requireNotNull(FUNCTIONS[name]) { "Unknown function '$name'" }
        val args = mutableListOf(expression())
        while (eat(',')) args.add(expression())
        expect(')')
        require(args.size == function.arity) { "$name takes ${function.arity} arguments" }
        return { vars -> function.apply(args.map { it(vars) }) }
    }

    private fun calculus(name: String): Node {
        require(++calculusDepth <= 2) { "deriv and integral can only be nested once" }

        val outer = used
        used = mutableSetOf()
        val body = expression()
        expect(',')
        val variable = identifier()
        used.remove(variable)
        outer.addAll(used)
        used = outer

        expect(',')
        val first = expression()
        val second = if (name == "integral") {
            expect(',')
            expression()
        } else null
        expect(')')
        calculusDepth--

        fun at(vars: Map<String, Value>, t: Double) = num(body(vars + (variable to Value.Num(t))))

        if (second == null) {
            return { vars ->
                val t = num(first(vars))
                val h = 1e-5
                Value.Num((at(vars, t + h) - at(vars, t - h)) / (2 * h))
            }
        }

        return { vars ->
            val from = num(first(vars))
            val steps = 100
            val h = (num(second(vars)) - from) / steps
            var sum = at(vars, from) + at(vars, from + steps * h)
            for (i in 1 until steps) sum += at(vars, from + i * h) * (if (i % 2 == 1) 4 else 2)
            Value.Num(sum * h / 3)
        }
    }
}
