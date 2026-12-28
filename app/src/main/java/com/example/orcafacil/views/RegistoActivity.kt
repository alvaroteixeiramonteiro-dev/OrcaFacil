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

/**
 * Ecrã de registo de uma conta nova (email, password e confirmação da password).
 * Quando a conta é criada o Firebase inicia a sessão automaticamente.
 */
class RegistoActivity : AppCompatActivity() {

    // ViewBinding criado só quando é usado (lazy)
    private val binding by lazy { ActivityRegistoBinding.inflate(layoutInflater) }
    // Serviço de autenticação do Firebase
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        // Ajusta o ecrã às barras do sistema (edge-to-edge)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Criar conta; «Já tem conta?» fecha este ecrã e volta ao início de sessão
        binding.btnCriarConta.setOnClickListener { registar() }
        binding.tvJaTemConta.setOnClickListener { finish() }
    }

    /** Valida os campos e, se estiver tudo certo, cria a conta no Firebase. */
    private fun registar() {
        // O email é aparado de espaços; as passwords não
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmar = binding.etConfirmarPassword.text.toString()

        // Limpa os erros da tentativa anterior
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirmarPassword.error = null

        // Validações simples, antes de contactar o servidor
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
        // O Firebase exige pelo menos 6 caracteres
        if (password.length < 6) {
            binding.tilPassword.error = getString(R.string.erro_password_curta)
            return
        }
        if (password != confirmar) {
            binding.tilConfirmarPassword.error = getString(R.string.erro_passwords_diferentes)
            return
        }

        // Desativa o botão enquanto espera pela resposta
        binding.btnCriarConta.isEnabled = false

        // Pede ao Firebase para criar a conta; a resposta chega mais tarde, no listener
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
                    // Cada tipo de erro é mostrado no campo a que diz respeito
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