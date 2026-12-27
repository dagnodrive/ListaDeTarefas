package com.exemplo.listadetarefas.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.exemplo.listadetarefas.model.DataUtils
import com.exemplo.listadetarefas.model.Tarefa
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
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
    private val dataStore: DataStore<Preferences>
) {
    constructor(context: Context) : this(context, context.dataStore)

    private val chaveLista = stringPreferencesKey("lista_json")
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /** Falha com [IOException] se os dados não puderem ser lidos, para não parecerem uma lista vazia. */
    val tarefasFlow: Flow<List<Tarefa>> = dataStore.data
        .map { prefs ->
            val salvo = prefs[chaveLista]
            if (salvo != null) {
                decodificarLista(salvo) ?: throw DadosIlegiveisException()
            } else {
                migrarLegadoSeExistir()
            }
        }

    suspend fun adicionar(titulo: String, data: String?) {
        atualizarLista { atual ->
            val proximoId = (atual.maxOfOrNull { it.id } ?: 0L) + 1L
            atual + Tarefa(id = proximoId, titulo = titulo, data = data, concluida = false)
        }
    }

    suspend fun editar(id: Long, titulo: String, data: String?) {
        atualizarLista { atual ->
            atual.map { tarefa ->
                if (tarefa.id == id) tarefa.copy(titulo = titulo, data = data) else tarefa
            }
        }
    }

    suspend fun alternarConclusao(id: Long, concluida: Boolean) {
        atualizarLista { atual ->
            atual.map { tarefa ->
                if (tarefa.id == id) tarefa.copy(concluida = concluida) else tarefa
            }
        }
    }

    suspend fun excluir(id: Long) {
        atualizarLista { atual ->
            atual.filterNot { it.id == id }
        }
    }

    suspend fun restaurar(tarefa: Tarefa) {
        atualizarLista { atual ->
            if (atual.any { it.id == tarefa.id }) atual else atual + tarefa
        }
    }

    private suspend fun atualizarLista(transform: (List<Tarefa>) -> List<Tarefa>) {
        dataStore.edit { prefs ->
            val salvo = prefs[chaveLista]
            val atual = if (salvo != null) {
                // Dados ilegíveis não podem ser substituídos: a alteração é descartada.
                decodificarLista(salvo) ?: throw DadosIlegiveisException()
            } else {
                migrarLegadoSeExistir()
            }
            val novaLista = transform(atual)
            prefs[chaveLista] = json.encodeToString(novaLista)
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
