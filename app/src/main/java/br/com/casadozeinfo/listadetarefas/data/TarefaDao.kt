package br.com.casadozeinfo.listadetarefas.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import br.com.casadozeinfo.listadetarefas.model.Tarefa
import kotlinx.coroutines.flow.Flow

/** Registra que as tarefas do armazenamento anterior já foram trazidas para o banco. */
@Entity(tableName = "importacao")
data class Importacao(@PrimaryKey val id: Int = 1)

@Dao
interface TarefaDao {
    @Query("SELECT * FROM tarefas WHERE donoId = :donoId ORDER BY id")
    fun observar(donoId: Long): Flow<List<Tarefa>>

    @Query("SELECT COUNT(*) > 0 FROM importacao")
    suspend fun jaImportou(): Boolean

    /** Ignora a tarefa se o id já existir. Com id 0, o banco gera um novo. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserir(tarefa: Tarefa)

    @Insert
    suspend fun marcarImportacao(importacao: Importacao)

    @Query("UPDATE tarefas SET titulo = :titulo, data = :data WHERE id = :id AND donoId = :donoId")
    suspend fun editar(id: Long, donoId: Long, titulo: String, data: String?)

    @Query("UPDATE tarefas SET concluida = :concluida WHERE id = :id AND donoId = :donoId")
    suspend fun alternarConclusao(id: Long, donoId: Long, concluida: Boolean)

    @Query("DELETE FROM tarefas WHERE id = :id AND donoId = :donoId")
    suspend fun excluir(id: Long, donoId: Long)

    /** Entrega à primeira conta criada as tarefas salvas antes de existirem contas. */
    @Query(
        "UPDATE tarefas SET donoId = (SELECT MIN(id) FROM usuarios) " +
            "WHERE donoId = 0 AND EXISTS (SELECT 1 FROM usuarios)"
    )
    suspend fun adotarSemDono()

    /** Numa só transação: ou tudo é importado e marcado, ou nada muda. */
    @Transaction
    suspend fun importar(tarefas: List<Tarefa>) {
        if (jaImportou()) return
        tarefas.forEach { inserir(it) }
        marcarImportacao(Importacao())
    }
}
