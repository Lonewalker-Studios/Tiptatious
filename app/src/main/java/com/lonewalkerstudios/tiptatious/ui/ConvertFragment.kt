package com.lonewalkerstudios.tiptatious.ui

import android.os.Bundle
import android.text.format.DateFormat
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.lonewalkerstudios.tiptatious.R
import com.lonewalkerstudios.tiptatious.TipViewModel
import com.lonewalkerstudios.tiptatious.TipViewModel.RateStatus
import com.lonewalkerstudios.tiptatious.data.CurrencyRepository
import java.util.Date
import java.util.Locale

class ConvertFragment : Fragment(R.layout.fragment_convert) {

    private lateinit var viewModel: TipViewModel
    private lateinit var amountEdit: EditText
    private lateinit var result: TextView
    private lateinit var rateLine: TextView

    private val currencies = CurrencyRepository.SUPPORTED

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel = ViewModelProvider(requireActivity())[TipViewModel::class.java]

        amountEdit = view.findViewById(R.id.amountEdit)
        result = view.findViewById(R.id.convertResult)
        rateLine = view.findViewById(R.id.rateLine)
        val fromSpinner: Spinner = view.findViewById(R.id.fromSpinner)
        val toSpinner: Spinner = view.findViewById(R.id.toSpinner)
        val swapButton: ImageButton = view.findViewById(R.id.swapButton)
        val refreshButton: Button = view.findViewById(R.id.refreshButton)
        val status: TextView = view.findViewById(R.id.rateStatus)

        listOf(fromSpinner, toSpinner).forEach { spinner ->
            spinner.adapter = ArrayAdapter(
                requireContext(), android.R.layout.simple_spinner_item, currencies.map(::currencyLabel),
            ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        }
        fromSpinner.onItemSelected { viewModel.setFromCurrency(currencies[it]) }
        toSpinner.onItemSelected { viewModel.setHomeCurrency(currencies[it]) }
        swapButton.setOnClickListener { viewModel.swapCurrencies() }
        refreshButton.setOnClickListener { viewModel.refreshRates() }
        amountEdit.afterTextChanged { convert() }

        viewModel.fromCurrency.observe(viewLifecycleOwner) { code ->
            val index = currencies.indexOf(code)
            if (index >= 0 && fromSpinner.selectedItemPosition != index) fromSpinner.setSelection(index)
            convert()
        }
        viewModel.homeCurrency.observe(viewLifecycleOwner) { code ->
            val index = currencies.indexOf(code)
            if (index >= 0 && toSpinner.selectedItemPosition != index) toSpinner.setSelection(index)
            convert()
        }
        viewModel.rates.observe(viewLifecycleOwner) { convert() }

        val render = Observer<Any?> {
            val table = viewModel.rates.value
            val loading = viewModel.rateStatus.value == RateStatus.LOADING
            refreshButton.isEnabled = !loading
            status.text = when {
                loading -> getString(R.string.rates_loading)
                table == null || !table.isLive -> getString(R.string.rates_offline)
                else -> getString(
                    R.string.rates_updated,
                    DateFormat.getMediumDateFormat(requireContext()).format(Date(table.updatedAt)),
                )
            } + if (viewModel.rateStatus.value == RateStatus.FAILED) {
                "\n" + getString(R.string.rates_failed)
            } else {
                ""
            }
        }
        viewModel.rates.observe(viewLifecycleOwner, render)
        viewModel.rateStatus.observe(viewLifecycleOwner, render)
    }

    private fun convert() {
        val from = viewModel.fromCurrency.value ?: return
        val to = viewModel.homeCurrency.value ?: return
        val table = viewModel.rates.value ?: return

        val rate = table.rate(from, to)
        rateLine.text = if (rate != null) {
            getString(R.string.rate_line, from, String.format(Locale.getDefault(), "%,.4f", rate), to)
        } else {
            getString(R.string.rate_unavailable, if (from in table.rates) to else from)
        }

        val amount = amountEdit.text.toString().toDoubleOrNull()
        result.text = amount?.let { table.convert(it, from, to) }?.let { formatMoney(it, to) }.orEmpty()
    }
}
