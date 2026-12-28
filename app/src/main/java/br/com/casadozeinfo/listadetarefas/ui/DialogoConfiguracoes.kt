package br.com.casadozeinfo.listadetarefas.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import br.com.casadozeinfo.listadetarefas.R

@Composable
fun DialogoConfiguracoes(tema: Tema, onEscolher: (Tema) -> Unit, onFechar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text(stringResource(R.string.acao_configuracoes)) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .selectableGroup()
            ) {
                Text(
                    text = stringResource(R.string.titulo_tema),
                    style = MaterialTheme.typography.titleSmall
                )
                Tema.entries.forEach { opcao ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .selectable(
                                selected = opcao == tema,
                                onClick = { onEscolher(opcao) },
                                role = Role.RadioButton
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = opcao == tema, onClick = null)
                        Text(
                            text = stringResource(
                                when (opcao) {
                                    Tema.SISTEMA -> R.string.tema_sistema
                                    Tema.CLARO -> R.string.tema_claro
                                    Tema.ESCURO -> R.string.tema_escuro
                                }
                            ),
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onFechar) { Text(stringResource(R.string.acao_confirmar)) }
        }
    )
}
