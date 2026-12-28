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

/**
 * Ecrã de recuperação da password: o utilizador indica o email e o Firebase envia-lhe um
 * link para definir uma password nova.
 */
class RecuperarPasswordActivity : AppCompatActivity() {

    // ViewBinding criado só quando é usado (lazy)
    private val binding by lazy { ActivityRecuperarPasswordBinding.inflate(layoutInflater) }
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

        // Se o utilizador já tinha escrito o email no Login, aproveita-o
        binding.etEmail.setText(intent.getStringExtra("email") ?: "")

        // Enviar o link; «Voltar» fecha este ecrã e regressa ao início de sessão
        binding.btnEnviar.setOnClickListener { enviarLink() }
        binding.tvVoltar.setOnClickListener { finish() }
    }

    /** Valida o email e pede ao Firebase para enviar o link de recuperação. */
    private fun enviarLink() {
        // O email é aparado de espaços
        val email = binding.etEmail.text.toString().trim()

        // Esconde o erro e a confirmação da tentativa anterior
        binding.tilEmail.error = null
        binding.tvConfirmacao.visibility = View.GONE

        // Validações simples, antes de contactar o servidor
        if (email.isEmpty()) {
            binding.tilEmail.error = getString(R.string.erro_email_vazio)
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = getString(R.string.erro_email_invalido)
            return
        }

        // Desativa o botão enquanto espera pela resposta
        binding.btnEnviar.isEnabled = false

        // Pede ao Firebase para enviar o email; a resposta chega mais tarde, no listener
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