package com.exemplo.listadetarefas.data

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

class TarefaRepositorySimpleTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun criarRepository(scope: CoroutineScope): TarefaRepository {
        val sharedPrefs = mock(SharedPreferences::class.java)
        `when`(sharedPrefs.getString("lista", null)).thenReturn(null)

        val context = mock(Context::class.java)
        `when`(context.getSharedPreferences("tarefas", Context.MODE_PRIVATE)).thenReturn(sharedPrefs)

        val dataStore = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { tempFolder.newFile("tarefas_simple_prefs.preferences_pb") }
        )
        return TarefaRepository(context, dataStore)
    }

    @Test
    fun testAdicionarTarefa_Sucesso() = runTest {
        val repository = criarRepository(backgroundScope)

        repository.adicionar("Teste", null)

        val tarefas = repository.tarefasFlow.first()
        assertTrue(tarefas.isNotEmpty())
        assertEquals(1, tarefas.size)
        assertEquals("Teste", tarefas[0].titulo)
    }

    @Test
    fun testAdicionarTarefa_Multipla() = runTest {
        val repository = criarRepository(backgroundScope)

        repository.adicionar("1", null)
        repository.adicionar("2", null)
        repository.adicionar("3", null)

        val tarefas = repository.tarefasFlow.first()
        assertEquals(3, tarefas.size)
        assertTrue(tarefas.any { it.id == 1L })
        assertTrue(tarefas.any { it.id == 2L })
        assertTrue(tarefas.any { it.id == 3L })
    }

    @Test
    fun testEditarTarefa() = runTest {
        val repository = criarRepository(backgroundScope)

        repository.adicionar("Original", null)
        repository.editar(1L, "Editada", "2026-12-25")

        val tarefa = repository.tarefasFlow.first().first()
        assertEquals("Editada", tarefa.titulo)
        assertEquals("2026-12-25", tarefa.data)
    }

    @Test
    fun testExcluirTarefa() = runTest {
        val repository = criarRepository(backgroundScope)

        repository.adicionar("Excluir", null)
        repository.excluir(1L)

        val tarefas = repository.tarefasFlow.first()
        assertTrue(tarefas.isEmpty())
    }
}
