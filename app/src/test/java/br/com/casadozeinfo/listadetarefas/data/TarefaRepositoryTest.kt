package br.com.casadozeinfo.listadetarefas.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import br.com.casadozeinfo.listadetarefas.model.Tarefa
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mockStatic
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

class TarefaRepositoryTest {

    private fun criarRepository(scope: CoroutineScope): TarefaRepository {
        val sharedPrefs = mock(SharedPreferences::class.java)
        `when`(sharedPrefs.getString("lista", null)).thenReturn(null)

        val context = mock(Context::class.java)
        `when`(context.getSharedPreferences("tarefas", Context.MODE_PRIVATE)).thenReturn(sharedPrefs)

        val dataStore = DataStoreEmMemoria()
        return TarefaRepository(context, dataStore, TarefaDaoEmMemoria())
    }

    @Test
    fun testAdicionarTarefa() = runTest {
        val repository = criarRepository(backgroundScope)
        val titulo = "Comprar leite"
        val data = "2026-12-25"

        repository.adicionar(titulo, data)

        val tarefas = repository.tarefasFlow.first()
        assertEquals(1, tarefas.size)
        assertNotNull(tarefas[0].titulo)
        assertEquals(titulo, tarefas[0].titulo)
        assertEquals(data, tarefas[0].data)
    }

    @Test
    fun testEditarTarefa() = runTest {
        val repository = criarRepository(backgroundScope)
        repository.adicionar("Tarefa original", "2026-12-25")

        val novoTitulo = "Nova Tarefa"
        val novoData = "2027-01-01"
        repository.editar(1L, novoTitulo, novoData)

        val tarefas = repository.tarefasFlow.first()
        assertEquals(1, tarefas.size)
        assertEquals(novoTitulo, tarefas[0].titulo)
        assertEquals(novoData, tarefas[0].data)
    }

    @Test
    fun testAlternarConclusao() = runTest {
        val repository = criarRepository(backgroundScope)
        repository.adicionar("Nova Tarefa", "2026-12-25")

        repository.alternarConclusao(1L, true)

        val tarefas = repository.tarefasFlow.first()
        assertEquals(true, tarefas[0].concluida)
    }

    @Test
    fun testExcluirTarefa() = runTest {
        val repository = criarRepository(backgroundScope)
        repository.adicionar("Tarefa a excluir", "2026-12-25")
        repository.alternarConclusao(1L, true)

        repository.excluir(1L)

        val tarefas = repository.tarefasFlow.first()
        assertEquals(0, tarefas.size)
    }

    @Test
    fun testRestaurarTarefa() = runTest {
        val repository = criarRepository(backgroundScope)
        repository.adicionar("Original", "2026-12-25")
        repository.alternarConclusao(1L, true)

        val tarefaRestaurada = Tarefa(id = 99L, titulo = "Restaurada", data = "2027-03-01", concluida = false)
        repository.restaurar(tarefaRestaurada)

        val tarefas = repository.tarefasFlow.first()
        assertEquals(2, tarefas.size)
        assertTrue(tarefas.any { it.id == 99L && it.titulo == "Restaurada" })
    }

    @Test
    fun testAdicionarMuitasTarefas() = runTest {
        val repository = criarRepository(backgroundScope)
        val tarefasIniciais = listOf("1", "2", "3")

        for (titulo in tarefasIniciais) {
            repository.adicionar(titulo, null)
        }

        val tarefas = repository.tarefasFlow.first()
        assertEquals(3, tarefas.size)
        assertEquals(1L, tarefas[0].id)
        assertEquals(2L, tarefas[1].id)
        assertEquals(3L, tarefas[2].id)
    }

    @Test
    fun testDadosIlegiveis_naoSaoSobrescritos() = runTest {
        val chave = stringPreferencesKey("lista_json")
        val conteudoIlegivel = "[{\"id\":1,\"titulo\":\"Importante\""
        val dataStore = DataStoreEmMemoria()
        dataStore.edit { it[chave] = conteudoIlegivel }
        val repository = TarefaRepository(mock(Context::class.java), dataStore, TarefaDaoEmMemoria())

        mockStatic(Log::class.java).use {
            val falhaLeitura = runCatching { repository.tarefasFlow.first() }.exceptionOrNull()
            assertTrue(falhaLeitura is DadosIlegiveisException)

            listOf<suspend () -> Unit>(
                { repository.adicionar("Nova", null) },
                { repository.editar(1L, "Editada", null) },
                { repository.alternarConclusao(1L, true) },
                { repository.excluir(1L) },
                { repository.restaurar(Tarefa(id = 2L, titulo = "Restaurada")) }
            ).forEach { gravacao ->
                val falha = runCatching { gravacao() }.exceptionOrNull()
                assertTrue(falha is DadosIlegiveisException)
            }
        }

        assertEquals(conteudoIlegivel, dataStore.data.first()[chave])
    }

    @Test
    fun testDadosAntigosIlegiveis_naoViramListaVazia() = runTest {
        val sharedPrefs = mock(SharedPreferences::class.java)
        `when`(sharedPrefs.getString("lista", null)).thenReturn("[{\"id\":1")
        val context = mock(Context::class.java)
        `when`(context.getSharedPreferences("tarefas", Context.MODE_PRIVATE)).thenReturn(sharedPrefs)
        val dataStore = DataStoreEmMemoria()
        val repository = TarefaRepository(context, dataStore, TarefaDaoEmMemoria())

        mockStatic(Log::class.java).use {
            val falhaLeitura = runCatching { repository.tarefasFlow.first() }.exceptionOrNull()
            assertTrue(falhaLeitura is DadosIlegiveisException)

            val falhaGravacao = runCatching { repository.adicionar("Nova", null) }.exceptionOrNull()
            assertTrue(falhaGravacao is DadosIlegiveisException)
        }

        assertTrue(dataStore.data.first().asMap().isEmpty())
    }
}
