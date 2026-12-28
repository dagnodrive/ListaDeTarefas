package br.com.casadozeinfo.listadetarefas.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

class ContaRepositoryTest {

    private val usuarios = mutableListOf<Usuario>()

    private val dao = object : UsuarioDao {
        override suspend fun buscar(nome: String) = usuarios.find { it.nome == nome }

        override suspend fun inserir(usuario: Usuario): Long {
            val id = usuarios.size + 1L
            usuarios += usuario.copy(id = id)
            return id
        }

        override suspend fun atualizarSenha(id: Long, sal: String, hash: String, algoritmo: String) {
            val indice = usuarios.indexOfFirst { it.id == id }
            usuarios[indice] = usuarios[indice].copy(sal = sal, hash = hash, algoritmo = algoritmo)
        }

        override suspend fun excluirTarefas(id: Long) {
            tarefasApagadasDe += id
        }

        override suspend fun excluir(id: Long) {
            usuarios.removeAll { it.id == id }
        }
    }
    private val tarefasApagadasDe = mutableListOf<Long>()
    private val contas = ContaRepository(dao, Dispatchers.Unconfined)

    @Test
    fun trocarSenha_exigeAAtualEPassaAValerANova() = runTest {
        val ana = contas.cadastrar("ana", "segredo1")!!

        assertEquals(false, contas.trocarSenha(ana, "errada00", "segredo2"))
        assertNotNull(contas.entrar("ana", "segredo1"))

        assertEquals(true, contas.trocarSenha(ana, "segredo1", "segredo2"))
        assertNull(contas.entrar("ana", "segredo1"))
        assertNotNull(contas.entrar("ana", "segredo2"))
    }

    @Test
    fun excluir_exigeASenhaEApagaSoAquelaConta() = runTest {
        val ana = contas.cadastrar("ana", "segredo1")!!
        contas.cadastrar("bia", "segredo2")

        assertEquals(false, contas.excluir(ana, "segredo2"))
        assertEquals(2, usuarios.size)
        assertTrue(tarefasApagadasDe.isEmpty())

        assertEquals(true, contas.excluir(ana, "segredo1"))
        assertEquals(listOf("bia"), usuarios.map { it.nome })
        assertEquals(listOf(ana.id), tarefasApagadasDe)
    }

    @Test
    fun entrar_exigeASenhaCerta() = runTest {
        contas.cadastrar("Ana", "segredo1")

        assertNotNull(contas.entrar(" ana ", "segredo1"))
        assertNull(contas.entrar("ana", "segredo2"))
        assertNull(contas.entrar("bia", "segredo1"))
    }

    @Test
    fun cadastrar_recusaNomeRepetidoENaoGuardaASenha() = runTest {
        contas.cadastrar("ana", "segredo1")

        assertNull(contas.cadastrar("ANA", "outrasenha"))
        contas.cadastrar("bia", "segredo1")

        val (ana, bia) = usuarios
        assertNotEquals("segredo1", ana.hash)
        assertNotEquals("A mesma senha deve gerar hashes diferentes", ana.hash, bia.hash)
    }

    @Test
    fun cadaUsuarioVeSoAsPropriasTarefas() = runTest {
        val preferencias = mock(SharedPreferences::class.java)
        val context = mock(Context::class.java)
        `when`(context.getSharedPreferences("tarefas", Context.MODE_PRIVATE)).thenReturn(preferencias)
        val banco = TarefaDaoEmMemoria()
        val armazenamento = DataStoreEmMemoria()
        val ana = TarefaRepository(context, armazenamento, banco, donoId = 1L)
        val bia = TarefaRepository(context, armazenamento, banco, donoId = 2L)

        ana.adicionar("Da Ana", null)
        bia.adicionar("Da Bia", null)
        val idDaAna = ana.tarefasFlow.first().single().id
        bia.excluir(idDaAna)
        bia.editar(idDaAna, "Alterada", null)

        assertEquals(listOf("Da Ana"), ana.tarefasFlow.first().map { it.titulo })
        assertTrue(bia.tarefasFlow.first().all { it.titulo == "Da Bia" })
    }
}
