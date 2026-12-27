package com.exemplo.listadetarefas.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.exemplo.listadetarefas.R
import com.exemplo.listadetarefas.data.TarefaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
import java.io.IOException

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
            val repository = TarefaRepository(mock(Context::class.java), dataStore)
            val viewModel = TarefaViewModel(mock(Application::class.java), repository)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.uiState.collect()
            }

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
        val preferencias = preferencesOf(
            stringPreferencesKey("lista_json") to "[{\"id\":1,\"titulo\":\"A\"}]"
        )
        val dataStore = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = flowOf(preferencias)

            override suspend fun updateData(
                transform: suspend (t: Preferences) -> Preferences
            ): Preferences = throw IOException("disco indisponível")
        }

        mockStatic(Log::class.java).use {
            val viewModel = criarViewModel(dataStore)
            viewModel.solicitarExclusao(viewModel.uiState.value.tarefasVisiveis.single())
            viewModel.confirmarExclusao()

            assertNull(viewModel.uiState.value.tarefaExcluida)
            assertEquals(R.string.erro_gravar, viewModel.uiState.value.mensagemErro)
        }
    }

    /** Executa [teste] com um DataStore em memória que já contém uma tarefa. */
    private fun comTarefaSalva(teste: (TarefaViewModel) -> Unit) = runTest {
        val estado = MutableStateFlow(
            preferencesOf(stringPreferencesKey("lista_json") to "[{\"id\":1,\"titulo\":\"A\"}]")
        )
        val dataStore = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = estado

            override suspend fun updateData(
                transform: suspend (t: Preferences) -> Preferences
            ): Preferences = transform(estado.value).also { estado.value = it }
        }

        mockStatic(Log::class.java).use {
            teste(criarViewModel(dataStore))
        }
    }

    private fun TestScope.criarViewModel(dataStore: DataStore<Preferences>): TarefaViewModel {
        val repository = TarefaRepository(mock(Context::class.java), dataStore)
        val viewModel = TarefaViewModel(mock(Application::class.java), repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        return viewModel
    }

    /** O DataStore falso lê [salvo] e falha com IOException se a gravação chegar ao disco. */
    private fun verificarErro(salvo: String, esperado: Int) = runTest {
        val preferencias = preferencesOf(stringPreferencesKey("lista_json") to salvo)
        val dataStore = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = flowOf(preferencias)

            override suspend fun updateData(
                transform: suspend (t: Preferences) -> Preferences
            ): Preferences {
                transform(preferencias)
                throw IOException("disco indisponível")
            }
        }

        mockStatic(Log::class.java).use {
            val repository = TarefaRepository(mock(Context::class.java), dataStore)
            val viewModel = TarefaViewModel(mock(Application::class.java), repository)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.uiState.collect()
            }

            viewModel.salvarTarefa("Nova", null)
            assertEquals(esperado, viewModel.uiState.value.mensagemErro)

            viewModel.erroExibido()
            assertNull(viewModel.uiState.value.mensagemErro)
        }
    }
}
