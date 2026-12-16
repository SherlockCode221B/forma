package app.forma.data

/**
 * The tiny percent-escape used by both on-device logs. Values can never split
 * their own row, and a literal `%` from an older row is kept as-is.
 */
internal object FieldCodec {

    private const val HEX = "0123456789ABCDEF"

    fun escape(value: String, vararg delimiters: Char): String =
        buildString(value.length) {
            value.forEach { character ->
                if (character == '%' || character in delimiters) {
                    append('%')
                    append(HEX[character.code shr 4])
                    append(HEX[character.code and 0x0F])
                } else {
                    append(character)
                }
            }
        }

    /** Lenient on purpose: an unknown escape keeps its `%` and moves on. */
    fun unescape(value: String): String {
        val result = StringBuilder(value.length)
        var index = 0
        while (index < value.length) {
            val character = value[index++]
            if (character != '%' || index + 1 >= value.length) {
                result.append(character)
                continue
            }
            val high = hexValue(value[index])
            val low = hexValue(value[index + 1])
            if (high < 0 || low < 0) {
                result.append(character)
                continue
            }
            result.append(((high shl 4) or low).toChar())
            index += 2
        }
        return result.toString()
    }

    private fun hexValue(character: Char): Int = when (character) {
        in '0'..'9' -> character - '0'
        in 'a'..'f' -> character - 'a' + 10
        in 'A'..'F' -> character - 'A' + 10
        else -> -1
    }
}
