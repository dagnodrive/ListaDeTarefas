package br.com.casadozeinfo.listadetarefas.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Tema { SISTEMA, CLARO, ESCURO }

/** Ajustes do aparelho: valem para todas as contas e também para a tela de entrada. */
private val Context.ajustes by preferencesDataStore(name = "ajustes")
private val chaveTema = stringPreferencesKey("tema")

class TemaViewModel(application: Application) : AndroidViewModel(application) {

    val tema: StateFlow<Tema> = application.ajustes.data
        .map { prefs -> Tema.entries.find { it.name == prefs[chaveTema] } ?: Tema.SISTEMA }
        .catch { e ->
            Log.e("TemaViewModel", "Falha ao ler o tema", e)
            emit(Tema.SISTEMA)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Tema.SISTEMA)

    fun escolher(tema: Tema) {
        viewModelScope.launch {
            try {
                getApplication<Application>().ajustes.edit { it[chaveTema] = tema.name }
            } catch (e: IOException) {
                Log.e("TemaViewModel", "Falha ao gravar o tema", e)
            }
        }
    }
}
