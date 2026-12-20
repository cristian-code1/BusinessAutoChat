package br.com.businessautochat.ui.catalog

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.view.setPadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import br.com.businessautochat.BusinessAutoChatApp
import br.com.businessautochat.data.entity.Product
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

/** Catálogo independente de produtos e serviços oferecidos pela empresa. */
class CatalogFragment : Fragment() {
    private val dao by lazy { (requireActivity().application as BusinessAutoChatApp).database.productDao() }
    private var editingId: Long? = null
    private var resultsJob: Job? = null
    private lateinit var name: TextInputEditText
    private lateinit var description: TextInputEditText
    private lateinit var price: TextInputEditText
    private lateinit var stock: TextInputEditText
    private lateinit var category: TextInputEditText
    private lateinit var search: TextInputEditText
    private lateinit var list: LinearLayout
    private lateinit var saveButton: MaterialButton

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val context = requireContext()
        val scroll = ScrollView(context)
        val root = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16)) }
        scroll.addView(root)
        root.addView(TextView(context).apply {
            text = "Catálogo de produtos e serviços"; textSize = 21f
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        root.addView(TextView(context).apply {
            text = "Cadastre os itens oferecidos pela Soberano Capital."; textSize = 14f
            setPadding(0, dp(6), 0, dp(16))
        })
        name = field(root, "Nome do produto/serviço", "Ex.: Avaliação veicular")
        description = field(root, "Descrição", "Detalhes do item")
        price = field(root, "Preço (R$)", "0,00", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        stock = field(root, "Estoque (opcional)", "0", InputType.TYPE_CLASS_NUMBER)
        category = field(root, "Categoria", "Ex.: Serviços")
        saveButton = MaterialButton(context).apply { text = "Salvar item"; setOnClickListener { save() } }
        root.addView(saveButton, params())
        root.addView(MaterialButton(context).apply { text = "Limpar"; setOnClickListener { clear() } }, params())
        root.addView(TextView(context).apply {
            text = "Itens cadastrados"; textSize = 18f; setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(22), 0, dp(8))
        })
        search = field(root, "Pesquisar no catálogo", "Nome, descrição ou categoria")
        list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        root.addView(list, params())
        return scroll
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observe("")
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = observe(s?.toString().orEmpty())
            override fun afterTextChanged(s: android.text.Editable?) = Unit
        })
    }

    private fun observe(query: String) {
        resultsJob?.cancel()
        resultsJob = viewLifecycleOwner.lifecycleScope.launch {
            (if (query.isBlank()) dao.getAll() else dao.search(query)).collectLatest { render(it) }
        }
    }

    private fun field(parent: LinearLayout, label: String, hint: String, type: Int = InputType.TYPE_CLASS_TEXT): TextInputEditText {
        val layout = TextInputLayout(requireContext()).apply { this.hint = label; boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE }
        val edit = TextInputEditText(layout.context).apply { this.hint = hint; inputType = type; textSize = 16f }
        layout.addView(edit)
        parent.addView(layout, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
        return edit
    }

    private fun save() {
        val itemName = name.text?.toString()?.trim().orEmpty()
        val itemDescription = description.text?.toString()?.trim().orEmpty()
        val rawPrice = price.text?.toString()?.trim().orEmpty()
        val normalized = if (rawPrice.contains(',')) rawPrice.replace(".", "").replace(',', '.') else rawPrice
        val itemPrice = normalized.toDoubleOrNull()
        val itemStock = stock.text?.toString()?.trim().orEmpty().ifBlank { "0" }.toIntOrNull()
        val itemCategory = category.text?.toString()?.trim().orEmpty().ifBlank { "Geral" }
        if (itemName.isBlank() || itemPrice == null || itemPrice < 0 || itemStock == null || itemStock < 0) {
            Toast.makeText(requireContext(), "Informe nome, preço e estoque válidos.", Toast.LENGTH_LONG).show(); return
        }
        val item = Product(id = editingId ?: 0L, name = itemName, description = itemDescription,
            price = itemPrice, stock = itemStock, category = itemCategory)
        viewLifecycleOwner.lifecycleScope.launch {
            if (editingId == null) dao.insert(item) else dao.update(item)
            Toast.makeText(requireContext(), "Item salvo no catálogo.", Toast.LENGTH_SHORT).show()
            clear()
        }
    }

    private fun render(items: List<Product>) {
        if (!::list.isInitialized) return
        list.removeAllViews()
        if (items.isEmpty()) {
            list.addView(TextView(requireContext()).apply { text = "Nenhum item no catálogo."; setPadding(0, dp(8), 0, dp(16)) }); return
        }
        items.forEach { item ->
            val card = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12)) }
            val money = NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(item.price)
            card.addView(TextView(requireContext()).apply { text = item.name; textSize = 17f; setTypeface(null, android.graphics.Typeface.BOLD) })
            card.addView(TextView(requireContext()).apply { text = "Categoria: ${item.category}\nPreço: $money\nEstoque: ${item.stock}\n${item.description}"; setPadding(0, dp(5), 0, dp(8)) })
            val actions = LinearLayout(requireContext()).apply { gravity = android.view.Gravity.END }
            actions.addView(MaterialButton(requireContext()).apply { text = "Editar"; setOnClickListener { load(item) } })
            actions.addView(MaterialButton(requireContext()).apply {
                text = "Excluir"
                setOnClickListener {
                    androidx.appcompat.app.AlertDialog.Builder(requireContext()).setTitle("Excluir item?")
                        .setMessage("O item será removido do catálogo.").setNegativeButton("Cancelar", null)
                        .setPositiveButton("Excluir") { _, _ -> viewLifecycleOwner.lifecycleScope.launch { dao.delete(item) } }.show()
                }
            })
            card.addView(actions)
            list.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
        }
    }

    private fun load(item: Product) {
        editingId = item.id; name.setText(item.name); description.setText(item.description)
        price.setText(item.price.toString().replace('.', ',')); stock.setText(item.stock.toString()); category.setText(item.category)
        saveButton.text = "Atualizar item"
    }

    private fun clear() {
        editingId = null
        listOf(name, description, price, stock, category).forEach { it.text?.clear() }
        saveButton.text = "Salvar item"
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun params() = LinearLayout.LayoutParams(-1, -2)
}
