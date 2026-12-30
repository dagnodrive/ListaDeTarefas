import java.text.SimpleDateFormat
import java.util.Date
import java.util.Properties
import org.gradle.api.provider.ValueSource
import org.gradle.api.provider.ValueSourceParameters

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
}

// Dados da chave de publicação. O arquivo tem senhas e não vai para o Git.
val chave = Properties().apply {
    val arquivo = rootProject.file("keystore.properties")
    if (arquivo.exists()) arquivo.reader().use(::load)
}

// Número do build: a quantidade de commits, que só aumenta. Sem o Git, fica 1.
val numeroDoBuild = providers.exec {
    commandLine("git", "rev-list", "--count", "HEAD")
    isIgnoreExitValue = true
}.standardOutput.asText.get().trim().toIntOrNull() ?: 1

// Lida a cada build, mesmo com o cache de configuração ligado.
abstract class DataDeHoje : ValueSource<String, ValueSourceParameters.None> {
    override fun obtain(): String = SimpleDateFormat("dd/MM/yyyy").format(Date())
}

val dataDoBuild = providers.of(DataDeHoje::class) {}.get()

android {
    namespace = "br.com.casadozeinfo.listadetarefas"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }
    defaultConfig {
        applicationId = "br.com.casadozeinfo.minhasagendas"
        minSdk = 24
        targetSdk = 35
        versionCode = numeroDoBuild
        versionName = "1.0"
        buildConfigField("String", "DATA_BUILD", "\"$dataDoBuild\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    // Sem o keystore.properties, o release continua sendo gerado sem assinatura.
    signingConfigs {
        if (!chave.isEmpty) {
            create("release") {
                storeFile = rootProject.file(chave.getProperty("storeFile"))
                storePassword = chave.getProperty("storePassword")
                keyAlias = chave.getProperty("keyAlias")
                keyPassword = chave.getProperty("keyPassword")
            }
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
        }
    }
    bundle {
        language {
            // O app força pt-BR; dividir o bundle por idioma poderia omitir esses recursos.
            enableSplit = false
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

ksp {
    // Histórico do esquema, necessário para migrar o banco em versões futuras.
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation("androidx.room:room-runtime:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")

    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")

    implementation("androidx.activity:activity-compose:1.13.1")
    implementation("androidx.core:core-ktx:1.20.0")
    implementation("androidx.core:core-splashscreen:1.2.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
    implementation("androidx.datastore:datastore-preferences:1.3.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")

    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    testImplementation("junit:junit:4.13.2")
    // O org.json do android.jar não executa em testes locais.
    testImplementation("org.json:json:20261213")
    testImplementation("org.mockito:mockito-core:5.25.0")
}
