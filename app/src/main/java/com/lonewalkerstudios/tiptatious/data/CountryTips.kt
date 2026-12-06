package com.lonewalkerstudios.tiptatious.data

/**
 * Typical restaurant tipping customs by country.
 *
 * [typicalPercent] is the suggested tip used by the calculator; [range] is the usual spread.
 * These are general guidelines for sit-down restaurants: customs vary by city, venue and service.
 */
data class CountryTip(
    val code: String,
    val name: String,
    val currency: String,
    val typicalPercent: Int,
    val range: String,
    val notes: String,
) {
    /** Regional-indicator flag emoji built from the ISO 3166 alpha-2 code. */
    val flag: String
        get() = code.uppercase().map { Character.toChars(0x1F1E6 + (it - 'A')) }
            .joinToString("") { String(it) }

    val label: String get() = "$flag  $name"
}

object CountryTips {

    val all: List<CountryTip> = listOf(
        CountryTip("AR", "Argentina", "ARS", 10, "10%", "About 10% in cash is customary; a 'cubierto' cover charge is not a tip."),
        CountryTip("AU", "Australia", "AUD", 5, "0–10%", "Not expected; wages are high. Round up or leave ~10% for great service."),
        CountryTip("AT", "Austria", "EUR", 10, "5–10%", "Round up or add 5–10%, told to the server when paying rather than left on the table."),
        CountryTip("BE", "Belgium", "EUR", 5, "0–10%", "Service is included by law. Rounding up is a polite extra."),
        CountryTip("BR", "Brazil", "BRL", 10, "10%", "A 10% 'serviço' is usually added to the bill; no extra tip needed."),
        CountryTip("CA", "Canada", "CAD", 18, "15–20%", "Tipping is expected, similar to the US. Calculate on the pre-tax amount."),
        CountryTip("CL", "Chile", "CLP", 10, "10%", "A 10% 'propina sugerida' is often shown on the bill; you may decline it."),
        CountryTip("CN", "China", "CNY", 0, "0%", "Tipping is not customary in most places; hotels may add a service charge."),
        CountryTip("CO", "Colombia", "COP", 10, "10%", "A voluntary 10% 'servicio' is often added; staff must ask if you want it."),
        CountryTip("CZ", "Czechia", "CZK", 10, "5–10%", "Round up or add about 10%, telling the server the total you want to pay."),
        CountryTip("DK", "Denmark", "DKK", 5, "0–10%", "Service is included. Rounding up for good service is appreciated."),
        CountryTip("EG", "Egypt", "EGP", 10, "10–15%", "A service charge is common but rarely reaches staff; add 5–10% in cash."),
        CountryTip("FI", "Finland", "EUR", 0, "0–5%", "Tipping is not expected. Rounding up is fine."),
        CountryTip("FR", "France", "EUR", 5, "0–10%", "'Service compris': service is included. Leave small change for good service."),
        CountryTip("DE", "Germany", "EUR", 10, "5–10%", "Round up or add 5–10%, told to the server when paying."),
        CountryTip("GR", "Greece", "EUR", 10, "5–10%", "Not mandatory but appreciated; leave 5–10% in cash on the table."),
        CountryTip("HK", "Hong Kong", "HKD", 5, "0–10%", "A 10% service charge is usually added; leave small change on top."),
        CountryTip("HU", "Hungary", "HUF", 10, "10–15%", "10–15% is standard. Check whether a 'szervizdíj' is already included."),
        CountryTip("IS", "Iceland", "ISK", 0, "0%", "Tipping is not part of the culture; service is included in prices."),
        CountryTip("IN", "India", "INR", 10, "5–10%", "Around 10% at restaurants unless a service charge appears on the bill."),
        CountryTip("ID", "Indonesia", "IDR", 5, "5–10%", "Bills often include 'service' plus tax; small extra cash is welcome."),
        CountryTip("IE", "Ireland", "EUR", 12, "10–15%", "10–15% for table service. Check for an included service charge."),
        CountryTip("IL", "Israel", "ILS", 12, "10–15%", "Tips are expected at restaurants; 12% is a common baseline."),
        CountryTip("IT", "Italy", "EUR", 5, "0–10%", "'Coperto' (cover) is not a tip. Round up or leave a few euros."),
        CountryTip("JP", "Japan", "JPY", 0, "0%", "Tipping is not done and can cause confusion. Excellent service is standard."),
        CountryTip("KE", "Kenya", "KES", 10, "5–10%", "About 10% at restaurants if no service charge has been added."),
        CountryTip("MY", "Malaysia", "MYR", 0, "0–5%", "A 10% service charge is commonly included; extra tips are optional."),
        CountryTip("MX", "Mexico", "MXN", 15, "10–20%", "'Propina' of 10–15% is expected; 15–20% in tourist areas."),
        CountryTip("MA", "Morocco", "MAD", 10, "5–10%", "About 10% at restaurants; small tips are customary for many services."),
        CountryTip("NL", "Netherlands", "EUR", 5, "5–10%", "Service is included. Round up or leave 5–10% for good service."),
        CountryTip("NZ", "New Zealand", "NZD", 0, "0–10%", "Not expected. Up to 10% for exceptional service is a kind gesture."),
        CountryTip("NO", "Norway", "NOK", 5, "0–10%", "Service is included. Rounding up or ~5–10% for great service."),
        CountryTip("PE", "Peru", "PEN", 10, "10%", "About 10% at sit-down restaurants; check for an included 'servicio'."),
        CountryTip("PH", "Philippines", "PHP", 10, "5–10%", "Often a service charge is included; otherwise ~10%."),
        CountryTip("PL", "Poland", "PLN", 10, "10%", "About 10%. Saying 'thank you' when paying can mean keep the change."),
        CountryTip("PT", "Portugal", "EUR", 5, "5–10%", "Not obligatory; 5–10% or rounding up for good service."),
        CountryTip("SA", "Saudi Arabia", "SAR", 10, "10–15%", "Service charges are uncommon; 10–15% is appreciated."),
        CountryTip("SG", "Singapore", "SGD", 0, "0%", "A 10% service charge is added at most restaurants. No extra tip needed."),
        CountryTip("ZA", "South Africa", "ZAR", 12, "10–15%", "10–15% is standard at restaurants; wages rely on tips."),
        CountryTip("KR", "South Korea", "KRW", 0, "0%", "Tipping is not customary; upscale hotels may add a service charge."),
        CountryTip("ES", "Spain", "EUR", 5, "0–10%", "Not expected. Round up or leave 5–10% at nicer restaurants."),
        CountryTip("SE", "Sweden", "SEK", 5, "0–10%", "Service is included. Rounding up or ~5–10% for good service."),
        CountryTip("CH", "Switzerland", "CHF", 5, "0–10%", "Service is included by law. Round up for good service."),
        CountryTip("TW", "Taiwan", "TWD", 0, "0%", "Not customary; a 10% service charge is common at upscale places."),
        CountryTip("TH", "Thailand", "THB", 5, "0–10%", "Not required; leave small change or ~5–10% at sit-down restaurants."),
        CountryTip("TR", "Türkiye", "TRY", 10, "5–10%", "5–10% is customary; leave it in cash when possible."),
        CountryTip("AE", "United Arab Emirates", "AED", 10, "10–15%", "A service charge may be included; 10–15% if not."),
        CountryTip("GB", "United Kingdom", "GBP", 12, "10–15%", "A 12.5% 'discretionary service charge' is often added; don't tip twice."),
        CountryTip("US", "United States", "USD", 20, "15–25%", "Tipping is expected; servers rely on it. 18–20% is the norm."),
        CountryTip("VN", "Vietnam", "VND", 5, "0–10%", "Not traditional but increasingly common in tourist areas."),
    )

    fun byCode(code: String?): CountryTip? = all.firstOrNull { it.code.equals(code, ignoreCase = true) }

    val default: CountryTip get() = byCode("US")!!
}
