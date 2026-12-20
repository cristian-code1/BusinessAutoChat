package br.com.businessautochat.ui.products

import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.graphics.drawable.GradientDrawable
import android.widget.*
import androidx.core.view.setPadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import br.com.businessautochat.BusinessAutoChatApp
import br.com.businessautochat.data.entity.Opportunity
import br.com.businessautochat.data.entity.Client
import br.com.businessautochat.data.entity.OpportunityHistory
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Job
import java.text.NumberFormat
import java.util.Locale

/** Módulo de oportunidades de veículos com financiamento em atraso. */
class ProductsFragment : Fragment() {
    private val database by lazy { (requireActivity().application as BusinessAutoChatApp).database }
    private val dao by lazy { database.opportunityDao() }
    private val clientDao by lazy { database.clientDao() }
    private val historyDao by lazy { database.opportunityHistoryDao() }
    private var selectedClientId: Long? = null
    private var selectedClientName: String? = null
    private var clientSelectionChanged = false
    private var editingId: Long? = null
    private var resultsJob: Job? = null
    private lateinit var vehicle: TextInputEditText
    private lateinit var year: TextInputEditText
    private lateinit var overdue: TextInputEditText
    private lateinit var settlement: TextInputEditText
    private lateinit var lender: TextInputEditText
    private lateinit var owner: TextInputEditText
    private lateinit var phone: TextInputEditText
    private lateinit var search: TextInputEditText
    private lateinit var list: LinearLayout
    private lateinit var saveButton: MaterialButton

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val context = requireContext()
        val scroll = ScrollView(context)
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16))
        }
        scroll.addView(root)

        root.addView(TextView(context).apply {
            text = "Oportunidades de veículos"
            textSize = 21f
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        root.addView(TextView(context).apply {
            text = "Cadastre veículos com financiamento em atraso e acompanhe as oportunidades."
            textSize = 14f
            setPadding(0, dp(6), 0, dp(16))
        })

        vehicle = field(root, "Marca e modelo do veículo", "Ex.: Toyota Corolla")
        year = field(root, "Ano/modelo", "Ex.: 2020/2021", InputType.TYPE_CLASS_TEXT)
        overdue = field(root, "Parcelas vencidas", "Ex.: 4", InputType.TYPE_CLASS_NUMBER)
        settlement = field(root, "Valor atualizado para quitação (R$)", "Ex.: 28500,00", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        lender = field(root, "Banco ou financeira", "Ex.: Santander")
        owner = field(root, "Nome do proprietário", "Nome completo")
        phone = field(root, "Telefone/WhatsApp", "DDD + número", InputType.TYPE_CLASS_PHONE)

        root.addView(MaterialButton(context).apply {
            text = "Vincular a um cliente (opcional)"
            setOnClickListener { chooseClient() }
        }, matchWrap())
        root.addView(TextView(context).apply {
            text = "O vínculo com cliente é opcional. O contato do proprietário continua salvo na oportunidade."
            textSize = 12f
            setPadding(0, 0, 0, dp(8))
        })

        saveButton = MaterialButton(context).apply {
            text = "Salvar oportunidade"
            setOnClickListener { saveOpportunity() }
        }
        root.addView(saveButton, matchWrap())
        root.addView(MaterialButton(context).apply {
            text = "Limpar formulário"
            setOnClickListener { clearForm() }
        }, matchWrap())

        root.addView(TextView(context).apply {
            text = "Oportunidades cadastradas"
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(22), 0, dp(8))
        })
        search = field(root, "Pesquisar veículo, banco ou proprietário", "Digite para pesquisar")
        list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        root.addView(list, matchWrap())

        return scroll
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeOpportunities("")
        search.addTextChangedListener(SimpleTextWatcher { query -> observeOpportunities(query) })
    }

    private fun observeOpportunities(query: String) {
        resultsJob?.cancel()
        resultsJob = viewLifecycleOwner.lifecycleScope.launch {
            val source = if (query.isBlank()) dao.getAll() else dao.search(query)
            source.collectLatest { render(it) }
        }
    }

    private fun field(parent: LinearLayout, label: String, hint: String, inputType: Int = InputType.TYPE_CLASS_TEXT): TextInputEditText {
        val layout = TextInputLayout(requireContext()).apply {
            this.hint = label
            boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE
        }
        val edit = TextInputEditText(layout.context).apply {
            this.hint = hint
            this.inputType = inputType
            textSize = 16f
        }
        layout.addView(edit)
        parent.addView(layout, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
        return edit
    }

    private fun saveOpportunity() {
        val v = vehicle.text?.toString()?.trim().orEmpty()
        val y = year.text?.toString()?.trim().orEmpty()
        val p = overdue.text?.toString()?.trim()?.toIntOrNull()
        val enteredAmount = settlement.text?.toString()?.trim().orEmpty()
        val rawAmount = if (enteredAmount.contains(',')) enteredAmount.replace(".", "").replace(',', '.') else enteredAmount
        val amount = rawAmount.toDoubleOrNull()
        val bank = lender.text?.toString()?.trim().orEmpty()
        val ownerName = owner.text?.toString()?.trim().orEmpty()
        val ownerPhone = phone.text?.toString()?.trim().orEmpty()
        if (v.isBlank() || y.isBlank() || p == null || p < 0 || amount == null || amount < 0 || bank.isBlank() || ownerName.isBlank() || ownerPhone.isBlank()) {
            Toast.makeText(requireContext(), "Preencha todos os campos corretamente.", Toast.LENGTH_LONG).show()
            return
        }
        val existingId = editingId ?: 0L
        val isNew = editingId == null
        viewLifecycleOwner.lifecycleScope.launch {
            val previous = if (isNew) null else dao.getById(existingId)
            val opportunity = Opportunity(
                id = existingId,
                vehicle = v,
                modelYear = y,
                overdueInstallments = p,
                settlementAmount = amount,
                lender = bank,
                ownerName = ownerName,
                ownerPhone = ownerPhone,
                status = previous?.status ?: "nova",
                clientId = if (clientSelectionChanged) selectedClientId else previous?.clientId,
                notes = previous?.notes.orEmpty(),
                createdAt = previous?.createdAt ?: System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            val savedId = if (isNew) dao.insert(opportunity) else {
                dao.update(opportunity)
                existingId
            }
            historyDao.insert(OpportunityHistory(
                opportunityId = savedId,
                eventType = if (isNew) "criacao" else "atualizacao",
                description = if (isNew) "Oportunidade cadastrada no funil." else "Dados da oportunidade atualizados."
            ))
            Toast.makeText(requireContext(), if (isNew) "Oportunidade cadastrada." else "Oportunidade atualizada.", Toast.LENGTH_SHORT).show()
            clearForm()
        }
    }

    private fun render(items: List<Opportunity>) {
        if (!::list.isInitialized) return
        list.removeAllViews()
        if (items.isEmpty()) {
            list.addView(TextView(requireContext()).apply { text = "Nenhuma oportunidade cadastrada."; setPadding(0, dp(8), 0, dp(16)) })
            return
        }
        items.forEach { item ->
            val card = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12))
                background = GradientDrawable().apply {
                    setColor(android.graphics.Color.TRANSPARENT)
                    cornerRadius = dp(8).toFloat()
                    setStroke(dp(1), 0xFFCCCCCC.toInt())
                }
            }
            val money = NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(item.settlementAmount)
            card.addView(TextView(requireContext()).apply { text = "${item.vehicle} — ${item.modelYear}"; textSize = 17f; setTypeface(null, android.graphics.Typeface.BOLD) })
            card.addView(TextView(requireContext()).apply {
                text = "Etapa: ${statusLabel(item.status)}\nParcelas vencidas: ${item.overdueInstallments}\nQuitação: $money\nFinanceira: ${item.lender}\nProprietário: ${item.ownerName}\nWhatsApp: ${item.ownerPhone}"
                textSize = 14f
                setPadding(0, dp(5), 0, dp(8))
            })
            if (item.clientId != null) {
                viewLifecycleOwner.lifecycleScope.launch {
                    val linkedClient = clientDao.getById(item.clientId)
                    if (linkedClient != null && isAdded) {
                        card.addView(TextView(requireContext()).apply {
                            text = "Cliente vinculado: ${linkedClient.name}"
                            textSize = 13f
                            setPadding(0, 0, 0, dp(8))
                        }, card.indexOfChild(card.getChildAt(1)) + 1)
                    }
                }
            }
            val actions = LinearLayout(requireContext()).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END }
            actions.addView(MaterialButton(requireContext()).apply {
                text = "Etapa"
                setOnClickListener { changeStatus(item) }
            })
            actions.addView(MaterialButton(requireContext()).apply {
                text = "Histórico"
                setOnClickListener { showHistory(item) }
            })
            actions.addView(MaterialButton(requireContext()).apply {
                text = "Editar"
                setOnClickListener { loadForEdit(item) }
            })
            actions.addView(MaterialButton(requireContext()).apply {
                text = "Excluir"
                setOnClickListener {
                    androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Excluir oportunidade?")
                        .setMessage("Esta ação não pode ser desfeita.")
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Excluir") { _, _ -> viewLifecycleOwner.lifecycleScope.launch {
                            historyDao.deleteForOpportunity(item.id)
                            dao.delete(item)
                        } }
                        .show()
                }
            })
            card.addView(actions)
            list.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
        }
    }

    private fun loadForEdit(item: Opportunity) {
        editingId = item.id
        vehicle.setText(item.vehicle)
        year.setText(item.modelYear)
        overdue.setText(item.overdueInstallments.toString())
        settlement.setText(item.settlementAmount.toString().replace('.', ','))
        lender.setText(item.lender)
        owner.setText(item.ownerName)
        phone.setText(item.ownerPhone)
        selectedClientId = item.clientId
        clientSelectionChanged = false
        saveButton.text = "Atualizar oportunidade"
        vehicle.requestFocus()
    }

    private fun clearForm() {
        editingId = null
        listOf(vehicle, year, overdue, settlement, lender, owner, phone).forEach { it.text?.clear() }
        selectedClientId = null
        selectedClientName = null
        clientSelectionChanged = false
        saveButton.text = "Salvar oportunidade"
    }

    private val statusValues = listOf("nova", "em_contato", "em_analise", "proposta", "negociacao", "convertida", "perdida")

    private fun statusLabel(value: String): String = when (value) {
        "em_contato" -> "Em contato"
        "em_analise" -> "Em análise"
        "proposta" -> "Proposta"
        "negociacao" -> "Negociação"
        "convertida" -> "Convertida"
        "perdida" -> "Perdida"
        else -> "Nova"
    }

    private fun changeStatus(item: Opportunity) {
        val labels = statusValues.map { statusLabel(it) }.toTypedArray()
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Alterar etapa comercial")
            .setItems(labels) { _, which ->
                val newStatus = statusValues[which]
                if (newStatus != item.status) viewLifecycleOwner.lifecycleScope.launch {
                    dao.update(item.copy(status = newStatus, updatedAt = System.currentTimeMillis()))
                    historyDao.insert(OpportunityHistory(
                        opportunityId = item.id,
                        eventType = "status",
                        description = "Etapa alterada de ${statusLabel(item.status)} para ${statusLabel(newStatus)}."
                    ))
                }
            }.setNegativeButton("Cancelar", null).show()
    }

    private fun chooseClient() {
        viewLifecycleOwner.lifecycleScope.launch {
            val clients = clientDao.getAll().first()
            if (clients.isEmpty()) {
                Toast.makeText(requireContext(), "Cadastre um cliente antes de vinculá-lo.", Toast.LENGTH_LONG).show()
                return@launch
            }
            val labels = (listOf("Sem vínculo") + clients.map { "${it.name} — ${it.phone}" }).toTypedArray()
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Vincular cliente")
                .setItems(labels) { _, which ->
                    if (which == 0) {
                        selectedClientId = null
                        selectedClientName = null
                        clientSelectionChanged = true
                    } else {
                        val client = clients[which - 1]
                        selectedClientId = client.id
                        selectedClientName = client.name
                        clientSelectionChanged = true
                    }
                    Toast.makeText(requireContext(), selectedClientName?.let { "Cliente: $it" } ?: "Sem cliente vinculado", Toast.LENGTH_SHORT).show()
                }.setNegativeButton("Cancelar", null).show()
        }
    }

    private fun showHistory(item: Opportunity) {
        viewLifecycleOwner.lifecycleScope.launch {
            val entries = historyDao.getForOpportunity(item.id).first()
            val formatter = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
            val content = if (entries.isEmpty()) "Nenhum registro no histórico." else entries.joinToString("\n\n") {
                "${formatter.format(java.util.Date(it.createdAt))} — ${it.description}"
            }
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Histórico — ${item.vehicle}")
                .setMessage(content)
                .setPositiveButton("Adicionar observação") { _, _ -> addHistoryNote(item) }
                .setNegativeButton("Fechar", null)
                .show()
        }
    }

    private fun addHistoryNote(item: Opportunity) {
        val input = android.widget.EditText(requireContext()).apply {
            hint = "Descreva o contato ou andamento da negociação"
            minLines = 3
            gravity = Gravity.TOP
        }
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Nova observação")
            .setView(input)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Salvar") { _, _ ->
                val note = input.text.toString().trim()
                if (note.isNotBlank()) viewLifecycleOwner.lifecycleScope.launch {
                    historyDao.insert(OpportunityHistory(opportunityId = item.id, eventType = "observacao", description = note))
                    Toast.makeText(requireContext(), "Observação registrada.", Toast.LENGTH_SHORT).show()
                }
            }.show()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
}

private class SimpleTextWatcher(private val onChange: (String) -> Unit) : android.text.TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { onChange(s?.toString().orEmpty()) }
    override fun afterTextChanged(s: android.text.Editable?) = Unit
}
