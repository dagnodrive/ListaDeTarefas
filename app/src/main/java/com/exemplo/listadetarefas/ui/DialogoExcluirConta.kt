package com.exemplo.listadetarefas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.exemplo.listadetarefas.R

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
                OutlinedTextField(
                    value = senha,
                    onValueChange = { senha = it },
                    label = { Text(stringResource(R.string.campo_senha)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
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
