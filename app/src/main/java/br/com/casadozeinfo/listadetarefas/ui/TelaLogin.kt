package br.com.casadozeinfo.listadetarefas.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.casadozeinfo.listadetarefas.BuildConfig
import br.com.casadozeinfo.listadetarefas.R

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TelaLogin(
    estado: ContaUiState,
    onConfirmar: (nome: String, senha: String, confirmacao: String) -> Unit,
    onAlternarModo: () -> Unit
) {
    var nome by rememberSaveable { mutableStateOf("") }
    // As senhas não vão para o estado salvo da Activity.
    var senha by remember(estado.criandoConta) { mutableStateOf("") }
    var confirmacao by remember(estado.criandoConta) { mutableStateOf("") }

    Scaffold(
        bottomBar = {
            Text(
                text = stringResource(
                    R.string.rodape_versao,
                    BuildConfig.VERSION_NAME,
                    BuildConfig.VERSION_CODE,
                    BuildConfig.DATA_BUILD
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(12.dp)
            )
        }
    ) { margens ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(margens)
                .consumeWindowInsets(margens)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            // Centralizado; se não couber (teclado aberto, tela deitada), rola normalmente.
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Com o teclado aberto, a capa sai para os campos e o botão aparecerem.
            if (!WindowInsets.isImeVisible) {
                Image(
                    painter = painterResource(R.drawable.capa_casadoze),
                    contentDescription = stringResource(R.string.cd_capa),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(16.dp))
                )
            }
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(
                    if (estado.criandoConta) R.string.titulo_criar_conta else R.string.titulo_entrar
                ),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = nome,
                onValueChange = { nome = it },
                label = { Text(stringResource(R.string.campo_usuario)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            CampoSenha(senha, { senha = it }, R.string.campo_senha)
            if (estado.criandoConta) {
                CampoSenha(confirmacao, { confirmacao = it }, R.string.campo_confirmar_senha)
                Text(
                    text = stringResource(R.string.aviso_sem_recuperacao),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            estado.erro?.let {
                Text(text = stringResource(it), color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = { onConfirmar(nome, senha, confirmacao) },
                enabled = !estado.ocupado,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    stringResource(
                        if (estado.criandoConta) R.string.acao_criar_conta else R.string.acao_entrar
                    )
                )
            }
            TextButton(onClick = onAlternarModo, enabled = !estado.ocupado) {
                Text(
                    stringResource(
                        if (estado.criandoConta) {
                            R.string.acao_ja_tenho_conta
                        } else {
                            R.string.acao_nova_conta
                        }
                    )
                )
            }
        }
    }
}
