package br.com.casadozeinfo.listadetarefas.ui

import android.app.Application
import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.casadozeinfo.listadetarefas.R
import br.com.casadozeinfo.listadetarefas.data.ContaRepository
import br.com.casadozeinfo.listadetarefas.data.TarefaBanco
import br.com.casadozeinfo.listadetarefas.data.Usuario
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContaUiState(
    /** Fica só na memória: ao reabrir o app, a senha é pedida de novo. */
    val usuario: Usuario? = null,
    val criandoConta: Boolean = false,
    val ocupado: Boolean = false,
    /** A confirmação de exclusão da conta está aberta. */
    val excluindo: Boolean = false,
    /** O diálogo de troca de senha está aberto. */
    val trocandoSenha: Boolean = false,
    val senhaTrocada: Boolean = false,
    @StringRes val erro: Int? = null
)

class ContaViewModel internal constructor(
    application: Application,
    private val repository: ContaRepository
) : AndroidViewModel(application) {

    constructor(application: Application) :
        this(application, ContaRepository(TarefaBanco.obter(application).usuarioDao()))

    private val estado = MutableStateFlow(ContaUiState())
    val uiState = estado.asStateFlow()

    fun alternarModo() {
        estado.update { it.copy(criandoConta = !it.criandoConta, erro = null) }
    }

    fun confirmar(nome: String, senha: String, confirmacao: String) {
        val atual = estado.value
        if (atual.ocupado) return
        val problema = when {
            nome.isBlank() || senha.isEmpty() -> R.string.erro_campos_vazios
            atual.criandoConta && senha.length < TAMANHO_MINIMO -> R.string.erro_senha_curta
            atual.criandoConta && senha != confirmacao -> R.string.erro_senhas_diferentes
            else -> null
        }
        if (problema != null) {
            estado.update { it.copy(erro = problema) }
            return
        }
        estado.update { it.copy(ocupado = true, erro = null) }
        viewModelScope.launch {
            try {
                val usuario = if (atual.criandoConta) {
                    repository.cadastrar(nome, senha)
                } else {
                    repository.entrar(nome, senha)
                }
                val falha = if (atual.criandoConta) {
                    R.string.erro_usuario_existente
                } else {
                    R.string.erro_login
                }
                estado.value = if (usuario != null) {
                    ContaUiState(usuario = usuario)
                } else {
                    atual.copy(erro = falha)
                }
            } catch (e: IOException) {
                Log.e("ContaViewModel", "Falha ao acessar as contas", e)
                estado.value = atual.copy(erro = R.string.erro_contas)
            }
        }
    }

    fun sair() {
        estado.value = ContaUiState()
    }

    fun pedirExclusao() {
        estado.update { it.copy(excluindo = true, erro = null) }
    }

    fun cancelarExclusao() {
        estado.update { if (it.ocupado) it else it.copy(excluindo = false, erro = null) }
    }

    fun confirmarExclusao(senha: String) {
        val atual = estado.value
        val usuario = atual.usuario ?: return
        if (atual.ocupado) return
        estado.update { it.copy(ocupado = true, erro = null) }
        viewModelScope.launch {
            try {
                estado.value = if (repository.excluir(usuario, senha)) {
                    ContaUiState()
                } else {
                    atual.copy(erro = R.string.erro_senha_incorreta)
                }
            } catch (e: IOException) {
                Log.e("ContaViewModel", "Falha ao excluir a conta", e)
                estado.value = atual.copy(erro = R.string.erro_contas)
            }
        }
    }

    fun pedirTrocaDeSenha() {
        estado.update { it.copy(trocandoSenha = true, senhaTrocada = false, erro = null) }
    }

    fun fecharTrocaDeSenha() {
        estado.update {
            if (it.ocupado) it else it.copy(trocandoSenha = false, senhaTrocada = false, erro = null)
        }
    }

    fun trocarSenha(senhaAtual: String, nova: String, confirmacao: String) {
        val atual = estado.value
        val usuario = atual.usuario ?: return
        if (atual.ocupado) return
        val problema = when {
            nova.length < TAMANHO_MINIMO -> R.string.erro_senha_curta
            nova != confirmacao -> R.string.erro_senhas_diferentes
            else -> null
        }
        if (problema != null) {
            estado.update { it.copy(erro = problema) }
            return
        }
        estado.update { it.copy(ocupado = true, erro = null) }
        viewModelScope.launch {
            try {
                estado.value = if (repository.trocarSenha(usuario, senhaAtual, nova)) {
                    atual.copy(senhaTrocada = true, erro = null)
                } else {
                    atual.copy(erro = R.string.erro_senha_incorreta)
                }
            } catch (e: IOException) {
                Log.e("ContaViewModel", "Falha ao trocar a senha", e)
                estado.value = atual.copy(erro = R.string.erro_contas)
            }
        }
    }

    private companion object {
        const val TAMANHO_MINIMO = 6
    }
}
