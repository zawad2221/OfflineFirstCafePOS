package com.example.offlinefirstcafepos.utils

import java.math.BigDecimal

fun Long.money() = "%d.%02d".format(this / 100, this % 100)
private fun String.poisha() = BigDecimal(trim()).movePointRight(2).longValueExact()