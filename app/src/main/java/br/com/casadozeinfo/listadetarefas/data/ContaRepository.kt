package br.com.casadozeinfo.listadetarefas.data

import android.database.sqlite.SQLiteException
import android.os.Build
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ContaRepository(
    private val dao: UsuarioDao,
    private val calculo: CoroutineDispatcher = Dispatchers.Default
) {
    /** Devolve a conta criada, ou null se o nome já estiver em uso. */
    suspend fun cadastrar(nome: String, senha: String): Usuario? = noBanco {
        val chave = normalizar(nome)
        if (dao.buscar(chave) != null) return@noBanco null
        val usuario = comSenha(Usuario(nome = chave, sal = "", hash = "", algoritmo = ""), senha)
        usuario.copy(id = dao.inserir(usuario))
    }

    /** Troca a senha, se a atual conferir. */
    suspend fun trocarSenha(usuario: Usuario, atual: String, nova: String): Boolean {
        if (entrar(usuario.nome, atual)?.id != usuario.id) return false
        noBanco {
            val novo = comSenha(usuario, nova)
            dao.atualizarSenha(novo.id, novo.sal, novo.hash, novo.algoritmo)
        }
        return true
    }

    /** Devolve [usuario] com um sal novo e o hash de [senha]. */
    private suspend fun comSenha(usuario: Usuario, senha: String): Usuario {
        val sal = ByteArray(16).also { SecureRandom().nextBytes(it) }.paraHex()
        // O algoritmo fica salvo com a conta: o disponível muda com a versão do Android.
        val algoritmo =
            if (Build.VERSION.SDK_INT >= 26) "PBKDF2WithHmacSHA256" else "PBKDF2WithHmacSHA1"
        return usuario.copy(sal = sal, hash = derivar(senha, sal, algoritmo), algoritmo = algoritmo)
    }

    /** Devolve a conta se o nome e a senha conferirem. */
    suspend fun entrar(nome: String, senha: String): Usuario? = noBanco {
        val usuario = dao.buscar(normalizar(nome)) ?: return@noBanco null
        val informado = derivar(senha, usuario.sal, usuario.algoritmo)
        usuario.takeIf { MessageDigest.isEqual(informado.toByteArray(), it.hash.toByteArray()) }
    }

    /** Apaga a conta e as tarefas dela, se a senha conferir. */
    suspend fun excluir(usuario: Usuario, senha: String): Boolean {
        if (entrar(usuario.nome, senha)?.id != usuario.id) return false
        noBanco { dao.excluirComTarefas(usuario.id) }
        return true
    }

    private fun normalizar(nome: String) = nome.trim().lowercase(Locale.ROOT)

    private suspend fun derivar(senha: String, sal: String, algoritmo: String): String =
        withContext(calculo) {
            val spec = PBEKeySpec(senha.toCharArray(), sal.toByteArray(), ITERACOES, 256)
            SecretKeyFactory.getInstance(algoritmo).generateSecret(spec).encoded.paraHex()
        }

    private fun ByteArray.paraHex() = joinToString("") { "%02x".format(it) }

    private suspend fun <T> noBanco(acao: suspend () -> T): T = try {
        acao()
    } catch (e: SQLiteException) {
        throw IOException("Falha no banco de contas", e)
    }

    private companion object {
        const val ITERACOES = 210_000
    }
}
