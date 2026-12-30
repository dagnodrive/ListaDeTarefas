package br.com.casadozeinfo.listadetarefas.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import br.com.casadozeinfo.listadetarefas.R
import kotlin.math.PI
import kotlin.math.sin

// As mesmas cores da tela de abertura, nos dois temas, para a passagem não "piscar".
private val Azul = Color(0xFF10428F)
private val AzulClaro = Color(0xFF5AA2FF)

private const val DURACAO_ONDA_MS = 1100
private const val DURACAO_SUMICO_MS = 450

/**
 * Cobre a tela como a abertura do sistema. Quando [comecar] vira verdadeiro, uma onda
 * atravessa o azul e só depois a cobertura some, mostrando o que está por baixo.
 */
@Composable
fun OndaDeAbertura(comecar: Boolean, onFim: () -> Unit) {
    // Lidos só na hora de desenhar, para as animações não recomporem a tela.
    val progresso = remember { Animatable(0f) }
    val opacidade = remember { Animatable(1f) }

    LaunchedEffect(comecar) {
        if (comecar) {
            progresso.animateTo(1f, tween(DURACAO_ONDA_MS, easing = FastOutSlowInEasing))
            opacidade.animateTo(0f, tween(DURACAO_SUMICO_MS))
            onFim()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = opacidade.value },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(Azul)

            val amplitude = 28.dp.toPx()
            val atraso = 48.dp.toPx()
            val espessura = size.height * 0.25f
            // Começa toda abaixo da tela e termina toda acima dela.
            val percurso = size.height + espessura + atraso + 2 * amplitude
            val topo = size.height + amplitude - progresso.value * percurso
            val fase = progresso.value * 2 * PI.toFloat()

            // A segunda faixa vem um pouco atrás e fora de compasso.
            faixa(topo, espessura, amplitude, fase, AzulClaro.copy(alpha = 0.45f))
            faixa(topo + atraso, espessura, amplitude, fase + PI.toFloat() / 2, AzulClaro.copy(alpha = 0.3f))
        }
        // Mesmo tamanho e posição do ícone na tela de abertura do sistema.
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.requiredSize(288.dp)
        )
    }
}

/** Pinta uma faixa com as duas bordas onduladas, a de cima na altura [topo]. */
private fun DrawScope.faixa(
    topo: Float,
    espessura: Float,
    amplitude: Float,
    fase: Float,
    cor: Color
) {
    val passos = 48
    fun altura(fracao: Float) = topo + amplitude * sin(fracao * 2.4f * PI.toFloat() + fase)

    val caminho = Path().apply {
        moveTo(0f, altura(0f))
        for (i in 1..passos) {
            val fracao = i / passos.toFloat()
            lineTo(size.width * fracao, altura(fracao))
        }
        for (i in passos downTo 0) {
            val fracao = i / passos.toFloat()
            lineTo(size.width * fracao, altura(fracao) + espessura)
        }
        close()
    }
    drawPath(caminho, cor)
}
