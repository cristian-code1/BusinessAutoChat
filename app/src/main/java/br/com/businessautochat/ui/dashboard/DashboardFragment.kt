package br.com.businessautochat.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.lifecycle.lifecycleScope
import br.com.businessautochat.BusinessAutoChatApp
import br.com.businessautochat.R
import br.com.businessautochat.data.dao.OpportunityStageCount
import br.com.businessautochat.databinding.FragmentDashboardBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val app by lazy { requireActivity().application as BusinessAutoChatApp }
    private val repository by lazy { app.clientRepository }
    private val opportunityDao by lazy { app.database.opportunityDao() }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            repository.clientCount().collectLatest { binding.txtTotalClients.text = it.toString() }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            repository.pendingAttendances().collectLatest { binding.txtPending.text = it.toString() }
        }
        binding.txtScheduled.text = "0"
        binding.btnOpenFinance.setOnClickListener { findNavController().navigate(R.id.financeFragment) }

        viewLifecycleOwner.lifecycleScope.launch {
            opportunityDao.countAll().collectLatest { binding.txtTotalOpportunities.text = it.toString() }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            opportunityDao.countConverted().collectLatest { binding.txtConverted.text = it.toString() }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            opportunityDao.activeSettlementTotal().collectLatest { total ->
                binding.txtActiveSettlement.text = NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(total)
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            opportunityDao.countByStatus().collectLatest { stages -> renderStages(stages) }
        }
    }

    private fun renderStages(stages: List<OpportunityStageCount>) {
        val labels = linkedMapOf(
            "nova" to "Novas",
            "em_contato" to "Em contato",
            "em_analise" to "Em análise",
            "proposta" to "Proposta",
            "negociacao" to "Negociação",
            "convertida" to "Convertidas",
            "perdida" to "Perdidas"
        )
        val counts = stages.associate { it.status to it.quantity }
        binding.layoutStageCounts.removeAllViews()
        labels.forEach { (status, label) ->
            val row = TextView(requireContext()).apply {
                text = "$label: ${counts[status] ?: 0}"
                textSize = 15f
                setPadding(0, dp(7), 0, dp(7))
            }
            binding.layoutStageCounts.addView(row, ViewGroup.LayoutParams(-1, -2))
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
