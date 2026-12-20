package br.com.businessautochat.ui.finance

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import br.com.businessautochat.BusinessAutoChatApp
import br.com.businessautochat.data.entity.FinanceEntry
import br.com.businessautochat.data.entity.Client
import br.com.businessautochat.data.entity.Opportunity
import kotlinx.coroutines.flow.first
import br.com.businessautochat.databinding.FragmentFinanceBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class FinanceFragment : Fragment() {
    private var _binding: FragmentFinanceBinding? = null
    private val binding get() = _binding!!
    private val database by lazy { (requireActivity().application as BusinessAutoChatApp).database }
    private val financeDao by lazy { database.financeDao() }
    private val currency by lazy { NumberFormat.getCurrencyInstance(Locale("pt", "BR")) }
    private val dateFormat by lazy { SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFinanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnAddFinance.setOnClickListener { showEntryDialog() }
        viewLifecycleOwner.lifecycleScope.launch {
            val monthStart = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            val startAt = monthStart.timeInMillis
            val endAt = (monthStart.clone() as Calendar).apply { add(Calendar.MONTH, 1) }.timeInMillis
            val totals = combine(
                financeDao.receivedTotal(), financeDao.paidExpensesTotal(), financeDao.pendingReceivablesTotal()
            ) { received, expenses, receivables -> Triple(received, expenses, receivables) }
            val monthTotals = combine(
                financeDao.receivedBetween(startAt, endAt), financeDao.expensesBetween(startAt, endAt)
            ) { received, expenses -> received to expenses }
            combine(totals, financeDao.pendingExpensesTotal(), monthTotals) { total, pendingExpenses, month ->
                Triple(total, pendingExpenses, month)
            }.collectLatest { values ->
                val total = values.first
                binding.txtReceived.text = "Recebido: ${currency.format(total.first)}"
                binding.txtExpenses.text = "Despesas pagas: ${currency.format(total.second)}"
                binding.txtNet.text = "Saldo realizado: ${currency.format(total.first - total.second)}"
                binding.txtReceivables.text = "A receber: ${currency.format(total.third)}"
                binding.txtPendingExpenses.text = "Despesas pendentes: ${currency.format(values.second)}"
                binding.txtMonthReceived.text = "Recebido no mês: ${currency.format(values.third.first)}"
                binding.txtMonthExpenses.text = "Despesas pagas no mês: ${currency.format(values.third.second)}"
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            financeDao.getAll().collectLatest { renderEntries(it) }
        }
    }

    private fun showEntryDialog(existing: FinanceEntry? = null) {
        viewLifecycleOwner.lifecycleScope.launch {
            val clients = database.clientDao().getAll().first()
            val opportunities = database.opportunityDao().getAll().first()
            showEntryDialogWithLinks(existing, clients, opportunities)
        }
    }

    private fun showEntryDialogWithLinks(
        existing: FinanceEntry?,
        clients: List<Client>,
        opportunities: List<Opportunity>
    ) {
        val context = requireContext()
        var dueAt: Long? = existing?.dueAt
        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val type = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, listOf("Receita", "Despesa", "Comissão"))
            setSelection(when (existing?.type) { "despesa" -> 1; "comissao" -> 2; else -> 0 })
        }
        val description = field("Descrição").apply { setText(existing?.description.orEmpty()) }
        val category = field("Categoria").apply { setText(existing?.category.orEmpty()) }
        val amount = field("Valor em reais", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL).apply {
            existing?.let { setText(it.amount.toString()) }
        }
        val status = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, listOf("Pendente", "Pago / recebido"))
            setSelection(if (existing?.status == "pago") 1 else 0)
        }
        val dueDate = Button(context).apply { text = dueAt?.let { "Vencimento: ${dateFormat.format(Date(it))}" } ?: "Definir vencimento (opcional)" }
        dueDate.setOnClickListener {
            val calendar = Calendar.getInstance().apply { dueAt?.let { timeInMillis = it } }
            DatePickerDialog(context, { _, year, month, day ->
                calendar.set(year, month, day, 12, 0, 0)
                dueAt = calendar.timeInMillis
                dueDate.text = "Vencimento: ${dateFormat.format(calendar.time)}"
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }
        val clearDate = Button(context).apply {
            text = "Remover vencimento"
            setOnClickListener { dueAt = null; dueDate.text = "Definir vencimento (opcional)" }
        }
        val clientOptions = mutableListOf<Pair<Long?, String>>()
        clientOptions.add(null to "Sem cliente vinculado")
        clients.forEach { clientOptions.add(it.id to it.name) }
        if (existing?.clientId != null && clients.none { it.id == existing.clientId }) {
            clientOptions.add(existing.clientId to "Vínculo anterior de cliente (#${existing.clientId})")
        }
        val client = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, clientOptions.map { it.second })
            setSelection(clientOptions.indexOfFirst { it.first == existing?.clientId }.coerceAtLeast(0))
        }

        val opportunityOptions = mutableListOf<Pair<Long?, String>>()
        opportunityOptions.add(null to "Sem oportunidade vinculada")
        opportunities.forEach { opportunityOptions.add(it.id to "${it.vehicle} ${it.modelYear}".trim()) }
        if (existing?.opportunityId != null && opportunities.none { it.id == existing.opportunityId }) {
            opportunityOptions.add(existing.opportunityId to "Vínculo anterior de oportunidade (#${existing.opportunityId})")
        }
        val opportunity = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, opportunityOptions.map { it.second })
            setSelection(opportunityOptions.indexOfFirst { it.first == existing?.opportunityId }.coerceAtLeast(0))
        }
        val notes = field("Observações (opcional)", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE).apply {
            setText(existing?.notes.orEmpty())
        }
        content.addView(type); content.addView(description); content.addView(category)
        content.addView(amount); content.addView(status); content.addView(dueDate); content.addView(clearDate)
        content.addView(TextView(context).apply { text = "Cliente relacionado (opcional)" }); content.addView(client)
        content.addView(TextView(context).apply { text = "Oportunidade de veículo (opcional)" }); content.addView(opportunity)
        content.addView(notes)
        val dialog = AlertDialog.Builder(context).setTitle(if (existing == null) "Novo lançamento financeiro" else "Editar lançamento financeiro")
            .setView(content).setNegativeButton("Cancelar", null).setPositiveButton("Salvar", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val rawAmount = amount.text.toString().trim().replace(" ", "")
                val normalizedAmount = if (rawAmount.contains(",")) rawAmount.replace(".", "").replace(",", ".") else rawAmount
                val value = normalizedAmount.toDoubleOrNull()
                if (description.text.isNullOrBlank() || value == null || value <= 0.0) {
                    amount.error = "Informe descrição e valor válido maior que zero"
                    return@setOnClickListener
                }
                val typeValue = listOf("receita", "despesa", "comissao")[type.selectedItemPosition]
                val paid = status.selectedItemPosition == 1
                val now = System.currentTimeMillis()
                val entry = FinanceEntry(
                    id = existing?.id ?: 0,
                    type = typeValue,
                    description = description.text.toString().trim(),
                    category = category.text.toString().trim().ifBlank { "Geral" },
                    amount = value,
                    status = if (paid) "pago" else "pendente",
                    dueAt = dueAt,
                    paidAt = if (paid) existing?.paidAt ?: now else null,
                    opportunityId = opportunityOptions[opportunity.selectedItemPosition].first,
                    clientId = clientOptions[client.selectedItemPosition].first,
                    notes = notes.text.toString().trim(),
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now
                )
                viewLifecycleOwner.lifecycleScope.launch {
                    if (existing == null) financeDao.insert(entry) else financeDao.update(entry)
                }
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun field(label: String, input: Int = InputType.TYPE_CLASS_TEXT) = EditText(requireContext()).apply {
        hint = label
        inputType = input
        if (input and InputType.TYPE_TEXT_FLAG_MULTI_LINE != 0) minLines = 2
    }

    private fun renderEntries(entries: List<FinanceEntry>) {
        binding.layoutFinanceEntries.removeAllViews()
        if (entries.isEmpty()) {
            binding.layoutFinanceEntries.addView(TextView(requireContext()).apply {
                text = "Nenhum lançamento financeiro cadastrado."
                setPadding(0, dp(12), 0, dp(12))
            })
            return
        }
        entries.forEach { entry ->
            val row = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(12), 0, dp(12)) }
            val typeLabel = when (entry.type) { "receita" -> "Receita"; "despesa" -> "Despesa"; "comissao" -> "Comissão"; else -> "Lançamento" }
            row.addView(TextView(requireContext()).apply { text = "${entry.description} — ${currency.format(entry.amount)}"; textSize = 16f })
            val dueLabel = entry.dueAt?.let {
                val overdue = entry.status == "pendente" && it < System.currentTimeMillis()
                " • ${if (overdue) "ATRASADO — " else "Vence "}${dateFormat.format(Date(it))}"
            } ?: ""
            row.addView(TextView(requireContext()).apply {
                text = "$typeLabel • ${entry.category} • ${if (entry.status == "pago") "Pago/recebido" else "Pendente"}$dueLabel"
                textSize = 13f
            })
            if (entry.notes.isNotBlank()) row.addView(TextView(requireContext()).apply { text = "Obs.: ${entry.notes}"; textSize = 12f })
            val actions = LinearLayout(requireContext()).apply { orientation = LinearLayout.HORIZONTAL }
            actions.addView(Button(requireContext()).apply {
                text = "Editar"
                setOnClickListener { showEntryDialog(entry) }
            })
            actions.addView(Button(requireContext()).apply {
                text = if (entry.status == "pendente") {
                    if (entry.type == "despesa") "Marcar pago" else "Marcar recebido"
                } else "Reabrir pendência"
                setOnClickListener {
                    val newStatus = if (entry.status == "pendente") "pago" else "pendente"
                    viewLifecycleOwner.lifecycleScope.launch {
                        val now = System.currentTimeMillis()
                        financeDao.update(entry.copy(status = newStatus, paidAt = if (newStatus == "pago") now else null, updatedAt = now))
                    }
                }
            })
            actions.addView(Button(requireContext()).apply {
                text = "Excluir"
                setOnClickListener {
                    AlertDialog.Builder(requireContext()).setTitle("Excluir lançamento?")
                        .setMessage("Esta ação remove somente este lançamento financeiro.")
                        .setNegativeButton("Cancelar", null).setPositiveButton("Excluir") { _, _ ->
                            viewLifecycleOwner.lifecycleScope.launch { financeDao.delete(entry) }
                        }.show()
                }
            })
            row.addView(actions)
            binding.layoutFinanceEntries.addView(row, ViewGroup.LayoutParams(-1, -2))
            binding.layoutFinanceEntries.addView(View(requireContext()).apply { setBackgroundColor(0x22000000) }, ViewGroup.LayoutParams(-1, dp(1)))
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
