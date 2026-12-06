package com.lonewalkerstudios.tiptatious

import com.lonewalkerstudios.tiptatious.data.CountryTips
import com.lonewalkerstudios.tiptatious.data.CurrencyRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Currency

class CountryTipsTest {

    private val countries = CountryTips.all

    @Test
    fun coversEveryCountry() {
        // 193 UN members, 2 observer states, plus Hong Kong, Macau and Taiwan.
        assertEquals(198, countries.size)
    }

    @Test
    fun codesAreUniqueIsoAlpha2() {
        assertEquals(countries.size, countries.map { it.code }.toSet().size)
        assertEquals(countries.size, countries.map { it.name }.toSet().size)
        countries.forEach { assertTrue(it.code, it.code.matches(Regex("[A-Z]{2}"))) }
    }

    @Test
    fun currenciesAreValidIsoCodes() {
        countries.forEach { country ->
            assertTrue(
                "${country.name}: ${country.currency}",
                runCatching { Currency.getInstance(country.currency) }.isSuccess,
            )
        }
    }

    @Test
    fun tipsAreWithinSliderRange() {
        countries.forEach { assertTrue(it.name, it.typicalPercent in 0..60) }
    }

    @Test
    fun everyCountryCurrencyIsSelectable() {
        assertTrue(CurrencyRepository.SUPPORTED.containsAll(CountryTips.currencies))
    }

    @Test
    fun defaultCountryExists() {
        assertEquals("USD", CountryTips.default.currency)
    }
}
