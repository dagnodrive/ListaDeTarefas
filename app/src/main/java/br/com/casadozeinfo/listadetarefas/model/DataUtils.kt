package br.com.casadozeinfo.listadetarefas.model

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DataUtils {
    private val ptBrLocale = Locale.forLanguageTag("pt-BR")

    private fun criarFormatoInterno() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
    }

    private fun criarFormatoExibicao() = SimpleDateFormat("dd/MM/yyyy", ptBrLocale)

    // O DatePicker do Material 3 representa cada dia como meia-noite em UTC.
    private fun criarFormatoUtc() = criarFormatoInterno().apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    fun dataParaMillisUtc(data: String?): Long? {
        if (parseDataInterna(data) == null) return null
        return data?.let { criarFormatoUtc().parse(it)?.time }
    }

    fun millisUtcParaData(millis: Long): String = criarFormatoUtc().format(Date(millis))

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

    fun ehDataAnteriorAHoje(data: String?, hoje: String = hojeIso()): Boolean {
        if (data.isNullOrBlank()) return false
        return parseDataInterna(data) != null && data < hoje
    }

    /**
     * Menor data aceita no diálogo: hoje ou, se for anterior, a data que a tarefa já tem.
     * Assim uma tarefa atrasada mantém a data e uma futura pode ser adiantada até hoje.
     */
    fun dataMinimaPermitida(dataAtual: String?, hoje: String = hojeIso()): String =
        if (dataAtual != null && ehDataAnteriorAHoje(dataAtual, hoje)) dataAtual else hoje

    fun estaAtrasada(tarefa: Tarefa, hoje: String = hojeIso()): Boolean {
        if (tarefa.concluida) return false
        return ehDataAnteriorAHoje(tarefa.data, hoje)
    }
}
