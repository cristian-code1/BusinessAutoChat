package br.com.businessautochat.ui.replies

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.setPadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import br.com.businessautochat.BusinessAutoChatApp
import br.com.businessautochat.data.entity.QuickReply
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/** Cadastro local de respostas rápidas. Não envia mensagens automaticamente. */
class RepliesFragment : Fragment() {
    private val dao by lazy { (requireActivity().application as BusinessAutoChatApp).database.quickReplyDao() }
    private var editingId: Long? = null
    private lateinit var titleInput: TextInputEditText
    private lateinit var keywordInput: TextInputEditText
    private lateinit var bodyInput: TextInputEditText
    private lateinit var categoryInput: Spinner
    private lateinit var saveButton: MaterialButton
    private lateinit var list: LinearLayout

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val context = requireContext()
        val scroll = ScrollView(context)
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16))
        }
        scroll.addView(root)

        root.addView(TextView(context).apply {
            text = "Respostas rápidas"
            textSize = 22f
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        root.addView(TextView(context).apply {
            text = "Crie mensagens reutilizáveis para agilizar o atendimento. Copiar uma resposta não envia a mensagem."
            textSize = 14f
            setPadding(0, dp(6), 0, dp(16))
        })

        titleInput = field(root, "Título", "Ex.: Primeiro contato")
        keywordInput = field(root, "Atalho (opcional)", "Ex.: /boasvindas")
        bodyInput = field(root, "Mensagem", "Digite o texto da resposta", multiline = true)
        categoryInput = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item,
                listOf("Geral", "Boas-vindas", "Ausência", "Acompanhamento", "Pós-venda"))
        }
        root.addView(TextView(context).apply { text = "Categoria"; textSize = 14f; setPadding(0, dp(8), 0, dp(4)) })
        root.addView(categoryInput, LinearLayout.LayoutParams(-1, -2))

        saveButton = MaterialButton(context).apply {
            text = "Salvar resposta"
            setOnClickListener { saveReply() }
        }
        root.addView(saveButton, matchWrap())
        root.addView(MaterialButton(context).apply {
            text = "Limpar formulário"
            setOnClickListener { clearForm() }
        }, matchWrap())

        root.addView(TextView(context).apply {
            text = "Respostas cadastradas"
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(22), 0, dp(8))
        })
        list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        root.addView(list, matchWrap())
        return scroll
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewLifecycleOwner.lifecycleScope.launch {
            dao.getAll().collectLatest { render(it) }
        }
    }

    private fun field(parent: LinearLayout, label: String, hintText: String, multiline: Boolean = false): TextInputEditText {
        val layout = TextInputLayout(requireContext()).apply {
            hint = label
            boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE
        }
        val edit = TextInputEditText(layout.context).apply {
            hint = hintText
            textSize = 16f
            if (multiline) {
                minLines = 4
                maxLines = 8
                gravity = Gravity.TOP
            }
        }
        layout.addView(edit)
        parent.addView(layout, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
        return edit
    }

    private fun saveReply() {
        val title = titleInput.text?.toString()?.trim().orEmpty()
        val body = bodyInput.text?.toString()?.trim().orEmpty()
        val keyword = keywordInput.text?.toString()?.trim().orEmpty()
        if (title.isBlank() || body.isBlank()) {
            Toast.makeText(requireContext(), "Informe o título e o texto da mensagem.", Toast.LENGTH_LONG).show()
            return
        }
        val category = categoryInput.selectedItemPosition
        val reply = QuickReply(
            id = editingId ?: 0L,
            title = title,
            keyword = keyword,
            body = body,
            isWelcome = category == 1,
            isAway = category == 2,
            isFollowUp = category == 3,
            isPostSale = category == 4
        )
        viewLifecycleOwner.lifecycleScope.launch {
            if (editingId == null) dao.insert(reply) else dao.update(reply)
            Toast.makeText(requireContext(), if (editingId == null) "Resposta cadastrada." else "Resposta atualizada.", Toast.LENGTH_SHORT).show()
            clearForm()
        }
    }

    private fun render(items: List<QuickReply>) {
        list.removeAllViews()
        if (items.isEmpty()) {
            list.addView(TextView(requireContext()).apply {
                text = "Nenhuma resposta cadastrada."
                setPadding(0, dp(8), 0, dp(16))
            })
            return
        }
        items.forEach { reply ->
            val card = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12))
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(android.graphics.Color.TRANSPARENT)
                    cornerRadius = dp(8).toFloat()
                    setStroke(dp(1), 0xFFCCCCCC.toInt())
                }
            }
            val category = when {
                reply.isWelcome -> "Boas-vindas"
                reply.isAway -> "Ausência"
                reply.isFollowUp -> "Acompanhamento"
                reply.isPostSale -> "Pós-venda"
                else -> "Geral"
            }
            card.addView(TextView(requireContext()).apply {
                text = reply.title
                textSize = 17f
                setTypeface(null, android.graphics.Typeface.BOLD)
            })
            card.addView(TextView(requireContext()).apply {
                text = "Categoria: $category${if (reply.keyword.isNotBlank()) "\nAtalho: ${reply.keyword}" else ""}\n\n${reply.body}"
                textSize = 14f
                setPadding(0, dp(5), 0, dp(8))
            })
            val actions = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.END
            }
            actions.addView(MaterialButton(requireContext()).apply {
                text = "Copiar"
                setOnClickListener {
                    val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText(reply.title, reply.body))
                    Toast.makeText(requireContext(), "Mensagem copiada.", Toast.LENGTH_SHORT).show()
                }
            })
            actions.addView(MaterialButton(requireContext()).apply {
                text = "Editar"
                setOnClickListener { loadForEdit(reply) }
            })
            actions.addView(MaterialButton(requireContext()).apply {
                text = "Excluir"
                setOnClickListener {
                    androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Excluir resposta?")
                        .setMessage("Esta ação não pode ser desfeita.")
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Excluir") { _, _ ->
                            viewLifecycleOwner.lifecycleScope.launch { dao.delete(reply) }
                        }
                        .show()
                }
            })
            card.addView(actions)
            list.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
        }
    }

    private fun loadForEdit(reply: QuickReply) {
        editingId = reply.id
        titleInput.setText(reply.title)
        keywordInput.setText(reply.keyword)
        bodyInput.setText(reply.body)
        categoryInput.setSelection(when {
            reply.isWelcome -> 1
            reply.isAway -> 2
            reply.isFollowUp -> 3
            reply.isPostSale -> 4
            else -> 0
        })
        saveButton.text = "Atualizar resposta"
        titleInput.requestFocus()
    }

    private fun clearForm() {
        editingId = null
        titleInput.text?.clear()
        keywordInput.text?.clear()
        bodyInput.text?.clear()
        categoryInput.setSelection(0)
        saveButton.text = "Salvar resposta"
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
}
