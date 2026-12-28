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

/**
 * Ecrã de início de sessão com email e password (Firebase Authentication).
 * Tem ligações para o registo de uma conta nova e para a recuperação da password.
 */
class LoginActivity : AppCompatActivity() {

    // ViewBinding criado só quando é usado (lazy)
    private val binding by lazy { ActivityLoginBinding.inflate(layoutInflater) }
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

        // Botão Entrar: valida os campos e inicia sessão no Firebase
        binding.btnEntrar.setOnClickListener {
            // O email é aparado de espaços; a password não, porque os espaços podem fazer parte dela
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            // Limpa os erros da tentativa anterior (nos TextInputLayout não desaparecem sozinhos)
            binding.tilEmail.error = null
            binding.tilPassword.error = null

            // Validações simples, antes de contactar o servidor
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

            // Desativa o botão enquanto espera, para evitar cliques repetidos
            binding.btnEntrar.isEnabled = false

            // Pede ao Firebase para iniciar sessão; a resposta chega mais tarde, no listener
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { tarefa ->
                    binding.btnEntrar.isEnabled = true
                    // Sucesso: abre a lista e fecha o início de sessão
                    if (tarefa.isSuccessful) {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    } else {
                        // Credenciais erradas e conta inexistente dão a mesma mensagem,
                        // para não revelar que emails estão registados
                        val mensagem = when (tarefa.exception) {
                            is FirebaseAuthInvalidCredentialsException,
                            is FirebaseAuthInvalidUserException -> R.string.erro_login_credenciais
                            else -> R.string.erro_login_generico
                        }
                        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
                    }
                }
        }

        // Ligação para o ecrã de registo
        binding.tvCriarConta.setOnClickListener {
            startActivity(Intent(this, RegistoActivity::class.java))
        }

        // Ligação para a recuperação da password, levando o email que já foi escrito
        binding.tvRecuperarPassword.setOnClickListener {
            val intent = Intent(this, RecuperarPasswordActivity::class.java)
            intent.putExtra("email", binding.etEmail.text.toString().trim())
            startActivity(intent)
        }
    }
}