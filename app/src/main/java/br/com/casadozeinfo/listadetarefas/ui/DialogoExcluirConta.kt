package br.com.casadozeinfo.listadetarefas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.com.casadozeinfo.listadetarefas.R

@Composable
fun DialogoExcluirConta(
    estado: ContaUiState,
    onConfirmar: (senha: String) -> Unit,
    onCancelar: () -> Unit
) {
    var senha by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(stringResource(R.string.titulo_excluir_conta)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(
                        R.string.mensagem_excluir_conta,
                        estado.usuario?.nome.orEmpty()
                    )
                )
                CampoSenha(senha, { senha = it }, R.string.campo_senha)
                estado.erro?.let {
                    Text(text = stringResource(it), color = MaterialTheme.colorScheme.error)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar, enabled = !estado.ocupado) {
                Text(stringResource(R.string.acao_cancelar))
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirmar(senha) },
                enabled = senha.isNotEmpty() && !estado.ocupado
            ) {
                Text(
                    text = stringResource(R.string.acao_excluir_conta),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    )
}
