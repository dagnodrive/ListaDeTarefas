package com.exemplo.listadetarefas.model

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DataUtils {
    private val ptBrLocale = Locale.forLanguageTag("pt-BR")

    private fun criarFormatoInterno() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
    }

    private fun criarFormatoExibicao() = SimpleDateFormat("dd/MM/yyyy", ptBrLocale)

    fun parseDataInterna(data: String?): Date? {
        if (data.isNullOrBlank()) return null
        return try {
            criarFormatoInterno().parse(data)
        } catch (_: ParseException) {
            null
        }
    }

    fun formatarDataInterna(date: Date): String = criarFormatoInterno().format(date)

    fun formatarDataExibicao(data: String?): String? =
        parseDataInterna(data)?.let { criarFormatoExibicao().format(it) }

    fun hojeIso(): String = criarFormatoInterno().format(Calendar.getInstance().time)

    fun estaAtrasada(tarefa: Tarefa, hoje: String = hojeIso()): Boolean {
        val data = tarefa.data ?: return false
        if (tarefa.concluida) return false
        return parseDataInterna(data) != null && data < hoje
    }
}
