package br.com.casadozeinfo.listadetarefas.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import br.com.casadozeinfo.listadetarefas.model.DataUtils
import br.com.casadozeinfo.listadetarefas.model.Tarefa
import kotlinx.coroutines.flow.Flow
import android.database.sqlite.SQLiteException
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.json.JSONArray
import org.json.JSONException
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tarefas_prefs")

/** Os dados salvos existem, mas não podem ser lidos; nada é gravado por cima deles. */
class DadosIlegiveisException : IOException("Dados salvos ilegíveis")

class TarefaRepository internal constructor(
    private val context: Context,
    private val dataStore: DataStore<Preferences>,
    private val dao: TarefaDao,
    private val donoId: Long = 1L
) {
    constructor(context: Context, donoId: Long) :
        this(context, context.dataStore, TarefaBanco.obter(context).tarefaDao(), donoId)

    private val chaveLista = stringPreferencesKey("lista_json")
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private val travaImportacao = Mutex()
    private var importado = false

    /** Falha com [IOException] se os dados não puderem ser lidos, para não parecerem uma lista vazia. */
    val tarefasFlow: Flow<List<Tarefa>> = flow {
        garantirImportacao()
        emitAll(dao.observar(donoId))
    }

    suspend fun adicionar(titulo: String, data: String?) = gravar {
        dao.inserir(Tarefa(id = 0L, titulo = titulo, data = data, donoId = donoId))
    }

    suspend fun editar(id: Long, titulo: String, data: String?) = gravar {
        dao.editar(id, donoId, titulo, data)
    }

    suspend fun alternarConclusao(id: Long, concluida: Boolean) = gravar {
        dao.alternarConclusao(id, donoId, concluida)
    }

    suspend fun excluir(id: Long) = gravar {
        dao.excluir(id, donoId)
    }

    suspend fun restaurar(tarefa: Tarefa) = gravar {
        dao.inserir(tarefa.copy(donoId = donoId))
    }

    private suspend fun gravar(alteracao: suspend () -> Unit) {
        // Sem a importação concluída, nada é gravado: os dados antigos ficariam para trás.
        garantirImportacao()
        try {
            alteracao()
        } catch (e: SQLiteException) {
            throw IOException("Falha ao gravar no banco", e)
        }
    }

    /** Traz para o banco, uma única vez, o que foi salvo antes dele. Os originais são mantidos. */
    private suspend fun garantirImportacao() = travaImportacao.withLock {
        if (importado) return@withLock
        try {
            if (!dao.jaImportou()) dao.importar(lerArmazenamentoAnterior())
            dao.adotarSemDono()
        } catch (e: SQLiteException) {
            throw IOException("Falha ao abrir o banco", e)
        }
        importado = true
    }

    private suspend fun lerArmazenamentoAnterior(): List<Tarefa> {
        val salvo = dataStore.data.first()[chaveLista]
        return if (salvo != null) {
            decodificarLista(salvo) ?: throw DadosIlegiveisException()
        } else {
            migrarLegadoSeExistir()
        }
    }

    private fun decodificarLista(conteudo: String): List<Tarefa>? {
        return try {
            json.decodeFromString<List<Tarefa>>(conteudo)
                .mapNotNull { tarefa ->
                    val tituloLimpo = tarefa.titulo.trim()
                    if (tituloLimpo.isEmpty()) return@mapNotNull null
                    val dataValida = tarefa.data?.takeIf { DataUtils.parseDataInterna(it) != null }
                    tarefa.copy(titulo = tituloLimpo, data = dataValida)
                }
        } catch (e: SerializationException) {
            Log.e(TAG, "Falha ao desserializar tarefas", e)
            null
        }
    }

    private fun migrarLegadoSeExistir(): List<Tarefa> {
        val prefsLegado = context.getSharedPreferences("tarefas", Context.MODE_PRIVATE)
        val jsonLegado = prefsLegado.getString("lista", null) ?: return emptyList()
        return try {
            val array = JSONArray(jsonLegado)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    val titulo = item.optString("titulo").trim()
                    if (titulo.isEmpty()) continue
                    val data = if (item.isNull("data")) {
                        null
                    } else {
                        item.optString("data").takeIf { DataUtils.parseDataInterna(it) != null }
                    }
                    add(
                        Tarefa(
                            id = item.optLong("id", (i + 1).toLong()),
                            titulo = titulo,
                            data = data,
                            concluida = item.optBoolean("concluida", false)
                        )
                    )
                }
            }
        } catch (e: JSONException) {
            Log.e(TAG, "Falha ao migrar lista legada de SharedPreferences", e)
            // Uma lista vazia aqui seria gravada por cima e esconderia os dados antigos.
            throw DadosIlegiveisException()
        }
    }

    private companion object {
        const val TAG = "TarefaRepository"
    }
}
