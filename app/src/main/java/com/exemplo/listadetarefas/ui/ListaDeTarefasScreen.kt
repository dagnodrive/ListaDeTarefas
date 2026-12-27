package com.exemplo.listadetarefas.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exemplo.listadetarefas.R
import com.exemplo.listadetarefas.model.DataUtils
import com.exemplo.listadetarefas.model.Tarefa

@Composable
fun ListaDeTarefasScreen(
    viewModel: TarefaViewModel,
    nomeUsuario: String,
    onSair: () -> Unit,
    onExcluirConta: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val textoErro = uiState.mensagemErro?.let { stringResource(it) }
    LaunchedEffect(textoErro) {
        if (textoErro != null) {
            // Substitui um aviso de sucesso que já esteja na tela, como "Tarefa excluída".
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message = textoErro, duration = SnackbarDuration.Long)
            viewModel.erroExibido()
        }
    }

    // O pedido de aviso fica no ViewModel, então o Desfazer reaparece após girar a tela.
    uiState.tarefaExcluida?.let { tarefa ->
        val mensagemExcluida = stringResource(R.string.mensagem_tarefa_excluida, tarefa.titulo)
        val acaoDesfazer = stringResource(R.string.acao_desfazer)
        LaunchedEffect(tarefa) {
            val resultado = snackbarHostState.showSnackbar(
                message = mensagemExcluida,
                actionLabel = acaoDesfazer,
                duration = SnackbarDuration.Short
            )
            if (resultado == SnackbarResult.ActionPerformed) {
                viewModel.desfazerExclusao()
            } else {
                viewModel.avisoExclusaoEncerrado()
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        val hoje = remember(uiState.tarefasVisiveis) { DataUtils.hojeIso() }

        // Cabeçalho e tarefas rolam juntos, para a lista continuar acessível em telas baixas.
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.subtitulo_topo),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onSair) {
                            Text(stringResource(R.string.acao_sair, nomeUsuario))
                        }
                    }

                    Text(
                        text = stringResource(R.string.titulo_principal),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    val textoResumo = when {
                        uiState.falhaLeitura -> stringResource(R.string.resumo_falha_leitura)
                        uiState.totalPendentes == 0 -> stringResource(R.string.resumo_zero)
                        else -> pluralStringResource(
                            R.plurals.resumo_pendentes,
                            uiState.totalPendentes,
                            uiState.totalPendentes
                        )
                    }
                    Text(
                        text = textoResumo,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                    )

                    Button(
                        onClick = viewModel::abrirDialogoNovaTarefa,
                        // Sem leitura, nada pode ser gravado: o texto digitado seria perdido.
                        enabled = !uiState.falhaLeitura,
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
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            }

            if (uiState.tarefasVisiveis.isEmpty()) {
                item {
                    val mensagemVazia = when {
                        uiState.falhaLeitura -> stringResource(R.string.lista_falha_leitura)
                        uiState.totalTarefas == 0 -> stringResource(R.string.lista_vazia)
                        else -> stringResource(R.string.lista_sem_resultados)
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
                }
            } else {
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

            // No fim da lista, longe das ações do dia a dia.
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextButton(onClick = onExcluirConta) {
                        Text(
                            text = stringResource(R.string.acao_excluir_conta),
                            color = MaterialTheme.colorScheme.error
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
                    onClick = viewModel::confirmarExclusao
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
    var titulo by rememberSaveable(tarefa?.id) { mutableStateOf(tarefa?.titulo.orEmpty()) }
    var data by rememberSaveable(tarefa?.id) { mutableStateOf(tarefa?.data) }
    var erroTitulo by rememberSaveable(tarefa?.id) { mutableStateOf(false) }
    var erroDataPassada by rememberSaveable(tarefa?.id) { mutableStateOf(false) }
    var exibirCalendario by rememberSaveable(tarefa?.id) { mutableStateOf(false) }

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
                    onClick = { exibirCalendario = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(textoData)
                }

                if (erroDataPassada) {
                    Text(
                        text = stringResource(R.string.erro_data_passada),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (data != null) {
                    TextButton(
                        onClick = {
                            data = null
                            erroDataPassada = false
                        },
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
                    val dataMinima = DataUtils.dataMinimaPermitida(tarefa?.data)
                    val dataValida = data == null || data!! >= dataMinima

                    if (limpo.isEmpty() || !dataValida) {
                        erroTitulo = limpo.isEmpty()
                        erroDataPassada = !dataValida
                    } else {
                        onSalvar(limpo, data)
                    }
                }
            ) {
                Text(stringResource(R.string.acao_salvar))
            }
        }
    )

    if (exibirCalendario) {
        SeletorDeData(
            dataInicial = data,
            dataMinima = DataUtils.dataMinimaPermitida(tarefa?.data),
            onDismiss = { exibirCalendario = false },
            onSelecionar = {
                data = it
                erroDataPassada = false
                exibirCalendario = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeletorDeData(
    dataInicial: String?,
    dataMinima: String,
    onDismiss: () -> Unit,
    onSelecionar: (String) -> Unit
) {
    val dataMinimaMillis = DataUtils.dataParaMillisUtc(dataMinima) ?: 0L
    val datasPermitidas = object : SelectableDates {
        override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= dataMinimaMillis
    }
    val estado = rememberDatePickerState(
        initialSelectedDateMillis = DataUtils.dataParaMillisUtc(dataInicial),
        selectableDates = datasPermitidas
    )

    val alturaJanela = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }

    DatePickerDialog(
        onDismissRequest = onDismiss,
        // Limita a altura para os botões não saírem da tela em paisagem.
        modifier = Modifier.heightIn(max = alturaJanela - 48.dp),
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.acao_cancelar))
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    estado.selectedDateMillis?.let { onSelecionar(DataUtils.millisUtcParaData(it)) }
                },
                enabled = estado.selectedDateMillis != null
            ) {
                Text(stringResource(R.string.acao_confirmar))
            }
        }
    ) {
        // A rolagem mantém o calendário utilizável em paisagem.
        DatePicker(
            state = estado,
            modifier = Modifier.verticalScroll(rememberScrollState()),
            // Formato curto: o título padrão corta o ano em português.
            headline = {
                Text(
                    text = estado.selectedDateMillis
                        ?.let { DataUtils.formatarDataExibicao(DataUtils.millisUtcParaData(it)) }
                        ?: stringResource(R.string.sem_data),
                    modifier = Modifier.padding(start = 24.dp, end = 12.dp, bottom = 12.dp),
                    maxLines = 1
                )
            }
        )
    }
}
