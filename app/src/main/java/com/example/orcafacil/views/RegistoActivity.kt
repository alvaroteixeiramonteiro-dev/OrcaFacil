package com.example.orcafacil.views

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.orcafacil.R
import com.example.orcafacil.databinding.ActivityRegistoBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

class RegistoActivity : AppCompatActivity() {

    private val binding by lazy { ActivityRegistoBinding.inflate(layoutInflater) }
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

        binding.btnCriarConta.setOnClickListener { registar() }
        binding.tvJaTemConta.setOnClickListener { finish() }
    }

    private fun registar() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmar = binding.etConfirmarPassword.text.toString()

        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirmarPassword.error = null

        if (email.isEmpty()) {
            binding.tilEmail.error = getString(R.string.erro_email_vazio)
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = getString(R.string.erro_email_invalido)
            return
        }
        if (password.isEmpty()) {
            binding.tilPassword.error = getString(R.string.erro_password_vazia)
            return
        }
        if (password.length < 6) {
            binding.tilPassword.error = getString(R.string.erro_password_curta)
            return
        }
        if (password != confirmar) {
            binding.tilConfirmarPassword.error = getString(R.string.erro_passwords_diferentes)
            return
        }

        binding.btnCriarConta.isEnabled = false

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { tarefa ->
                binding.btnCriarConta.isEnabled = true
                if (tarefa.isSuccessful) {
                    // O Firebase já deixa a sessão iniciada. Abre a lista e limpa o histórico
                    // (Login e Registo), para o gesto de voltar fechar a app.
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                } else {
                    when (tarefa.exception) {
                        is FirebaseAuthUserCollisionException -> {
                            binding.tilEmail.error = getString(R.string.erro_email_existente)
                        }
                        is FirebaseAuthWeakPasswordException -> {
                            binding.tilPassword.error = getString(R.string.erro_password_fraca)
                        }
                        is FirebaseAuthInvalidCredentialsException -> {
                            binding.tilEmail.error = getString(R.string.erro_email_invalido)
                        }
                        else -> {
                            Toast.makeText(this, R.string.erro_registo_generico, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
    }
}