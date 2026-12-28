package br.com.casadozeinfo.listadetarefas.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.com.casadozeinfo.listadetarefas.R
import kotlinx.coroutines.launch

@Composable
fun MenuLateral(
    nomeUsuario: String,
    onConfiguracoes: () -> Unit,
    onTrocarSenha: () -> Unit,
    onExcluirConta: () -> Unit,
    onSair: () -> Unit,
    conteudo: @Composable (abrirMenu: () -> Unit) -> Unit
) {
    val estado = rememberDrawerState(DrawerValue.Closed)
    val escopo = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = estado,
        drawerContent = {
            // Recebe o estado para o botão Voltar fechar o menu.
            ModalDrawerSheet(
                drawerState = estado,
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
              // A rolagem fica por dentro para o menu ocupar a altura toda.
              Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = nomeUsuario,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 20.dp)
                )
                HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp))

                fun fecharEntao(acao: () -> Unit): () -> Unit = {
                    escopo.launch { estado.close() }
                    acao()
                }
                ItemDoMenu(
                    R.string.acao_configuracoes,
                    Icons.Default.Settings,
                    fecharEntao(onConfiguracoes)
                )
                ItemDoMenu(R.string.acao_trocar_senha, Icons.Default.Lock, fecharEntao(onTrocarSenha))
                ItemDoMenu(
                    R.string.acao_excluir_conta,
                    Icons.Default.Delete,
                    fecharEntao(onExcluirConta)
                )
                ItemDoMenu(R.string.acao_sair, Icons.AutoMirrored.Filled.ExitToApp, onSair)
              }
            }
        }
    ) {
        conteudo { escopo.launch { estado.open() } }
    }
}

@Composable
private fun ItemDoMenu(@StringRes rotulo: Int, icone: ImageVector, onClick: () -> Unit) {
    NavigationDrawerItem(
        label = { Text(stringResource(rotulo)) },
        icon = { Icon(icone, contentDescription = null) },
        selected = false,
        onClick = onClick,
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
    )
}
