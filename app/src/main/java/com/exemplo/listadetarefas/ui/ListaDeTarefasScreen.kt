package com.exemplo.listadetarefas.ui

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.exemplo.listadetarefas.R
import com.exemplo.listadetarefas.model.DataUtils
import com.exemplo.listadetarefas.model.Tarefa
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun ListaDeTarefasScreen(
    viewModel: TarefaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.subtitulo_topo),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = stringResource(R.string.titulo_principal),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )

            val textoResumo = when (uiState.totalPendentes) {
                0 -> stringResource(R.string.resumo_zero)
                1 -> stringResource(R.string.resumo_um)
                else -> stringResource(R.string.resumo_varios, uiState.totalPendentes)
            }
            Text(
                text = textoResumo,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )

            Button(
                onClick = viewModel::abrirDialogoNovaTarefa,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.acao_nova_tarefa),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.termoBusca,
                onValueChange = viewModel::alterarBusca,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.busca_placeholder)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    if (uiState.termoBusca.isNotEmpty()) {
                        IconButton(onClick = { viewModel.alterarBusca("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.cd_limpar_busca)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FiltroChip(
                    label = stringResource(R.string.filtro_todas),
                    selected = uiState.filtro == FiltroTarefas.TODAS,
                    onClick = { viewModel.alterarFiltro(FiltroTarefas.TODAS) }
                )
                FiltroChip(
                    label = stringResource(R.string.filtro_pendentes),
                    selected = uiState.filtro == FiltroTarefas.PENDENTES,
                    onClick = { viewModel.alterarFiltro(FiltroTarefas.PENDENTES) }
                )
                FiltroChip(
                    label = stringResource(R.string.filtro_concluidas),
                    selected = uiState.filtro == FiltroTarefas.CONCLUIDAS,
                    onClick = { viewModel.alterarFiltro(FiltroTarefas.CONCLUIDAS) }
                )
            }

            Text(
                text = stringResource(R.string.secao_tarefas),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp, bottom = 10.dp)
            )

            val hoje = remember(uiState.tarefasVisiveis) { DataUtils.hojeIso() }

            if (uiState.tarefasVisiveis.isEmpty()) {
                val mensagemVazia = if (uiState.totalTarefas == 0) {
                    stringResource(R.string.lista_vazia)
                } else {
                    stringResource(R.string.lista_sem_resultados)
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = mensagemVazia,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 36.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.tarefasVisiveis,
                        key = { it.id }
                    ) { tarefa ->
                        TarefaCard(
                            tarefa = tarefa,
                            atrasada = DataUtils.estaAtrasada(tarefa, hoje),
                            onAlternarConclusao = { concluida ->
                                viewModel.alternarConclusao(tarefa, concluida)
                            },
                            onEditar = { viewModel.abrirDialogoEditarTarefa(tarefa) },
                            onExcluir = { viewModel.solicitarExclusao(tarefa) }
                        )
                    }
                }
            }
        }
    }

    if (uiState.exibirDialogoEdicao) {
        TarefaEdicaoDialog(
            tarefa = uiState.tarefaEmEdicao,
            onDismiss = viewModel::fecharDialogoEdicao,
            onSalvar = viewModel::salvarTarefa
        )
    }

    uiState.tarefaParaExcluir?.let { tarefa ->
        val mensagemExcluida = stringResource(R.string.mensagem_tarefa_excluida, tarefa.titulo)
        val acaoDesfazer = stringResource(R.string.acao_desfazer)
        AlertDialog(
            onDismissRequest = viewModel::cancelarExclusao,
            title = { Text(stringResource(R.string.titulo_confirmar_exclusao)) },
            text = {
                Text(stringResource(R.string.mensagem_confirmar_exclusao, tarefa.titulo))
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelarExclusao) {
                    Text(stringResource(R.string.acao_cancelar))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.confirmarExclusao()
                        scope.launch {
                            val resultado = snackbarHostState.showSnackbar(
                                message = mensagemExcluida,
                                actionLabel = acaoDesfazer,
                                duration = SnackbarDuration.Short
                            )
                            if (resultado == SnackbarResult.ActionPerformed) {
                                viewModel.desfazerExclusao()
                            }
                        }
                    }
                ) {
                    Text(
                        text = stringResource(R.string.acao_excluir),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        )
    }
}

@Composable
private fun FiltroChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) }
    )
}

@Composable
private fun TarefaCard(
    tarefa: Tarefa,
    atrasada: Boolean,
    onAlternarConclusao: (Boolean) -> Unit,
    onEditar: () -> Unit,
    onExcluir: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (atrasada) {
                MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = tarefa.concluida,
                    onCheckedChange = onAlternarConclusao
                )
                Text(
                    text = tarefa.titulo,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (tarefa.concluida) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        }
                    ),
                    color = if (tarefa.concluida) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 4.dp)
                )
                if (atrasada) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = stringResource(R.string.tarefa_atrasada),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            val dataFormatada = DataUtils.formatarDataExibicao(tarefa.data)
                ?.let { stringResource(R.string.data_formatada, it) }
                ?: stringResource(R.string.sem_data)

            Text(
                text = dataFormatada,
                style = MaterialTheme.typography.bodySmall,
                color = if (atrasada) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.padding(start = 48.dp, bottom = 10.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onEditar,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.acao_editar),
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onExcluir,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.acao_excluir),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TarefaEdicaoDialog(
    tarefa: Tarefa?,
    onDismiss: () -> Unit,
    onSalvar: (titulo: String, data: String?) -> Unit
) {
    val context = LocalContext.current
    var titulo by rememberSaveable(tarefa?.id) { mutableStateOf(tarefa?.titulo.orEmpty()) }
    var data by rememberSaveable(tarefa?.id) { mutableStateOf(tarefa?.data) }
    var erroTitulo by rememberSaveable(tarefa?.id) { mutableStateOf(false) }

    val textoData = DataUtils.formatarDataExibicao(data)
        ?.let { stringResource(R.string.data_formatada, it) }
        ?: stringResource(R.string.escolher_data_opcional)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (tarefa == null) R.string.dialogo_nova_tarefa else R.string.dialogo_editar_tarefa
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = {
                        titulo = it
                        if (erroTitulo && it.isNotBlank()) {
                            erroTitulo = false
                        }
                    },
                    label = { Text(stringResource(R.string.hint_titulo_tarefa)) },
                    isError = erroTitulo,
                    supportingText = if (erroTitulo) {
                        { Text(stringResource(R.string.erro_titulo_vazio)) }
                    } else {
                        null
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        val calendario = Calendar.getInstance()
                        DataUtils.parseDataInterna(data)?.let { calendario.time = it }
                        DatePickerDialog(
                            context,
                            { _, ano, mes, dia ->
                                calendario.set(ano, mes, dia)
                                data = DataUtils.formatarDataInterna(calendario.time)
                            },
                            calendario.get(Calendar.YEAR),
                            calendario.get(Calendar.MONTH),
                            calendario.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(textoData)
                }

                if (data != null) {
                    TextButton(
                        onClick = { data = null },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(stringResource(R.string.acao_remover_data))
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.acao_cancelar))
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val limpo = titulo.trim()
                    if (limpo.isEmpty()) {
                        erroTitulo = true
                    } else {
                        onSalvar(limpo, data)
                    }
                }
            ) {
                Text(stringResource(R.string.acao_salvar))
            }
        }
    )
}
