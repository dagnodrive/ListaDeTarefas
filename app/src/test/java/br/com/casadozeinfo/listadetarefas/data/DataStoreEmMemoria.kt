package br.com.casadozeinfo.listadetarefas.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * DataStore sem arquivo. O de arquivo, fora do Android, depende de a JVM conseguir renomear
 * por cima de um arquivo existente, o que falha no Windows em alguns JDKs.
 */
class DataStoreEmMemoria : DataStore<Preferences> {
    private val estado = MutableStateFlow(emptyPreferences())
    private val trava = Mutex()

    override val data: Flow<Preferences> = estado

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        trava.withLock {
            transform(estado.value).also { estado.value = it }
        }
}
