package com.lonewalkerstudios.tiptatious.ui

import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.EditText
import android.widget.Spinner
import java.util.Currency
import java.util.Locale

/** Formats [amount] with the currency's usual number of decimals, e.g. "1,234.50 EUR". */
fun formatMoney(amount: Double, currencyCode: String): String {
    val digits = runCatching { Currency.getInstance(currencyCode).defaultFractionDigits }
        .getOrDefault(2).coerceAtLeast(0)
    return String.format(Locale.getDefault(), "%,.${digits}f %s", amount, currencyCode)
}

/** "EUR · Euro", using the device language for the name. */
fun currencyLabel(code: String): String {
    val name = runCatching { Currency.getInstance(code).getDisplayName(Locale.getDefault()) }
        .getOrDefault(code)
    return "$code · $name"
}

fun EditText.afterTextChanged(block: (String) -> Unit) {
    addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: Editable?) = block(s?.toString().orEmpty())
    })
}

fun Spinner.onItemSelected(block: (position: Int) -> Unit) {
    onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) =
            block(position)

        override fun onNothingSelected(parent: AdapterView<*>?) {}
    }
}
