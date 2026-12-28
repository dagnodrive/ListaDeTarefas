package br.com.casadozeinfo.listadetarefas.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DataUtilsTest {

    @Test
    fun ehDataAnteriorAHoje_retornaTrueParaDataPassada() {
        assertTrue(DataUtils.ehDataAnteriorAHoje("2026-12-22", hoje = "2026-12-23"))
    }

    @Test
    fun ehDataAnteriorAHoje_retornaFalseParaDataAtualOuFutura() {
        assertFalse(DataUtils.ehDataAnteriorAHoje("2026-12-23", hoje = "2026-12-23"))
        assertFalse(DataUtils.ehDataAnteriorAHoje("2026-12-24", hoje = "2026-12-23"))
    }

    @Test
    fun ehDataAnteriorAHoje_retornaFalseParaNullOuInvalida() {
        assertFalse(DataUtils.ehDataAnteriorAHoje(null, hoje = "2026-12-23"))
        assertFalse(DataUtils.ehDataAnteriorAHoje("", hoje = "2026-12-23"))
        assertFalse(DataUtils.ehDataAnteriorAHoje("invalida", hoje = "2026-12-23"))
    }

    @Test
    fun dataMinimaPermitida_semDataAnteriorUsaHoje() {
        assertEquals("2026-12-23", DataUtils.dataMinimaPermitida(null, hoje = "2026-12-23"))
        assertEquals("2026-12-23", DataUtils.dataMinimaPermitida("invalida", hoje = "2026-12-23"))
        assertEquals("2026-12-23", DataUtils.dataMinimaPermitida("2026-12-23", hoje = "2026-12-23"))
    }

    @Test
    fun dataMinimaPermitida_tarefaFuturaPodeSerAdiantadaAteHoje() {
        assertEquals("2026-12-23", DataUtils.dataMinimaPermitida("2027-01-20", hoje = "2026-12-23"))
    }

    @Test
    fun dataMinimaPermitida_tarefaAtrasadaMantemAData() {
        assertEquals("2026-12-01", DataUtils.dataMinimaPermitida("2026-12-01", hoje = "2026-12-23"))
    }

    @Test
    fun formatarDataExibicao_formataEmPtBr() {
        assertEquals("23/12/2026", DataUtils.formatarDataExibicao("2026-12-23"))
    }

    @Test
    fun conversaoUtc_preservaODiaEmQualquerFuso() {
        val original = java.util.TimeZone.getDefault()
        try {
            listOf("America/Sao_Paulo", "Pacific/Auckland", "UTC").forEach { fuso ->
                java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone(fuso))
                val millis = DataUtils.dataParaMillisUtc("2026-12-24")
                assertEquals(1798070400000L, millis)
                assertEquals("2026-12-24", DataUtils.millisUtcParaData(millis!!))
            }
        } finally {
            java.util.TimeZone.setDefault(original)
        }
    }
}
