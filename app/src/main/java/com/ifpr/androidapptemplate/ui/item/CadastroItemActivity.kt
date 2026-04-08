package com.ifpr.androidapptemplate.ui.item

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.ifpr.androidapptemplate.R
import com.ifpr.androidapptemplate.model.Item

class CadastroItemActivity : AppCompatActivity() {

    private lateinit var nomeEditText: EditText
    private lateinit var descricaoEditText: EditText
    private lateinit var quantidadeEditText: EditText
    private lateinit var categoriaEditText: EditText
    private lateinit var salvarButton: Button
    private lateinit var cancelarButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro_item)

        nomeEditText = findViewById(R.id.editTextNomeItem)
        descricaoEditText = findViewById(R.id.editTextDescricaoItem)
        quantidadeEditText = findViewById(R.id.editTextQuantidadeItem)
        categoriaEditText = findViewById(R.id.editTextCategoriaItem)
        salvarButton = findViewById(R.id.buttonSalvarItem)
        cancelarButton = findViewById(R.id.buttonCancelarItem)

        salvarButton.setOnClickListener { salvarItem() }
        cancelarButton.setOnClickListener { finish() }
    }

    private fun salvarItem() {
        val nome = nomeEditText.text.toString().trim()
        val descricao = descricaoEditText.text.toString().trim()
        val quantidadeTexto = quantidadeEditText.text.toString().trim()
        val categoria = categoriaEditText.text.toString().trim()

        if (nome.isEmpty() || quantidadeTexto.isEmpty()) {
            Toast.makeText(this, "Preencha ao menos nome e quantidade.", Toast.LENGTH_SHORT).show()
            return
        }

        val quantidade = quantidadeTexto.toIntOrNull()
        if (quantidade == null || quantidade < 0) {
            Toast.makeText(this, "Informe uma quantidade valida.", Toast.LENGTH_SHORT).show()
            return
        }

        val usuarioAtual = FirebaseAuth.getInstance().currentUser
        if (usuarioAtual == null) {
            Toast.makeText(this, "Faca login para cadastrar um item.", Toast.LENGTH_SHORT).show()
            return
        }

        val database = FirebaseDatabase.getInstance().getReference("itens").child(usuarioAtual.uid)
        val itemId = database.push().key

        if (itemId == null) {
            Toast.makeText(this, "Nao foi possivel gerar o ID do item.", Toast.LENGTH_SHORT).show()
            return
        }

        val item = Item(
            id = itemId,
            nome = nome,
            endereco = "",
            categoria = categoria,
            quantidade = quantidade,
            descricao = descricao
        )

        salvarButton.isEnabled = false

        database.child(itemId).setValue(item)
            .addOnSuccessListener {
                Toast.makeText(this, "Item cadastrado com sucesso!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { exception ->
                salvarButton.isEnabled = true
                Toast.makeText(this, "Erro ao salvar item: ${exception.message}", Toast.LENGTH_LONG)
                    .show()
            }
    }
}
