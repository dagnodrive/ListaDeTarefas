package com.exemplo.listadetarefas.model

import kotlinx.serialization.Serializable

@Serializable
data class Tarefa(
    val id: Long,
    val titulo: String,
    val data: String? = null,
    val concluida: Boolean = false
)
