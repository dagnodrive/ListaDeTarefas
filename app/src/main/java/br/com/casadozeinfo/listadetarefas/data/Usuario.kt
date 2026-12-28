package br.com.casadozeinfo.listadetarefas.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction

/** A senha não é guardada: só o resultado de derivá-la com o sal. */
@Entity(tableName = "usuarios", indices = [Index("nome", unique = true)])
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nome: String,
    val sal: String,
    val hash: String,
    val algoritmo: String
)

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuarios WHERE nome = :nome")
    suspend fun buscar(nome: String): Usuario?

    @Insert
    suspend fun inserir(usuario: Usuario): Long

    @Query("UPDATE usuarios SET sal = :sal, hash = :hash, algoritmo = :algoritmo WHERE id = :id")
    suspend fun atualizarSenha(id: Long, sal: String, hash: String, algoritmo: String)

    @Query("DELETE FROM tarefas WHERE donoId = :id")
    suspend fun excluirTarefas(id: Long)

    @Query("DELETE FROM usuarios WHERE id = :id")
    suspend fun excluir(id: Long)

    /** Numa só transação, para não sobrarem tarefas sem dono. */
    @Transaction
    suspend fun excluirComTarefas(id: Long) {
        excluirTarefas(id)
        excluir(id)
    }
}
