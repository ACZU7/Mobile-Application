package com.example.mobileapplication.ui.housing

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

/**
 * Formats an amount in pence as pounds, for example 52000 → "£520.00".
 *
 * UK formatting is used whatever the phone's language, because rent in Bristol
 * is always in pounds sterling.
 */
fun formatPence(pence: Long): String =
    NumberFormat.getCurrencyInstance(Locale.UK).format(BigDecimal.valueOf(pence, 2))
