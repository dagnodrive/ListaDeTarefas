package br.com.casadozeinfo.listadetarefas.data

import android.database.sqlite.SQLiteException
import br.com.casadozeinfo.listadetarefas.model.Tarefa
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import org.mockito.Mockito.mock

/** DAO sem banco, para testar o repositório na JVM. As consultas SQL não são exercitadas aqui. */
class TarefaDaoEmMemoria : TarefaDao {
    private val tarefas = MutableStateFlow(emptyList<Tarefa>())
    private var importou = false
    private var ultimoId = 0L
    var falharAoGravar = false

    override fun observar(donoId: Long): Flow<List<Tarefa>> =
        tarefas.map { lista -> lista.filter { it.donoId == donoId } }

    /** Aqui a primeira conta é sempre a de id 1. */
    override suspend fun adotarSemDono() {
        tarefas.value = tarefas.value.map { if (it.donoId == 0L) it.copy(donoId = 1L) else it }
    }

    override suspend fun jaImportou() = importou

    override suspend fun inserir(tarefa: Tarefa) = alterar { atual ->
        val id = if (tarefa.id == 0L) ultimoId + 1 else tarefa.id
        ultimoId = maxOf(ultimoId, id)
        if (atual.any { it.id == id }) atual else (atual + tarefa.copy(id = id)).sortedBy { it.id }
    }

    override suspend fun marcarImportacao(importacao: Importacao) {
        importou = true
    }

    override suspend fun editar(id: Long, donoId: Long, titulo: String, data: String?) = alterar { atual ->
        atual.map { if (it.id == id && it.donoId == donoId) it.copy(titulo = titulo, data = data) else it }
    }

    override suspend fun alternarConclusao(id: Long, donoId: Long, concluida: Boolean) = alterar { atual ->
        atual.map { if (it.id == id && it.donoId == donoId) it.copy(concluida = concluida) else it }
    }

    override suspend fun excluir(id: Long, donoId: Long) = alterar { atual -> atual.filterNot { it.id == id && it.donoId == donoId } }

    private fun alterar(transform: (List<Tarefa>) -> List<Tarefa>) {
        if (falharAoGravar) throw mock(SQLiteException::class.java)
        tarefas.value = transform(tarefas.value)
    }
}