package com.example.orcafacil.views

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.orcafacil.R
import com.example.orcafacil.databinding.ActivityRecuperarPasswordBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException

class RecuperarPasswordActivity : AppCompatActivity() {

    private val binding by lazy { ActivityRecuperarPasswordBinding.inflate(layoutInflater) }
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Se o utilizador já tinha escrito o email no Login, aproveita-o
        binding.etEmail.setText(intent.getStringExtra("email") ?: "")

        binding.btnEnviar.setOnClickListener { enviarLink() }
        binding.tvVoltar.setOnClickListener { finish() }
    }

    private fun enviarLink() {
        val email = binding.etEmail.text.toString().trim()

        binding.tilEmail.error = null
        binding.tvConfirmacao.visibility = View.GONE

        if (email.isEmpty()) {
            binding.tilEmail.error = getString(R.string.erro_email_vazio)
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = getString(R.string.erro_email_invalido)
            return
        }

        binding.btnEnviar.isEnabled = false

        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { tarefa ->
                binding.btnEnviar.isEnabled = true
                val erro = tarefa.exception
                if (tarefa.isSuccessful || erro is FirebaseAuthInvalidUserException) {
                    // Mensagem igual exista ou não a conta, para não revelar quem está registado
                    binding.tvConfirmacao.visibility = View.VISIBLE
                } else if (erro is FirebaseAuthInvalidCredentialsException) {
                    binding.tilEmail.error = getString(R.string.erro_email_invalido)
                } else {
                    Toast.makeText(this, R.string.erro_recuperar_generico, Toast.LENGTH_LONG).show()
                }
            }
    }
}