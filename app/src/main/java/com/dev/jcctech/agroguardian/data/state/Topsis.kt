package com.dev.jcctech.agroguardian.data.state

data class TopsisCriterion(
    val name: String,
    val isBenefit: Boolean,
    val weight: Double
)

data class TopsisInput(
    val cropId: Int,
    val scores: DoubleArray
)

data class TopsisResult(
    val cropId: Int,
    val closeness: Double
)