package com.exemplo.listadetarefas

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.exemplo.listadetarefas.ui.ListaDeTarefasScreen
import com.exemplo.listadetarefas.ui.theme.ListaDeTarefasTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val ptBr = Locale.forLanguageTag("pt-BR")
        Locale.setDefault(ptBr)
        val config = Configuration(newBase.resources.configuration).apply {
            setLocale(ptBr)
            setLayoutDirection(ptBr)
        }
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ListaDeTarefasTheme {
                ListaDeTarefasScreen()
            }
        }
    }
}
