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
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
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
