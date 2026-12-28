package br.com.casadozeinfo.listadetarefas.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import br.com.casadozeinfo.listadetarefas.R
import br.com.casadozeinfo.listadetarefas.data.TarefaDao
import br.com.casadozeinfo.listadetarefas.data.TarefaDaoEmMemoria
import br.com.casadozeinfo.listadetarefas.data.TarefaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockStatic

@OptIn(ExperimentalCoroutinesApi::class)
class TarefaViewModelTest {

    @Before
    fun prepararMain() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun restaurarMain() {
        Dispatchers.resetMain()
    }

    @Test
    fun falhaAoGravar_mostraErroSemFecharOApp() {
        verificarErro(salvo = "[]", esperado = R.string.erro_gravar)
    }

    @Test
    fun dadosIlegiveis_mostraErroProprio() {
        verificarErro(salvo = "{x", esperado = R.string.erro_dados_ilegiveis)
    }

    @Test
    fun dadosIlegiveis_sinalizaFalhaDeLeituraAoAbrir() = runTest {
        val preferencias = preferencesOf(stringPreferencesKey("lista_json") to "{x")
        val dataStore = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = flowOf(preferencias)

            override suspend fun updateData(
                transform: suspend (t: Preferences) -> Preferences
            ): Preferences = transform(preferencias)
        }

        mockStatic(Log::class.java).use {
            val viewModel = criarViewModel(dataStore)

            assertTrue(viewModel.uiState.value.falhaLeitura)
        }
    }

    @Test
    fun excluir_mantemOAvisoPendenteEDesfazerRestaura() = comTarefaSalva { viewModel ->
        val tarefa = viewModel.uiState.value.tarefasVisiveis.single()

        viewModel.solicitarExclusao(tarefa)
        viewModel.confirmarExclusao()
        assertEquals(tarefa, viewModel.uiState.value.tarefaExcluida)
        assertTrue(viewModel.uiState.value.tarefasVisiveis.isEmpty())

        viewModel.desfazerExclusao()
        assertNull(viewModel.uiState.value.tarefaExcluida)
        assertEquals(listOf(tarefa), viewModel.uiState.value.tarefasVisiveis)
    }

    @Test
    fun avisoEncerrado_naoPermiteMaisDesfazer() = comTarefaSalva { viewModel ->
        viewModel.solicitarExclusao(viewModel.uiState.value.tarefasVisiveis.single())
        viewModel.confirmarExclusao()

        viewModel.avisoExclusaoEncerrado()
        viewModel.desfazerExclusao()

        assertNull(viewModel.uiState.value.tarefaExcluida)
        assertTrue(viewModel.uiState.value.tarefasVisiveis.isEmpty())
    }

    @Test
    fun falhaAoExcluir_naoOfereceDesfazer() = runTest {
        val dao = TarefaDaoEmMemoria()
        mockStatic(Log::class.java).use {
            val viewModel = criarViewModel(comDados(UMA_TAREFA), dao)
            val tarefa = viewModel.uiState.value.tarefasVisiveis.single()
            dao.falharAoGravar = true

            viewModel.solicitarExclusao(tarefa)
            viewModel.confirmarExclusao()

            assertNull(viewModel.uiState.value.tarefaExcluida)
            assertEquals(R.string.erro_gravar, viewModel.uiState.value.mensagemErro)
        }
    }

    /** Executa [teste] com um banco em memória que já contém uma tarefa. */
    private fun comTarefaSalva(teste: (TarefaViewModel) -> Unit) = runTest {
        mockStatic(Log::class.java).use {
            teste(criarViewModel(comDados(UMA_TAREFA)))
        }
    }

    /** Armazenamento anterior ao banco, contendo [salvo]. */
    private fun comDados(salvo: String): DataStore<Preferences> =
        object : DataStore<Preferences> {
            override val data: Flow<Preferences> =
                flowOf(preferencesOf(stringPreferencesKey("lista_json") to salvo))

            override suspend fun updateData(
                transform: suspend (t: Preferences) -> Preferences
            ): Preferences = error("O armazenamento anterior não deve ser gravado")
        }

    private fun TestScope.criarViewModel(
        dataStore: DataStore<Preferences>,
        dao: TarefaDao = TarefaDaoEmMemoria()
    ): TarefaViewModel {
        val repository = TarefaRepository(mock(Context::class.java), dataStore, dao)
        val viewModel = TarefaViewModel(mock(Application::class.java), repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        return viewModel
    }

    private fun verificarErro(salvo: String, esperado: Int) = runTest {
        val dao = TarefaDaoEmMemoria().apply { falharAoGravar = true }

        mockStatic(Log::class.java).use {
            val viewModel = criarViewModel(comDados(salvo), dao)

            viewModel.salvarTarefa("Nova", null)
            assertEquals(esperado, viewModel.uiState.value.mensagemErro)

            viewModel.erroExibido()
            assertNull(viewModel.uiState.value.mensagemErro)
        }
    }

    private companion object {
        const val UMA_TAREFA = "[{\"id\":1,\"titulo\":\"A\"}]"
    }
}
