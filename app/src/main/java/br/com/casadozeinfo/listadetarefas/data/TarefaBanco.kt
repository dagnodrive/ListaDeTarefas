package br.com.casadozeinfo.listadetarefas.data

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import br.com.casadozeinfo.listadetarefas.model.Tarefa

@Database(
    entities = [Tarefa::class, Importacao::class, Usuario::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)]
)
abstract class TarefaBanco : RoomDatabase() {
    abstract fun tarefaDao(): TarefaDao
    abstract fun usuarioDao(): UsuarioDao

    companion object {
        @Volatile
        private var instancia: TarefaBanco? = null

        fun obter(context: Context): TarefaBanco = instancia ?: synchronized(this) {
            instancia ?: Room.databaseBuilder(
                context.applicationContext,
                TarefaBanco::class.java,
                "tarefas.db"
            ).build().also { instancia = it }
        }
    }
}
