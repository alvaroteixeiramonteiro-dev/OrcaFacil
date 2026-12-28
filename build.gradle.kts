// Ficheiro de configuração da raiz do projeto: o que fica aqui vale para todos os módulos.

// O Kotlin vem embutido no plugin do Android (AGP), mas numa versão mais antiga do que a usada
// pelo Firebase Auth 25. Indicar aqui uma versão mais recente do plugin do Kotlin resolve o erro
// «Module was compiled with an incompatible version of Kotlin». Não se aplica no módulo.
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.0")
    }
}

// Plugins declarados aqui (apply false) e ativados no módulo da aplicação
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.google.services) apply false
}