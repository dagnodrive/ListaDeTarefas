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
private val Verde = Color(0xFF32544C)
private val VerdeClaro = Color(0xFF9ACBBF)

private const val DURACAO_ONDA_MS = 1100

/**
 * Cobre a tela como a abertura do sistema e, quando [comecar] vira verdadeiro,
 * sobe com a borda em onda, revelando o que está por baixo.
 */
@Composable
fun OndaDeAbertura(comecar: Boolean, onFim: () -> Unit) {
    // Lido só na hora de desenhar, para a animação não recompor a tela.
    val progresso = remember { Animatable(0f) }

    LaunchedEffect(comecar) {
        if (comecar) {
            progresso.animateTo(1f, tween(DURACAO_ONDA_MS, easing = FastOutSlowInEasing))
            onFim()
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val amplitude = 28.dp.toPx()
            val atraso = 48.dp.toPx()
            val percurso = size.height + 2 * amplitude + atraso
            val borda = size.height + amplitude - progresso.value * percurso
            val fase = progresso.value * 2 * PI.toFloat()

            // A clara vem um pouco atrás e fora de compasso.
            onda(borda + atraso, amplitude, fase + PI.toFloat() / 2, VerdeClaro.copy(alpha = 0.6f))
            onda(borda, amplitude, fase, Verde)
        }
        // Mesmo tamanho e posição do ícone na tela de abertura do sistema.
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier
                .requiredSize(288.dp)
                .graphicsLayer {
                    alpha = (1f - progresso.value * 2.5f).coerceAtLeast(0f)
                    translationY = -progresso.value * size.height
                }
        )
    }
}

/** Pinta do topo da tela até uma borda ondulada na altura [altura]. */
private fun DrawScope.onda(altura: Float, amplitude: Float, fase: Float, cor: Color) {
    val passos = 48
    val caminho = Path().apply {
        moveTo(0f, -amplitude)
        lineTo(size.width, -amplitude)
        for (i in passos downTo 0) {
            val fracao = i / passos.toFloat()
            lineTo(size.width * fracao, altura + amplitude * sin(fracao * 2.4f * PI.toFloat() + fase))
        }
        close()
    }
    drawPath(caminho, cor)
}
