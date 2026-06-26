package com.dev.jcctech.agroguardian.data.state

data class CrudState(
    val status: CrudStatus = CrudStatus.Idle,
    val message: String? = null
)