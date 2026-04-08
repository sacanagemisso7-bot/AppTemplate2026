package com.ifpr.androidapptemplate.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.ifpr.androidapptemplate.databinding.FragmentDashboardBinding
import com.ifpr.androidapptemplate.model.Item

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)

        binding.buttonSalvarItemDashboard.setOnClickListener {
            salvarItem()
        }

        return binding.root
    }

    private fun salvarItem() {
        val usuarioAtual = FirebaseAuth.getInstance().currentUser

        if (usuarioAtual == null) {
            Toast.makeText(requireContext(), "Faca login para cadastrar um item.", Toast.LENGTH_SHORT)
                .show()
            return
        }

        val nome = binding.editTextNome.text.toString().trim()
        val endereco = binding.editTextEndereco.text.toString().trim()
        val categoria = binding.editTextCategoria.text.toString().trim()
        val quantidadeTexto = binding.editTextQuantidade.text.toString().trim()
        val descricao = binding.editTextDescricao.text.toString().trim()

        if (nome.isEmpty() || endereco.isEmpty() || categoria.isEmpty() || quantidadeTexto.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Preencha nome, endereco, categoria e quantidade.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val quantidade = quantidadeTexto.toIntOrNull()
        if (quantidade == null || quantidade < 0) {
            Toast.makeText(requireContext(), "Informe uma quantidade valida.", Toast.LENGTH_SHORT)
                .show()
            return
        }

        val database = FirebaseDatabase.getInstance().getReference("itens")
            .child(usuarioAtual.uid)
        val itemId = database.push().key

        if (itemId == null) {
            Toast.makeText(requireContext(), "Nao foi possivel gerar o ID do item.", Toast.LENGTH_SHORT)
                .show()
            return
        }

        val item = Item(
            id = itemId,
            nome = nome,
            endereco = endereco,
            categoria = categoria,
            quantidade = quantidade,
            descricao = descricao
        )

        binding.buttonSalvarItemDashboard.isEnabled = false

        database.child(itemId).setValue(item)
            .addOnSuccessListener {
                binding.buttonSalvarItemDashboard.isEnabled = true
                binding.textDashboardStatus.visibility = View.VISIBLE
                binding.textDashboardStatus.text = "Item salvo com sucesso!"
                limparFormulario()
                Toast.makeText(requireContext(), "Item cadastrado com sucesso!", Toast.LENGTH_SHORT)
                    .show()
            }
            .addOnFailureListener { exception ->
                binding.buttonSalvarItemDashboard.isEnabled = true
                binding.textDashboardStatus.visibility = View.VISIBLE
                binding.textDashboardStatus.text = "Erro ao salvar item"
                Toast.makeText(
                    requireContext(),
                    "Erro ao salvar item: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun limparFormulario() {
        binding.editTextNome.text?.clear()
        binding.editTextEndereco.text?.clear()
        binding.editTextCategoria.text?.clear()
        binding.editTextQuantidade.text?.clear()
        binding.editTextDescricao.text?.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
