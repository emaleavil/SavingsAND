package com.eeema.android.add

import java.math.BigDecimal
import java.math.RoundingMode

internal object AmountInputFormatter {

    fun sanitize(
        raw: String,
        fractionDigits: Int,
        decimalSeparator: Char,
    ): String {
        if (raw.isEmpty()) return ""
        val allowedSeparator = if (fractionDigits > 0) decimalSeparator else null
        val filtered = buildString {
            var hasSeparator = false
            raw.forEach { char ->
                when {
                    char.isDigit() -> append(char)
                    allowedSeparator != null && char == allowedSeparator && !hasSeparator -> {
                        append(char)
                        hasSeparator = true
                    }
                }
            }
        }
        if (filtered.isEmpty()) return ""

        val separatorIndex = allowedSeparator?.let { filtered.indexOf(it) } ?: -1
        if (separatorIndex < 0) {
            return filtered.trimStart('0').ifEmpty { "0" }
        }

        val integerPartRaw = filtered.substring(0, separatorIndex)
        val fractionalRaw = filtered.substring(separatorIndex + 1)
            .take(fractionDigits.coerceAtLeast(0))
        val integerPart = integerPartRaw.trimStart('0').ifEmpty { "0" }
        return buildString {
            append(integerPart)
            append(decimalSeparator)
            append(fractionalRaw)
        }
    }

    fun parseMinor(
        input: String,
        fractionDigits: Int,
        decimalSeparator: Char,
    ): Long? {
        if (input.isBlank()) return null
        val normalized = input.replace(decimalSeparator, '.')
        if (normalized == "." || normalized.endsWith('.')) return null
        val amount = runCatching { BigDecimal(normalized) }.getOrNull() ?: return null
        if (amount < BigDecimal.ZERO) return null
        val scale = fractionDigits.coerceAtLeast(0)
        val minor = amount.movePointRight(scale).setScale(0, RoundingMode.DOWN)
        return runCatching { minor.longValueExact() }.getOrNull()
    }
}
