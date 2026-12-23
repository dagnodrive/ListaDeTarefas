package com.exemplo.listadetarefas.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.exemplo.listadetarefas.data.TarefaRepository
import com.exemplo.listadetarefas.model.Tarefa
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
    val tarefaParaExcluir: Tarefa? = null
)

private data class ControlesUi(
    val filtro: FiltroTarefas = FiltroTarefas.TODAS,
    val termoBusca: String = "",
    val exibirDialogoEdicao: Boolean = false,
    val tarefaEmEdicao: Tarefa? = null,
    val tarefaParaExcluir: Tarefa? = null
)

class TarefaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TarefaRepository(application.applicationContext)
    private val controles = MutableStateFlow(ControlesUi())
    private var ultimaTarefaExcluida: Tarefa? = null

    val uiState: StateFlow<TarefaUiState> = combine(
        repository.tarefasFlow,
        controles
    ) { todasTarefas, estadoControles ->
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
            tarefaParaExcluir = estadoControles.tarefaParaExcluir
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
        fecharDialogoEdicao()
        viewModelScope.launch {
            if (emEdicao == null) {
                repository.adicionar(tituloLimpo, data)
            } else {
                repository.editar(emEdicao.id, tituloLimpo, data)
            }
        }
    }

    fun alternarConclusao(tarefa: Tarefa, concluida: Boolean) {
        viewModelScope.launch {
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
        ultimaTarefaExcluida = tarefa
        controles.update { it.copy(tarefaParaExcluir = null) }
        viewModelScope.launch {
            repository.excluir(tarefa.id)
        }
    }

    fun desfazerExclusao() {
        val tarefa = ultimaTarefaExcluida ?: return
        ultimaTarefaExcluida = null
        viewModelScope.launch {
            repository.restaurar(tarefa)
        }
    }
}
