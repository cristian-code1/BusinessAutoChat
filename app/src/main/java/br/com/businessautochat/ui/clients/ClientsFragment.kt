package br.com.businessautochat.ui.clients

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import br.com.businessautochat.BusinessAutoChatApp
import br.com.businessautochat.R
import br.com.businessautochat.databinding.FragmentClientsBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ClientsFragment : Fragment() {

    private var _binding: FragmentClientsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ClientsViewModel by viewModels {
        ClientsViewModel.Factory(
            (requireActivity().application as BusinessAutoChatApp).clientRepository
        )
    }

    private lateinit var adapter: ClientAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClientsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ClientAdapter(
            onClick = { client ->
                val action = ClientsFragmentDirections.actionClientsToDetail(client.id)
                findNavController().navigate(action)
            },
            onLongClick = { client ->
                confirmDelete(client)
            }
        )

        binding.recyclerClients.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerClients.adapter = adapter

        binding.searchEdit.doAfterTextChanged { text ->
            viewModel.setSearch(text?.toString().orEmpty())
        }

        binding.fabAdd.setOnClickListener {
            val action = ClientsFragmentDirections.actionClientsToForm(-1L)
            findNavController().navigate(action)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.clients.collectLatest { list ->
                adapter.submitList(list)
                binding.emptyText.visibility =
                    if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun confirmDelete(client: br.com.businessautochat.data.entity.Client) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.confirm_delete)
            .setMessage("Excluir ${client.name}?")
            .setPositiveButton(R.string.delete) { _, _ ->
                viewModel.deleteClient(client)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
