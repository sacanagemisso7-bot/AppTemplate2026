package com.ifpr.androidapptemplate.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.ifpr.androidapptemplate.databinding.FragmentHomeBinding
import com.ifpr.androidapptemplate.model.Item
import com.ifpr.androidapptemplate.ui.item.CadastroItemActivity
import com.ifpr.androidapptemplate.ui.item.ItemAdapter

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var itemAdapter: ItemAdapter
    private val itens = mutableListOf<Item>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        itemAdapter = ItemAdapter(itens)
        binding.recyclerViewItens.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewItens.adapter = itemAdapter

        binding.buttonNovoItem.setOnClickListener {
            startActivity(Intent(requireContext(), CadastroItemActivity::class.java))
        }

        carregarItens()
        return binding.root
    }

    private fun carregarItens() {
        val usuarioAtual = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (usuarioAtual == null) {
            itens.clear()
            itemAdapter.updateData(itens)
            binding.textSemItens.visibility = View.VISIBLE
            binding.textSemItens.text = "Faça login para visualizar os itens"
            return
        }

        val database = FirebaseDatabase.getInstance().getReference("itens").child(usuarioAtual.uid)
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                itens.clear()
                for (itemSnapshot in snapshot.children) {
                    val item = itemSnapshot.getValue(Item::class.java)
                    if (item != null) {
                        itens.add(item)
                    }
                }
                itemAdapter.updateData(itens)
                binding.textSemItens.visibility = if (itens.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onCancelled(error: DatabaseError) {
                binding.textSemItens.visibility = View.VISIBLE
                binding.textSemItens.text = "Erro ao carregar itens"
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
