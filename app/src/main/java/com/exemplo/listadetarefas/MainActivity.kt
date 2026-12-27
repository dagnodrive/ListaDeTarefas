package com.exemplo.listadetarefas

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.exemplo.listadetarefas.data.TarefaRepository
import com.exemplo.listadetarefas.ui.ContaViewModel
import com.exemplo.listadetarefas.ui.DialogoConfiguracoes
import com.exemplo.listadetarefas.ui.DialogoExcluirConta
import com.exemplo.listadetarefas.ui.DialogoTrocarSenha
import com.exemplo.listadetarefas.ui.ListaDeTarefasScreen
import com.exemplo.listadetarefas.ui.MenuLateral
import com.exemplo.listadetarefas.ui.TarefaViewModel
import com.exemplo.listadetarefas.ui.TelaLogin
import com.exemplo.listadetarefas.ui.Tema
import com.exemplo.listadetarefas.ui.TemaViewModel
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
            val ajustes: TemaViewModel = viewModel()
            val tema by ajustes.tema.collectAsStateWithLifecycle()
            val escuro = when (tema) {
                Tema.SISTEMA -> isSystemInDarkTheme()
                Tema.CLARO -> false
                Tema.ESCURO -> true
            }
            // Os ícones das barras do sistema acompanham o tema do app, não o do aparelho.
            DisposableEffect(escuro) {
                val barras = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { escuro }
                enableEdgeToEdge(statusBarStyle = barras, navigationBarStyle = barras)
                onDispose {}
            }
            ListaDeTarefasTheme(darkTheme = escuro) {
                App(tema, ajustes::escolher)
            }
        }
    }
}

@Composable
private fun MainActivity.App(tema: Tema, onEscolherTema: (Tema) -> Unit) {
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
        var configurando by rememberSaveable { mutableStateOf(false) }
        MenuLateral(
            nomeUsuario = usuario.nome,
            onConfiguracoes = { configurando = true },
            onTrocarSenha = contas::pedirTrocaDeSenha,
            onExcluirConta = contas::pedirExclusao,
            onSair = contas::sair
        ) { abrirMenu ->
            ListaDeTarefasScreen(tarefas, abrirMenu)
        }
        if (configurando) {
            DialogoConfiguracoes(tema, onEscolherTema) { configurando = false }
        }
        if (conta.trocandoSenha) {
            DialogoTrocarSenha(conta, contas::trocarSenha, contas::fecharTrocaDeSenha)
        }
        if (conta.excluindo) {
            DialogoExcluirConta(conta, contas::confirmarExclusao, contas::cancelarExclusao)
        }
    }
}
