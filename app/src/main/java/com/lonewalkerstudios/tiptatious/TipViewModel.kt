package com.lonewalkerstudios.tiptatious

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.lonewalkerstudios.tiptatious.data.CountryTip
import com.lonewalkerstudios.tiptatious.data.CountryTips
import com.lonewalkerstudios.tiptatious.data.CurrencyRepository
import com.lonewalkerstudios.tiptatious.data.RateTable
import java.util.Locale
import java.util.concurrent.Executors

/** State shared by the Tip, Convert and Guide screens. */
class TipViewModel(app: Application) : AndroidViewModel(app) {

    enum class RateStatus { IDLE, LOADING, FAILED }

    private val prefs = app.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val repository = CurrencyRepository(app)
    private val executor = Executors.newSingleThreadExecutor()

    private val _country = MutableLiveData<CountryTip>()
    val country: LiveData<CountryTip> = _country

    private val _tipPercent = MutableLiveData(INITIAL_TIP_PERCENT)
    val tipPercent: LiveData<Int> = _tipPercent

    /** Currency converted from in the converter; follows the selected country by default. */
    private val _fromCurrency = MutableLiveData<String>()
    val fromCurrency: LiveData<String> = _fromCurrency

    /** The user's home currency: converted to in the converter and shown on the Tip screen. */
    private val _homeCurrency = MutableLiveData<String>()
    val homeCurrency: LiveData<String> = _homeCurrency

    private val _rates = MutableLiveData(repository.cachedOrFallback())
    val rates: LiveData<RateTable> = _rates

    private val _rateStatus = MutableLiveData(RateStatus.IDLE)
    val rateStatus: LiveData<RateStatus> = _rateStatus

    init {
        val localeCountry = Locale.getDefault().country
        val country = CountryTips.byCode(prefs.getString(KEY_COUNTRY, null))
            ?: CountryTips.byCode(localeCountry)
            ?: CountryTips.default
        _country.value = country
        _tipPercent.value = prefs.getInt(KEY_TIP, country.typicalPercent)
        _fromCurrency.value = country.currency

        val localeCurrency = CountryTips.byCode(localeCountry)?.currency ?: "USD"
        _homeCurrency.value = prefs.getString(KEY_HOME, null)
            ?.takeIf { it in CurrencyRepository.SUPPORTED } ?: localeCurrency

        if (repository.isCacheStale()) refreshRates()
    }

    /** Selects a country: sets its currency and applies its typical tip. */
    fun selectCountry(country: CountryTip) {
        if (_country.value == country) return
        _country.value = country
        _fromCurrency.value = country.currency
        setTipPercent(country.typicalPercent)
        prefs.edit().putString(KEY_COUNTRY, country.code).apply()
    }

    fun setTipPercent(percent: Int) {
        if (_tipPercent.value == percent) return
        _tipPercent.value = percent
        prefs.edit().putInt(KEY_TIP, percent).apply()
    }

    fun setFromCurrency(code: String) {
        if (_fromCurrency.value != code) _fromCurrency.value = code
    }

    fun setHomeCurrency(code: String) {
        if (_homeCurrency.value == code) return
        _homeCurrency.value = code
        prefs.edit().putString(KEY_HOME, code).apply()
    }

    fun swapCurrencies() {
        val from = _fromCurrency.value ?: return
        val home = _homeCurrency.value ?: return
        setFromCurrency(home)
        setHomeCurrency(from)
    }

    fun refreshRates() {
        if (_rateStatus.value == RateStatus.LOADING) return
        _rateStatus.value = RateStatus.LOADING
        executor.execute {
            val result = runCatching { repository.fetch() }
            result.onSuccess { _rates.postValue(it) }
            _rateStatus.postValue(if (result.isSuccess) RateStatus.IDLE else RateStatus.FAILED)
        }
    }

    override fun onCleared() {
        executor.shutdownNow()
    }

    private companion object {
        const val KEY_COUNTRY = "country"
        const val KEY_TIP = "tip_percent"
        const val KEY_HOME = "home_currency"
    }
}
