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
import com.example.orcafacil.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException

class LoginActivity : AppCompatActivity() {

    private val binding by lazy { ActivityLoginBinding.inflate(layoutInflater) }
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

        binding.btnEntrar.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            binding.tilEmail.error = null
            binding.tilPassword.error = null

            if (email.isEmpty()) {
                binding.tilEmail.error = getString(R.string.erro_email_vazio)
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.tilEmail.error = getString(R.string.erro_email_invalido)
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                binding.tilPassword.error = getString(R.string.erro_password_vazia)
                return@setOnClickListener
            }

            binding.btnEntrar.isEnabled = false

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { tarefa ->
                    binding.btnEntrar.isEnabled = true
                    if (tarefa.isSuccessful) {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    } else {
                        val mensagem = when (tarefa.exception) {
                            is FirebaseAuthInvalidCredentialsException,
                            is FirebaseAuthInvalidUserException -> R.string.erro_login_credenciais
                            else -> R.string.erro_login_generico
                        }
                        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
                    }
                }
        }

        binding.tvCriarConta.setOnClickListener {
            startActivity(Intent(this, RegistoActivity::class.java))
        }

        binding.tvRecuperarPassword.setOnClickListener {
            val intent = Intent(this, RecuperarPasswordActivity::class.java)
            intent.putExtra("email", binding.etEmail.text.toString().trim())
            startActivity(intent)
        }
    }
}