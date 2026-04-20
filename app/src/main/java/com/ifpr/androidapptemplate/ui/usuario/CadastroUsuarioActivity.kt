package com.ifpr.androidapptemplate.ui.usuario

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.ifpr.androidapptemplate.R

class CadastroUsuarioActivity : AppCompatActivity() {
    private lateinit var textCadastroUsuarioTitle: TextView
    private lateinit var registerNameEditText: EditText
    private lateinit var registerEmailEditText: EditText
    private lateinit var registerPasswordEditText: EditText
    private lateinit var registerConfirmPasswordEditText: EditText
    private lateinit var registerButton: Button
    private lateinit var sairButton: Button
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro_usuario)

        auth = FirebaseAuth.getInstance()

        textCadastroUsuarioTitle = findViewById(R.id.textCadastroUsuarioTitle)
        registerNameEditText = findViewById(R.id.registerNameEditText)
        registerEmailEditText = findViewById(R.id.registerEmailEditText)
        registerPasswordEditText = findViewById(R.id.registerPasswordEditText)
        registerConfirmPasswordEditText = findViewById(R.id.registerConfirmPasswordEditText)
        registerButton = findViewById(R.id.salvarButton)
        sairButton = findViewById(R.id.sairButton)

        registerButton.setOnClickListener {
            createAccount()
        }

        sairButton.setOnClickListener {
            finish()
        }
    }

    private fun createAccount() {
        val name = registerNameEditText.text.toString().trim()
        val email = registerEmailEditText.text.toString().trim()
        val password = registerPasswordEditText.text.toString().trim()
        val confirmPassword = registerConfirmPasswordEditText.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Por favor, preencha todos os campos.", Toast.LENGTH_SHORT)
                .show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "A senha deve ter no minimo 6 caracteres.", Toast.LENGTH_SHORT)
                .show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "As senhas nao coincidem.", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            registerButton.isEnabled = false

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    registerButton.isEnabled = true

                    if (task.isSuccessful) {
                        val user = auth.currentUser
                        if (user == null) {
                            Toast.makeText(
                                this,
                                "Nao foi possivel concluir o cadastro.",
                                Toast.LENGTH_LONG
                            ).show()
                            return@addOnCompleteListener
                        }

                        updateProfile(user, name)
                        sendEmailVerification(user)
                    } else {
                        val errorMessage = task.exception?.message ?: "Erro desconhecido"
                        Log.e("FirebaseAuth", "Erro ao cadastrar usuario: $errorMessage")
                        Toast.makeText(
                            this,
                            "Falha ao cadastrar novo usuario: $errorMessage",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        } catch (ex: Exception) {
            registerButton.isEnabled = true
            Log.e("FirebaseAuth", "Erro ao conectar com o Firebase", ex)
            Toast.makeText(
                this,
                "Falha ao conectar com o Firebase: ${ex.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun sendEmailVerification(user: FirebaseUser?) {
        user?.sendEmailVerification()
            ?.addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    auth.signOut()
                    Toast.makeText(
                        baseContext,
                        "Conta criada. Verifique o email ${user.email} antes de entrar.",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        baseContext,
                        "Conta criada, mas nao foi possivel enviar o email de verificacao.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun updateProfile(user: FirebaseUser?, displayName: String) {
        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(displayName)
            .build()

        user?.updateProfile(profileUpdates)
            ?.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(
                        baseContext,
                        "Nome do usuario atualizado com sucesso.",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        baseContext,
                        "Nao foi possivel atualizar o nome do usuario.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }
}
