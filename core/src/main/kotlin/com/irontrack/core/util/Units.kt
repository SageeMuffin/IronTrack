package com.irontrack.core.util

object Units {
    const val LB_IN_KG = 0.45359237
    fun kgToLb(kg: Double) = kg / LB_IN_KG
    fun lbToKg(lb: Double) = lb * LB_IN_KG
}
