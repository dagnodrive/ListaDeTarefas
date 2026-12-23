import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Properties

private val formato = DateTimeFormatter.ofPattern("dd/MM/uuuu")
    .withResolverStyle(java.time.format.ResolverStyle.STRICT)
private val arquivo = File("tarefas.properties")

private data class Tarefa(val id: Int, var titulo: String, var data: LocalDate?, var concluida: Boolean = false)

private fun carregar(): MutableList<Tarefa> {
    if (!arquivo.exists()) return mutableListOf()
    val propriedades = Properties()
    arquivo.inputStream().use { propriedades.load(it) }
    return propriedades.stringPropertyNames().mapNotNull { chave ->
        val partes = propriedades.getProperty(chave).split("|", limit = 3)
        val id = chave.toIntOrNull()
        if (id == null || partes.size != 3) null else try {
            Tarefa(id, String(java.util.Base64.getDecoder().decode(partes[2]), Charsets.UTF_8),
                partes[1].takeIf { it.isNotEmpty() }?.let(LocalDate::parse), partes[0] == "true")
        } catch (_: IllegalArgumentException) { null }
    }.toMutableList()
}

private fun salvar(tarefas: List<Tarefa>) {
    val propriedades = Properties()
    tarefas.forEach {
        val titulo = java.util.Base64.getEncoder().encodeToString(it.titulo.toByteArray(Charsets.UTF_8))
        propriedades.setProperty(it.id.toString(), "${it.concluida}|${it.data ?: ""}|$titulo")
    }
    arquivo.outputStream().use { propriedades.store(it, "Lista de tarefas") }
}

private fun ler(mensagem: String): String? {
    print(mensagem)
    return readlnOrNull()?.trim()
}

private fun lerData(atual: LocalDate? = null, edicao: Boolean = false): LocalDate? {
    while (true) {
        val entrada = ler(if (edicao) "Data (dd/MM/aaaa, vazio mantém, - remove): " else "Data (dd/MM/aaaa, vazio para nenhuma): ") ?: throw FimEntrada()
        if (entrada.isEmpty()) return if (edicao) atual else null
        if (edicao && entrada == "-") return null
        try { return LocalDate.parse(entrada, formato) }
        catch (_: DateTimeParseException) { println("Data inválida. Use dd/MM/aaaa.") }
    }
}

private class FimEntrada : Exception()

private fun listar(tarefas: List<Tarefa>) {
    if (tarefas.isEmpty()) { println("Nenhuma tarefa cadastrada."); return }
    tarefas.sortedWith(compareBy<Tarefa> { it.data == null }.thenBy { it.data }.thenBy { it.id }).forEach {
        println("${it.id} | [${if (it.concluida) "x" else " "}] ${it.titulo} | ${it.data?.format(formato) ?: "Sem data"}")
    }
}

private fun selecionar(tarefas: List<Tarefa>): Tarefa? {
    listar(tarefas)
    val id = (ler("ID da tarefa: ") ?: throw FimEntrada()).toIntOrNull()
    return tarefas.find { it.id == id }.also { if (it == null) println("Tarefa não encontrada.") }
}

fun main() {
    val tarefas = carregar()
    println("Lista de tarefas")
    try {
        while (true) {
            println("\n1. Listar  2. Criar  3. Editar  4. Concluir/reabrir  5. Sair")
            when (ler("Escolha: ") ?: break) {
                "1" -> listar(tarefas)
                "2" -> {
                    val titulo = ler("Título: ") ?: break
                    if (titulo.isBlank()) { println("O título não pode ficar vazio."); continue }
                    val data = lerData()
                    tarefas.add(Tarefa((tarefas.maxOfOrNull { it.id } ?: 0) + 1, titulo, data))
                    salvar(tarefas)
                    println("Tarefa criada.")
                }
                "3" -> selecionar(tarefas)?.let { tarefa ->
                    val titulo = ler("Novo título (vazio mantém): ") ?: throw FimEntrada()
                    val data = lerData(tarefa.data, edicao = true)
                    if (titulo.isNotBlank()) tarefa.titulo = titulo
                    tarefa.data = data
                    salvar(tarefas)
                    println("Tarefa atualizada.")
                }
                "4" -> selecionar(tarefas)?.let {
                    it.concluida = !it.concluida
                    salvar(tarefas)
                    println(if (it.concluida) "Tarefa concluída." else "Tarefa reaberta.")
                }
                "5" -> break
                else -> println("Opção inválida.")
            }
        }
    } catch (_: FimEntrada) { }
    println("Até logo!")
}
