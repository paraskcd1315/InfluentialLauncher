// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.application

object InputLabels {
    private val DIGITS = Regex("""\d+""")
    private val GENERIC = Regex("""^\s*HDMI\s*\d*\s*$""", RegexOption.IGNORE_CASE)

    fun portNumber(port: String): Int? = DIGITS.find(port)?.value?.toIntOrNull()

    fun samePort(a: String?, b: String?): Boolean {
        if (a == null || b == null) return false
        val left = portNumber(a)
        return if (left != null) left == portNumber(b) else a.equals(b, ignoreCase = true)
    }

    fun isDeviceName(label: String): Boolean = label.isNotBlank() && !GENERIC.matches(label)
}
