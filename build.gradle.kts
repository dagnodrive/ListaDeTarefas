buildscript {
    // O AGP traz o Kotlin embutido; esta linha escolhe a versão do compilador.
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.5.0")
    }
}

plugins {
    id("com.android.application") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false
    id("com.google.devtools.ksp") version "2.3.16" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.5.0" apply false
}
