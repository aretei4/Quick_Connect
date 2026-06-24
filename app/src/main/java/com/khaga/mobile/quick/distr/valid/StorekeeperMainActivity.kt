package com.khaga.mobile.quick.distr.valid

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.khaga.mobile.quick.databinding.ActivityStorekeeperMainBinding
import com.khaga.mobile.quick.distr.valid.model.DanItem
import com.khaga.mobile.quick.distr.valid.model.DanPaymentReq
import com.khaga.mobile.quick.distr.valid.model.PaymentMode
import com.khaga.mobile.quick.distr.valid.model.PicklistPaymentState
import com.khaga.mobile.quick.distr.valid.model.PicklistReturnState
import com.khaga.mobile.quick.distr.valid.model.ReturnItemReq
import com.khaga.mobile.quick.distr.valid.model.ReturnRow

class StorekeeperMainActivity : AppCompatActivity() {

    private lateinit var b: ActivityStorekeeperMainBinding
    private lateinit var viewModel: StorekeeperViewModel
    private val gson = Gson()

    // State
    private var token     = ""
    private var userName  = ""
    private var selectedDan: DanItem? = null
    private var danSearch = ""
    private var currentTab = TAB_PAYMENT

    // DAN list adapter
    private val danAdapter = DanAdapter { dan -> selectDan(dan) }

    // Payment tab state
    private val paymentStates = mutableListOf<PicklistPaymentState>()
    private val modeRows = mutableListOf<PaymentModeAdapter.ModeRow>()
    private lateinit var modeAdapter: PaymentModeAdapter

    // Returns tab state
    private val returnStates = mutableListOf<PicklistReturnState>()
    private lateinit var returnAdapter: PicklistReturnAdapter

    companion object {
        const val TAB_PAYMENT = 0
        const val TAB_RETURNS = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityStorekeeperMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        token    = intent.getStringExtra("token")    ?: ""
        userName = intent.getStringExtra("fullName") ?: intent.getStringExtra("username") ?: ""

        viewModel = ViewModelProvider(
            this,
            StorekeeperViewModelFactory(StorekeeperRepository())
        )[StorekeeperViewModel::class.java]
        viewModel.token = token

        setupDanScreen()
        setupPaymentTab()
        setupReturnsTab()
        setupBottomNav()
        observeViewModel()

        showDanScreen()
        viewModel.loadDanList()
    }

    // ── DAN Select ────────────────────────────────────────────────────────────

    private fun setupDanScreen() {
        b.rvDanList.layoutManager = LinearLayoutManager(this)
        b.rvDanList.adapter       = danAdapter

        b.etDanSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b2: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                danSearch = s?.toString() ?: ""
                filterDanList()
            }
        })

        b.btnBack.setOnClickListener {
            selectedDan = null
            showDanScreen()
            b.etDanSearch.setText("")
        }
    }

    private var fullDanList: List<DanItem> = emptyList()

    private fun filterDanList() {
        val q = danSearch.lowercase()
        val filtered = if (q.isBlank()) fullDanList
        else fullDanList.filter {
            it.danCode.lowercase().contains(q) || (it.agentName?.lowercase()?.contains(q) == true)
        }
        danAdapter.submitList(filtered)
    }

    private fun selectDan(dan: DanItem) {
        selectedDan = dan
        paymentStates.clear()
        returnStates.clear()

        dan.picklists?.forEach { p ->
            paymentStates.add(PicklistPaymentState(p, mutableListOf(PaymentMode()), false))
            returnStates.add(PicklistReturnState(p, mutableListOf(ReturnRow()), false))
        }

        rebuildModeRows()
        modeAdapter.notifyDataSetChanged()
        returnAdapter.notifyDataSetChanged()

        updateDanInfoLines()
        showMainTabs()
        switchTab(TAB_PAYMENT)
        updateHeader()
    }

    // ── Payment Tab ───────────────────────────────────────────────────────────

    private fun setupPaymentTab() {
        modeAdapter = PaymentModeAdapter(modeRows) { updatePaymentTotals() }
        b.rvPaymentModes.layoutManager = LinearLayoutManager(this)
        b.rvPaymentModes.adapter       = modeAdapter

        b.btnDebit.setOnClickListener { saveAllPayments() }
    }

    private fun rebuildModeRows() {
        modeRows.clear()
        val total = paymentStates.sumOf { it.picklist.netValue ?: 0.0 }
        if (total > 0) modeRows.add(PaymentModeAdapter.ModeRow("CASH", total))
    }

    private fun updatePaymentTotals() {
        val totalCollected = modeRows.sumOf { it.collected }
        val totalReceived  = modeRows.sumOf { it.received.toDoubleOrNull() ?: 0.0 }
        val shortage       = totalCollected - totalReceived

        b.tvGrandTotal.text = "₹%.2f".format(if (totalReceived > 0) totalReceived else totalCollected)

        val hasShortage = shortage > 0.005 && totalReceived > 0
        b.layoutShortage.visibility = if (hasShortage) View.VISIBLE else View.GONE
        if (hasShortage) {
            val dan       = selectedDan
            val agentName = dan?.agentName ?: ""
            val amtStr    = "₹%.2f".format(shortage)
            b.tvShortageAmt.text   = "-$amtStr"
            b.tvShortageAgent.text = "$agentName will be debited $amtStr under ${dan?.danCode ?: ""}"
            b.btnDebit.text        = "Debit $amtStr from $agentName"
        }
    }

    private fun saveAllPayments() {
        val dan = selectedDan ?: return
        val totalReceived = modeRows.sumOf { it.received.toDoubleOrNull() ?: 0.0 }
        if (totalReceived <= 0) {
            Toast.makeText(this, "Enter received amounts first", Toast.LENGTH_SHORT).show()
            return
        }
        val modesJson = gson.toJson(modeRows.map { mapOf("mode" to it.mode, "amt" to (it.received.toDoubleOrNull() ?: 0.0)) })

        dan.picklists?.forEach { pl ->
            viewModel.savePayment(
                dan.danId, pl.direId,
                DanPaymentReq(
                    delivered     = true,
                    paymentAmount = pl.netValue ?: 0.0,
                    paymentMode   = modesJson,
                    reason        = null
                )
            )
        }
    }

    // ── Returns Tab ───────────────────────────────────────────────────────────

    private fun setupReturnsTab() {
        returnAdapter = PicklistReturnAdapter(
            returnStates,
            onEdit = { state -> openEditReturnSheet(state) },
            onApprove = { pos, state ->
                state.approved = !state.approved
                returnAdapter.notifyItemChanged(pos)
                if (state.approved) saveReturns(state)
                updateReturnTotals()
            }
        )
        b.rvPicklistReturns.layoutManager = LinearLayoutManager(this)
        b.rvPicklistReturns.adapter       = returnAdapter
    }

    private fun openEditReturnSheet(state: PicklistReturnState) {
        val sheet = EditReturnSheet.newInstance(state.picklist, state.rows,
            object : EditReturnSheet.Listener {
                override fun onReturnSaved(rows: MutableList<ReturnRow>) {
                    val idx = returnStates.indexOf(state)
                    if (idx >= 0) returnAdapter.updateState(idx, rows, false)
                    updateReturnTotals()
                }
            })
        sheet.show(supportFragmentManager, "edit_return")
    }

    private fun saveReturns(state: PicklistReturnState) {
        val items = state.rows.filter { it.selected }.map {
            ReturnItemReq(
                serial      = it.serial.ifBlank { null },
                description = it.desc.ifBlank { null },
                billQty     = it.billQty.toDoubleOrNull(),
                billAmt     = it.billAmt.toDoubleOrNull(),
                returnQty   = it.returnQty.toDoubleOrNull(),
                returnAmt   = it.returnAmt.toDoubleOrNull(),
                reason      = it.reason.ifBlank { null },
                custom      = false
            )
        }
        if (items.isNotEmpty()) viewModel.saveReturns(state.picklist.direId, items)
    }

    private fun updateReturnTotals() {
        val totalQty = returnStates.sumOf { s -> s.rows.filter { it.selected }.sumOf { it.returnQty.toDoubleOrNull() ?: 0.0 } }
        val totalAmt = returnStates.sumOf { s -> s.rows.filter { it.selected }.sumOf { it.returnAmt.toDoubleOrNull() ?: 0.0 } }
        b.layoutReturnSummary.visibility = if (totalAmt > 0) View.VISIBLE else View.GONE
        b.tvTotalReturnQty.text = "%.0f items".format(totalQty)
        b.tvTotalReturnAmt.text = "₹%.2f".format(totalAmt)
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    private fun setupBottomNav() {
        b.btnTabPayment.setOnClickListener { switchTab(TAB_PAYMENT) }
        b.btnTabReturns.setOnClickListener { switchTab(TAB_RETURNS) }
    }

    private fun switchTab(tab: Int) {
        currentTab = tab
        b.contentPayment.visibility = if (tab == TAB_PAYMENT) View.VISIBLE else View.GONE
        b.contentReturns.visibility = if (tab == TAB_RETURNS) View.VISIBLE else View.GONE

        val activeColor   = getColor(com.khaga.mobile.quick.R.color.sk_primary)
        val inactiveColor = getColor(com.khaga.mobile.quick.R.color.qc_text_secondary)
        b.btnTabPayment.setTextColor(if (tab == TAB_PAYMENT) activeColor else inactiveColor)
        b.btnTabReturns.setTextColor(if (tab == TAB_RETURNS) activeColor else inactiveColor)
        b.viewTabPaymentLine.visibility = if (tab == TAB_PAYMENT) View.VISIBLE else View.INVISIBLE
        b.viewTabReturnsLine.visibility = if (tab == TAB_RETURNS) View.VISIBLE else View.INVISIBLE

        updateHeader()
        if (tab == TAB_PAYMENT) updatePaymentTotals()
        if (tab == TAB_RETURNS) updateReturnTotals()
    }

    private fun updateDanInfoLines() {
        val dan = selectedDan ?: return
        val infoText = "DAN: ${dan.danCode} · ${dan.agentName ?: ""}"
        b.tvDanInfoPayment.text = infoText
        b.tvDanInfoReturns.text = infoText
    }

    private fun showDanScreen() {
        b.layoutDanSelect.visibility = View.VISIBLE
        b.layoutMainTabs.visibility  = View.GONE
        b.btnBack.visibility         = View.GONE
        b.tvHeaderTitle.text         = "Select DAN"
        b.tvHeaderSub.text           = "Accountant · $userName"
    }

    private fun showMainTabs() {
        b.layoutDanSelect.visibility = View.GONE
        b.layoutMainTabs.visibility  = View.VISIBLE
        b.btnBack.visibility         = View.VISIBLE
    }

    private fun updateHeader() {
        val dan = selectedDan ?: return
        b.tvHeaderTitle.text = if (currentTab == TAB_PAYMENT) "Settle Payment" else "Settle Returns"
        b.tvHeaderSub.text   = "${dan.danCode} · ${dan.agentName ?: ""}"
    }

    // ── Observers ─────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.danList.observe(this) { lce ->
            when (lce) {
                is Lce.Loading -> b.progressDan.visibility = View.VISIBLE
                is Lce.Success -> {
                    b.progressDan.visibility = View.GONE
                    fullDanList = lce.data
                    filterDanList()
                    b.tvNoDan.visibility = if (lce.data.isEmpty()) View.VISIBLE else View.GONE
                }
                is Lce.Error -> {
                    b.progressDan.visibility = View.GONE
                    Toast.makeText(this, lce.msg, Toast.LENGTH_LONG).show()
                }
            }
        }

        viewModel.savePayment.observe(this) { lce ->
            when (lce) {
                is Lce.Success -> Toast.makeText(this, "Payment saved ✅", Toast.LENGTH_SHORT).show()
                is Lce.Error   -> Toast.makeText(this, "Payment: ${lce.msg}", Toast.LENGTH_LONG).show()
                else -> {}
            }
        }

        viewModel.saveReturns.observe(this) { lce ->
            when (lce) {
                is Lce.Success -> Toast.makeText(this, "Returns saved ✅", Toast.LENGTH_SHORT).show()
                is Lce.Error   -> Toast.makeText(this, "Returns: ${lce.msg}", Toast.LENGTH_LONG).show()
                else -> {}
            }
        }

        viewModel.submitDan.observe(this) { lce ->
            when (lce) {
                is Lce.Loading -> { /* optionally show progress */ }
                is Lce.Success -> {
                    Toast.makeText(this, "DAN submitted for approval ✅", Toast.LENGTH_LONG).show()
                    selectedDan = null
                    showDanScreen()
                    viewModel.loadDanList()
                }
                is Lce.Error -> {
                    Toast.makeText(this, lce.msg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
