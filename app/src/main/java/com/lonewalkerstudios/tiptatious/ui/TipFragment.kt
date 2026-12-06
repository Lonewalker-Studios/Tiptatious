package com.lonewalkerstudios.tiptatious.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.lonewalkerstudios.tiptatious.R
import com.lonewalkerstudios.tiptatious.TipViewModel
import com.lonewalkerstudios.tiptatious.data.CountryTips

class TipFragment : Fragment(R.layout.fragment_tip) {

    private lateinit var viewModel: TipViewModel
    private lateinit var baseEdit: EditText
    private lateinit var seekBar: SeekBar
    private lateinit var tipPercentage: TextView
    private lateinit var total: TextView
    private lateinit var tipAmount: TextView
    private lateinit var converted: TextView
    private lateinit var countryNote: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel = ViewModelProvider(requireActivity())[TipViewModel::class.java]

        baseEdit = view.findViewById(R.id.baseEdit)
        seekBar = view.findViewById(R.id.tipPercentageBar)
        tipPercentage = view.findViewById(R.id.tipPercentage)
        total = view.findViewById(R.id.tipTotal)
        tipAmount = view.findViewById(R.id.tipText)
        converted = view.findViewById(R.id.convertedText)
        countryNote = view.findViewById(R.id.countryNote)
        val countrySpinner: Spinner = view.findViewById(R.id.countrySpinner)

        countrySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            CountryTips.all.map { it.label },
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        countrySpinner.onItemSelected { viewModel.selectCountry(CountryTips.all[it]) }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) viewModel.setTipPercent(progress)
            }

            override fun onStartTrackingTouch(bar: SeekBar?) {}
            override fun onStopTrackingTouch(bar: SeekBar?) {}
        })

        baseEdit.afterTextChanged { calculate() }

        viewModel.country.observe(viewLifecycleOwner) { country ->
            val index = CountryTips.all.indexOf(country)
            if (countrySpinner.selectedItemPosition != index) countrySpinner.setSelection(index)
            countryNote.text = getString(
                R.string.country_tip_summary, country.flag, country.name,
                country.typicalPercent, country.range, country.notes,
            )
            calculate()
        }
        viewModel.tipPercent.observe(viewLifecycleOwner) { percent ->
            if (seekBar.progress != percent) seekBar.progress = percent
            tipPercentage.text = getString(R.string.percent_format, percent)
            calculate()
        }
        viewModel.homeCurrency.observe(viewLifecycleOwner) { calculate() }
        viewModel.rates.observe(viewLifecycleOwner) { calculate() }
    }

    private fun calculate() {
        val country = viewModel.country.value ?: return
        val baseAmount = baseEdit.text.toString().toDoubleOrNull()
        if (baseAmount == null) {
            tipAmount.text = ""
            total.text = ""
            converted.text = ""
            return
        }

        val currency = country.currency
        val tip = baseAmount * (viewModel.tipPercent.value ?: 0) / 100
        val totalAmount = baseAmount + tip
        tipAmount.text = formatMoney(tip, currency)
        total.text = formatMoney(totalAmount, currency)

        val home = viewModel.homeCurrency.value
        val rates = viewModel.rates.value
        val totalHome = if (home != null && home != currency) rates?.convert(totalAmount, currency, home) else null
        val tipHome = if (totalHome != null) rates?.convert(tip, currency, home!!) else null
        converted.text = if (totalHome != null && tipHome != null) {
            getString(R.string.converted_summary, formatMoney(totalHome, home!!), formatMoney(tipHome, home))
        } else {
            ""
        }
    }
}
