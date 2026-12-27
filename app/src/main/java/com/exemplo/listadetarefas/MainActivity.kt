package com.exemplo.listadetarefas

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.exemplo.listadetarefas.data.TarefaRepository
import com.exemplo.listadetarefas.ui.ContaViewModel
import com.exemplo.listadetarefas.ui.DialogoExcluirConta
import com.exemplo.listadetarefas.ui.ListaDeTarefasScreen
import com.exemplo.listadetarefas.ui.TarefaViewModel
import com.exemplo.listadetarefas.ui.TelaLogin
import com.exemplo.listadetarefas.ui.theme.ListaDeTarefasTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val ptBr = Locale.forLanguageTag("pt-BR")
        Locale.setDefault(ptBr)
        val config = Configuration(newBase.resources.configuration).apply {
            setLocale(ptBr)
            setLayoutDirection(ptBr)
        }
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ListaDeTarefasTheme {
                App()
            }
        }
    }
}

@Composable
private fun MainActivity.App() {
    val contas: ContaViewModel = viewModel()
    val conta by contas.uiState.collectAsStateWithLifecycle()
    val usuario = conta.usuario

    if (usuario == null) {
        TelaLogin(conta, contas::confirmar, contas::alternarModo)
    } else {
        // A chave por conta impede que um usuário veja o estado deixado por outro.
        val tarefas = viewModel(key = "tarefas-${usuario.id}") {
            TarefaViewModel(application, TarefaRepository(applicationContext, usuario.id))
        }
        ListaDeTarefasScreen(tarefas, usuario.nome, contas::sair, contas::pedirExclusao)
        if (conta.excluindo) {
            DialogoExcluirConta(conta, contas::confirmarExclusao, contas::cancelarExclusao)
        }
    }
}
