package br.com.businessautochat.ui.clients

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import br.com.businessautochat.BusinessAutoChatApp
import br.com.businessautochat.data.entity.Client
import br.com.businessautochat.databinding.FragmentClientFormBinding
import kotlinx.coroutines.launch

class ClientFormFragment : Fragment() {

    private var _binding: FragmentClientFormBinding? = null
    private val binding get() = _binding!!

    private val args: ClientFormFragmentArgs by navArgs()
    private val repository by lazy {
        (requireActivity().application as BusinessAutoChatApp).clientRepository
    }

    private var existing: Client? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClientFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (args.clientId > 0) {
            viewLifecycleOwner.lifecycleScope.launch {
                existing = repository.getClient(args.clientId)
                existing?.let { fillForm(it) }
            }
        }

        binding.btnSave.setOnClickListener { save() }
    }

    private fun fillForm(c: Client) {
        binding.editName.setText(c.name)
        binding.editPhone.setText(c.phone)
        binding.editEmail.setText(c.email)
        binding.editAddress.setText(c.address)
        binding.editTags.setText(c.tags)
        binding.editSegment.setText(c.segment)
        binding.editNotes.setText(c.notes)
    }

    private fun save() {
        val name = binding.editName.text?.toString()?.trim().orEmpty()
        if (name.isBlank()) {
            Toast.makeText(requireContext(), "Informe o nome.", Toast.LENGTH_SHORT).show()
            return
        }

        val client = Client(
            id = existing?.id ?: 0,
            name = name,
            phone = binding.editPhone.text?.toString()?.trim().orEmpty(),
            email = binding.editEmail.text?.toString()?.trim().orEmpty(),
            address = binding.editAddress.text?.toString()?.trim().orEmpty(),
            tags = binding.editTags.text?.toString()?.trim().orEmpty(),
            segment = binding.editSegment.text?.toString()?.trim().orEmpty().ifBlank { "Geral" },
            notes = binding.editNotes.text?.toString()?.trim().orEmpty(),
            createdAt = existing?.createdAt ?: System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        viewLifecycleOwner.lifecycleScope.launch {
            if (existing == null) {
                repository.insertClient(client)
            } else {
                repository.updateClient(client)
            }
            Toast.makeText(requireContext(), "Cliente salvo.", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
