package com.lonewalkerstudios.tiptatious.data

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Exchange rates expressed as units of each currency per 1 USD. */
data class RateTable(
    val rates: Map<String, Double>,
    /** Epoch millis of the provider's last update, or 0 for the bundled estimates. */
    val updatedAt: Long,
    val isLive: Boolean,
) {
    /** Converts [amount] from [from] to [to], or null if either currency is unknown. */
    fun convert(amount: Double, from: String, to: String): Double? {
        val fromRate = rates[from] ?: return null
        val toRate = rates[to] ?: return null
        return amount / fromRate * toRate
    }

    fun rate(from: String, to: String): Double? = convert(1.0, from, to)
}

/**
 * Loads exchange rates from the free open.er-api.com endpoint (no API key), caches them in
 * SharedPreferences and falls back to bundled approximate rates when offline.
 */
class CurrencyRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("currency_rates", Context.MODE_PRIVATE)

    /** Returns the cached live rates if any, otherwise the bundled estimates. */
    fun cachedOrFallback(): RateTable {
        val json = prefs.getString(KEY_JSON, null)
        val fetchedAt = prefs.getLong(KEY_UPDATED, 0L)
        if (json != null) {
            runCatching { parse(json) }.getOrNull()?.let { return it.copy(updatedAt = fetchedAt) }
        }
        return RateTable(FALLBACK_RATES, 0L, isLive = false)
    }

    fun isCacheStale(): Boolean =
        System.currentTimeMillis() - prefs.getLong(KEY_FETCHED, 0L) > STALE_AFTER_MS

    /** Blocking network fetch. Call from a background thread. */
    fun fetch(): RateTable {
        val connection = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 10_000
            requestMethod = "GET"
        }
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                error("HTTP ${connection.responseCode}")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val table = parse(body)
            prefs.edit()
                .putString(KEY_JSON, body)
                .putLong(KEY_UPDATED, table.updatedAt)
                .putLong(KEY_FETCHED, System.currentTimeMillis())
                .apply()
            return table
        } finally {
            connection.disconnect()
        }
    }

    private fun parse(body: String): RateTable {
        val root = JSONObject(body)
        require(root.optString("result") == "success") { "Rate provider returned an error" }
        val ratesJson = root.getJSONObject("rates")
        val rates = buildMap {
            for (key in ratesJson.keys()) put(key, ratesJson.getDouble(key))
        }
        val updated = root.optLong("time_last_update_unix", 0L) * 1000
        return RateTable(rates, updated, isLive = true)
    }

    companion object {
        private const val ENDPOINT = "https://open.er-api.com/v6/latest/USD"
        private const val KEY_JSON = "json"
        private const val KEY_UPDATED = "updated_at"
        private const val KEY_FETCHED = "fetched_at"
        private const val STALE_AFTER_MS = 6 * 60 * 60 * 1000L

        /**
         * Approximate rates per 1 USD for major currencies, used only until live rates have been
         * fetched once. Other currencies can't be converted until then.
         */
        val FALLBACK_RATES: Map<String, Double> = mapOf(
            "USD" to 1.0, "AED" to 3.6725, "ARS" to 1400.0, "AUD" to 1.52, "BRL" to 5.4,
            "CAD" to 1.38, "CHF" to 0.80, "CLP" to 940.0, "CNY" to 7.1, "COP" to 3900.0,
            "CZK" to 21.0, "DKK" to 6.4, "EGP" to 48.0, "EUR" to 0.86, "GBP" to 0.75,
            "HKD" to 7.8, "HUF" to 335.0, "IDR" to 16500.0, "ILS" to 3.3, "INR" to 88.0,
            "ISK" to 125.0, "JPY" to 150.0, "KES" to 129.0, "KRW" to 1400.0, "MAD" to 9.1,
            "MXN" to 18.5, "MYR" to 4.2, "NOK" to 10.1, "NZD" to 1.70, "PEN" to 3.4,
            "PHP" to 58.0, "PLN" to 3.65, "SAR" to 3.75, "SEK" to 9.5, "SGD" to 1.29,
            "THB" to 32.5, "TRY" to 42.0, "TWD" to 30.5, "VND" to 26000.0, "ZAR" to 17.5,
        )

        /** Currencies offered in pickers: every country's currency plus the bundled ones, by code. */
        val SUPPORTED: List<String> by lazy { (FALLBACK_RATES.keys + CountryTips.currencies).sorted() }
    }
}
