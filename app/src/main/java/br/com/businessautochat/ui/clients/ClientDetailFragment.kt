package br.com.businessautochat.ui.clients

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import br.com.businessautochat.BusinessAutoChatApp
import br.com.businessautochat.R
import br.com.businessautochat.data.entity.Client
import br.com.businessautochat.databinding.FragmentClientDetailBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ClientDetailFragment : Fragment() {

    private var _binding: FragmentClientDetailBinding? = null
    private val binding get() = _binding!!

    private val args: ClientDetailFragmentArgs by navArgs()
    private val repository by lazy {
        (requireActivity().application as BusinessAutoChatApp).clientRepository
    }

    private var client: Client? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClientDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            client = repository.getClient(args.clientId)
            client?.let { bind(it) }
        }

        binding.btnWhatsApp.setOnClickListener {
            client?.let { openWhatsApp(it.phone) }
        }

        binding.btnEdit.setOnClickListener {
            val action = ClientDetailFragmentDirections.actionDetailToForm(args.clientId)
            findNavController().navigate(action)
        }

        binding.btnDelete.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.confirm_delete)
                .setMessage("Excluir ${client?.name}?")
                .setPositiveButton(R.string.delete) { _, _ ->
                    viewLifecycleOwner.lifecycleScope.launch {
                        client?.let { repository.deleteClient(it) }
                        findNavController().navigateUp()
                    }
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }

    private fun bind(c: Client) {
        binding.txtName.text = c.name
        binding.txtPhone.text = "Telefone: ${c.phone.ifBlank { "—" }}"
        binding.txtEmail.text = "E-mail: ${c.email.ifBlank { "—" }}"
        binding.txtAddress.text = "Endereço: ${c.address.ifBlank { "—" }}"
        binding.txtTags.text = if (c.tags.isNotBlank()) "🏷 ${c.tags}" else ""
        binding.txtSegment.text = "Segmento: ${c.segment}"
        binding.txtNotes.text = if (c.notes.isNotBlank()) "Obs: ${c.notes}" else ""
    }

    private fun openWhatsApp(raw: String) {
        val digits = raw.filter { it.isDigit() }
        if (digits.isBlank()) {
            Toast.makeText(requireContext(), "Cadastre o telefone com DDI e DDD.", Toast.LENGTH_SHORT).show()
            return
        }
        val uri = Uri.parse("https://wa.me/$digits")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Não foi possível abrir o WhatsApp.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
