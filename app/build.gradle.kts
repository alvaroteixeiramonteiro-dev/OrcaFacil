// Configuração do módulo da aplicação.

plugins {
    alias(libs.plugins.android.application)
    // Lê o google-services.json (ficheiro local, não vai para o GitHub) e liga a aplicação ao Firebase
    alias(libs.plugins.google.services)
}

android {
    // Pacote do código (R, bindings). O applicationId é a identidade da app no telemóvel e no Firebase
    namespace = "com.example.orcafacil"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.alvaromonteiro.orcafacil"
        // Android 7.0 ou superior (o Firebase Auth atual exige pelo menos a API 24)
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        // Gera uma classe por layout (por exemplo, ActivityMainBinding) para aceder às vistas sem findViewById
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    // Firebase: a BoM fixa as versões compatíveis entre si, por isso as bibliotecas abaixo não levam versão
    implementation(platform(libs.firebase.bom))
    // Autenticação (registo, início de sessão e recuperação da password)
    implementation(libs.firebase.auth)
    // Base de dados Firestore (orçamentos de cada utilizador)
    implementation(libs.firebase.firestore)
}