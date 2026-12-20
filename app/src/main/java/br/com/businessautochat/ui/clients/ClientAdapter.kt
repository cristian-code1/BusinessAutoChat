package br.com.businessautochat.ui.clients

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import br.com.businessautochat.data.entity.Client
import br.com.businessautochat.databinding.ItemClientBinding

class ClientAdapter(
    private val onClick: (Client) -> Unit,
    private val onLongClick: (Client) -> Unit
) : ListAdapter<Client, ClientAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Client>() {
            override fun areItemsTheSame(a: Client, b: Client) = a.id == b.id
            override fun areContentsTheSame(a: Client, b: Client) = a == b
        }
    }

    inner class VH(val binding: ItemClientBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemClientBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val client = getItem(position)
        holder.binding.apply {
            txtName.text = client.name
            txtPhone.text = if (client.phone.isNotBlank()) client.phone else "Sem telefone"
            txtTags.text = if (client.tags.isNotBlank()) "🏷 ${client.tags}" else ""
            txtSegment.text = "Segmento: ${client.segment}"
            root.setOnClickListener { onClick(client) }
            root.setOnLongClickListener {
                onLongClick(client)
                true
            }
        }
    }
}
