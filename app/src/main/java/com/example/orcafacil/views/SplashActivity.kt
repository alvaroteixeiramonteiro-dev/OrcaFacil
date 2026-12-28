package com.example.orcafacil.views

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.example.orcafacil.R
import com.google.firebase.auth.FirebaseAuth

/**
 * Ecrã de abertura. Mostra o logótipo durante 2 segundos e depois segue para a lista de
 * orçamentos (se já houver sessão iniciada) ou para o início de sessão (se não houver).
 */
class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)
        // O fundo é verde-azulado, por isso os ícones das barras do sistema ficam claros
        val controlador = WindowCompat.getInsetsController(window, window.decorView)
        controlador.isAppearanceLightStatusBars = false
        controlador.isAppearanceLightNavigationBars = false
        // Ajusta o ecrã às barras do sistema (edge-to-edge)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Espera 2 segundos e só depois escolhe o destino
        Handler(Looper.getMainLooper()).postDelayed({
            // O Firebase guarda a sessão no telemóvel: currentUser só é null se ninguém tiver entrado
            val destino = if (FirebaseAuth.getInstance().currentUser != null) {
                MainActivity::class.java
            } else {
                LoginActivity::class.java
            }
            startActivity(Intent(this, destino))
            // Fecha o ecrã de abertura, para o gesto de voltar não regressar a ele
            finish()
        }, 2000)
    }
}