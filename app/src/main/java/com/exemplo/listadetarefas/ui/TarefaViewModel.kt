package com.exemplo.listadetarefas.ui

import android.app.Application
import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.exemplo.listadetarefas.R
import com.exemplo.listadetarefas.data.DadosIlegiveisException
import com.exemplo.listadetarefas.data.TarefaRepository
import com.exemplo.listadetarefas.model.DataUtils
import com.exemplo.listadetarefas.model.Tarefa
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

enum class FiltroTarefas {
    TODAS,
    PENDENTES,
    CONCLUIDAS
}

data class TarefaUiState(
    val tarefasVisiveis: List<Tarefa> = emptyList(),
    val totalTarefas: Int = 0,
    val totalPendentes: Int = 0,
    val filtro: FiltroTarefas = FiltroTarefas.TODAS,
    val termoBusca: String = "",
    val exibirDialogoEdicao: Boolean = false,
    val tarefaEmEdicao: Tarefa? = null,
    val tarefaParaExcluir: Tarefa? = null,
    @StringRes val mensagemErro: Int? = null,
    val falhaLeitura: Boolean = false,
    /** Tarefa recém-excluída, mantida enquanto o aviso com Desfazer estiver pendente. */
    val tarefaExcluida: Tarefa? = null
)

private data class Leitura(
    val tarefas: List<Tarefa>,
    val falhou: Boolean = false
)

private data class ControlesUi(
    val filtro: FiltroTarefas = FiltroTarefas.TODAS,
    val termoBusca: String = "",
    val exibirDialogoEdicao: Boolean = false,
    val tarefaEmEdicao: Tarefa? = null,
    val tarefaParaExcluir: Tarefa? = null,
    @StringRes val mensagemErro: Int? = null,
    val tarefaExcluida: Tarefa? = null
)

class TarefaViewModel internal constructor(
    application: Application,
    private val repository: TarefaRepository
) : AndroidViewModel(application) {

    constructor(application: Application) :
        this(application, TarefaRepository(application.applicationContext))

    private val controles = MutableStateFlow(ControlesUi())

    private val leitura = repository.tarefasFlow
        .map { Leitura(it) }
        .catch { e ->
            Log.e("TarefaViewModel", "Falha ao ler tarefas", e)
            emit(Leitura(emptyList(), falhou = true))
        }

    val uiState: StateFlow<TarefaUiState> = combine(
        leitura,
        controles
    ) { (todasTarefas, falhaLeitura), estadoControles ->
        val ordenadas = todasTarefas.sortedWith(
            compareBy<Tarefa> { it.data == null }
                .thenBy { it.data }
                .thenBy { it.id }
        )
        val busca = estadoControles.termoBusca.trim()
        val filtradas = ordenadas.filter { tarefa ->
            val passaFiltro = when (estadoControles.filtro) {
                FiltroTarefas.TODAS -> true
                FiltroTarefas.PENDENTES -> !tarefa.concluida
                FiltroTarefas.CONCLUIDAS -> tarefa.concluida
            }
            val passaBusca = busca.isEmpty() || tarefa.titulo.contains(busca, ignoreCase = true)
            passaFiltro && passaBusca
        }

        TarefaUiState(
            tarefasVisiveis = filtradas,
            totalTarefas = todasTarefas.size,
            totalPendentes = todasTarefas.count { !it.concluida },
            filtro = estadoControles.filtro,
            termoBusca = estadoControles.termoBusca,
            exibirDialogoEdicao = estadoControles.exibirDialogoEdicao,
            tarefaEmEdicao = estadoControles.tarefaEmEdicao,
            tarefaParaExcluir = estadoControles.tarefaParaExcluir,
            mensagemErro = estadoControles.mensagemErro,
            falhaLeitura = falhaLeitura,
            tarefaExcluida = estadoControles.tarefaExcluida
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TarefaUiState()
    )

    fun alterarFiltro(filtro: FiltroTarefas) {
        controles.update { it.copy(filtro = filtro) }
    }

    fun alterarBusca(termo: String) {
        controles.update { it.copy(termoBusca = termo) }
    }

    fun abrirDialogoNovaTarefa() {
        controles.update {
            it.copy(exibirDialogoEdicao = true, tarefaEmEdicao = null)
        }
    }

    fun abrirDialogoEditarTarefa(tarefa: Tarefa) {
        controles.update {
            it.copy(exibirDialogoEdicao = true, tarefaEmEdicao = tarefa)
        }
    }

    fun fecharDialogoEdicao() {
        controles.update {
            it.copy(exibirDialogoEdicao = false, tarefaEmEdicao = null)
        }
    }

    fun salvarTarefa(titulo: String, data: String?) {
        val tituloLimpo = titulo.trim()
        if (tituloLimpo.isEmpty()) return
        val emEdicao = controles.value.tarefaEmEdicao
        if (emEdicao == null && DataUtils.ehDataAnteriorAHoje(data)) return
        fecharDialogoEdicao()
        gravar {
            if (emEdicao == null) {
                repository.adicionar(tituloLimpo, data)
            } else {
                repository.editar(emEdicao.id, tituloLimpo, data)
            }
        }
    }

    fun alternarConclusao(tarefa: Tarefa, concluida: Boolean) {
        gravar {
            repository.alternarConclusao(tarefa.id, concluida)
        }
    }

    fun solicitarExclusao(tarefa: Tarefa) {
        controles.update { it.copy(tarefaParaExcluir = tarefa) }
    }

    fun cancelarExclusao() {
        controles.update { it.copy(tarefaParaExcluir = null) }
    }

    fun confirmarExclusao() {
        val tarefa = controles.value.tarefaParaExcluir ?: return
        controles.update { it.copy(tarefaParaExcluir = null) }
        gravar {
            repository.excluir(tarefa.id)
            controles.update { it.copy(tarefaExcluida = tarefa) }
        }
    }

    fun desfazerExclusao() {
        val tarefa = controles.value.tarefaExcluida ?: return
        avisoExclusaoEncerrado()
        gravar {
            repository.restaurar(tarefa)
        }
    }

    fun avisoExclusaoEncerrado() {
        controles.update { it.copy(tarefaExcluida = null) }
    }

    fun erroExibido() {
        controles.update { it.copy(mensagemErro = null) }
    }

    private fun gravar(operacao: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                operacao()
            } catch (e: DadosIlegiveisException) {
                informarErro(R.string.erro_dados_ilegiveis, e)
            } catch (e: IOException) {
                informarErro(R.string.erro_gravar, e)
            }
        }
    }

    private fun informarErro(@StringRes mensagem: Int, causa: IOException) {
        Log.e("TarefaViewModel", "Falha ao gravar tarefas", causa)
        controles.update { it.copy(mensagemErro = mensagem) }
    }
}
