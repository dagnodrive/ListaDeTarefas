package br.com.casadozeinfo.listadetarefas.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import br.com.casadozeinfo.listadetarefas.R

/** Campo de senha com o botão de olho para conferir o que foi digitado. */
@Composable
fun CampoSenha(valor: String, onMudar: (String) -> Unit, @StringRes rotulo: Int) {
    // Sempre começa escondida; não é salva, porque o celular pode ser compartilhado.
    var visivel by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = valor,
        onValueChange = onMudar,
        label = { Text(stringResource(rotulo)) },
        singleLine = true,
        visualTransformation = if (visivel) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = { visivel = !visivel }) {
                Icon(
                    imageVector = if (visivel) {
                        Icons.Default.VisibilityOff
                    } else {
                        Icons.Default.Visibility
                    },
                    contentDescription = stringResource(
                        if (visivel) R.string.cd_esconder_senha else R.string.cd_mostrar_senha
                    )
                )
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}
