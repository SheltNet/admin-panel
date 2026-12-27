package dev.meloda.shelt.web.admin.panel.util

import kotlin.math.*

object Utils {
    fun Long.humanReadable(
        si: Boolean = true,
        decimals: Int = 2,
        space: Boolean = false,
        maxUnit: SizeUnit = SizeUnit.AUTO,
    ): String {
        val sep = if (space) " " else ""
        if (this == 0L) return "0${sep}B"

        val sign = if (this < 0) "-" else ""
        val b = abs(this.toDouble())
        val base = if (si) 1000.0 else 1024.0

        val labels = if (si)
            arrayOf("B", "KB", "MB", "GB", "TB")
        else
            arrayOf("B", "KiB", "MiB", "GiB", "TiB")

        val computedExp = floor(ln(b) / ln(base)).toInt().coerceIn(0, labels.lastIndex)
        val capIndex = if (maxUnit == SizeUnit.AUTO) labels.lastIndex else
            maxUnit.ordinal.coerceIn(0, labels.lastIndex)
        val exp = min(computedExp, capIndex)

        val value = b / base.pow(exp.toDouble())

        val d = decimals.coerceAtLeast(0)
        val number = formatNumber(value, d)

        return "$sign$number$sep${labels[exp]}"
    }

    private fun formatNumber(value: Double, maxDecimals: Int): String {
        if (maxDecimals <= 0) return round(value).toLong().toString()
        val factor = 10.0.pow(maxDecimals)
        val rounded = round(value * factor) / factor
        var s = rounded.toString()
        if (!s.contains('e') && !s.contains('E')) {
            s = s.trimEnd('0').trimEnd('.')
        }
        return s
    }
    enum class SizeUnit { B, KB, MB, GB, TB, AUTO }

}

