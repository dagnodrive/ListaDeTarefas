package br.com.casadozeinfo.listadetarefas.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "tarefas", indices = [Index("donoId")])
data class Tarefa(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val titulo: String,
    val data: String? = null,
    val concluida: Boolean = false,
    /** Conta dona da tarefa; 0 = salva antes das contas, ainda sem dono. */
    @ColumnInfo(defaultValue = "0") val donoId: Long = 0L
)
