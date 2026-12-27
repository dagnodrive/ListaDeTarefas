package com.exemplo.listadetarefas.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
fun DialogoTrocarSenha(
    estado: ContaUiState,
    onConfirmar: (atual: String, nova: String, confirmacao: String) -> Unit,
    onFechar: () -> Unit
) {
    if (estado.senhaTrocada) {
        AlertDialog(
            onDismissRequest = onFechar,
            title = { Text(stringResource(R.string.titulo_senha_alterada)) },
            text = { Text(stringResource(R.string.mensagem_senha_alterada)) },
            confirmButton = {
                TextButton(onClick = onFechar) { Text(stringResource(R.string.acao_confirmar)) }
            }
        )
        return
    }

    var atual by remember { mutableStateOf("") }
    var nova by remember { mutableStateOf("") }
    var confirmacao by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text(stringResource(R.string.acao_trocar_senha)) },
        text = {
            // A rolagem mantém os três campos acessíveis em paisagem ou com o teclado aberto.
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CampoDeSenha(atual, { atual = it }, R.string.campo_senha_atual)
                CampoDeSenha(nova, { nova = it }, R.string.campo_senha_nova)
                CampoDeSenha(confirmacao, { confirmacao = it }, R.string.campo_confirmar_senha)
                estado.erro?.let {
                    Text(text = stringResource(it), color = MaterialTheme.colorScheme.error)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onFechar, enabled = !estado.ocupado) {
                Text(stringResource(R.string.acao_cancelar))
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirmar(atual, nova, confirmacao) },
                enabled = atual.isNotEmpty() && nova.isNotEmpty() && !estado.ocupado
            ) {
                Text(stringResource(R.string.acao_salvar))
            }
        }
    )
}

@Composable
private fun CampoDeSenha(valor: String, onMudar: (String) -> Unit, @StringRes rotulo: Int) {
    OutlinedTextField(
        value = valor,
        onValueChange = onMudar,
        label = { Text(stringResource(rotulo)) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth()
    )
}
