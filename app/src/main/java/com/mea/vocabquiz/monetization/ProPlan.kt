package com.mea.vocabquiz.monetization

import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PackageType
import com.revenuecat.purchases.models.Period
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import kotlin.math.floor

/** One subscription on offer, with what the paywall says about it. Ordered as they are listed. */
enum class PlanLength { Yearly, Monthly, Weekly }

data class ProPlan(
    val length: PlanLength,
    /** The store's own price text, in the buyer's currency. */
    val price: String,
    /** What the year costs per month; null for the other lengths. */
    val perMonth: String?,
    /** How much cheaper the year is than twelve months; null when it is not. */
    val savedPercent: Int?,
    val trialDays: Int?,
    val pack: Package,
)

/** Rounded down, so the claim is never more than what the buyer saves. */
internal fun savedPercent(yearlyMicros: Long, monthlyMicros: Long): Int? {
    if (yearlyMicros <= 0 || monthlyMicros <= 0) return null
    return floor((1 - yearlyMicros / (monthlyMicros * 12.0)) * 100).toInt().takeIf { it > 0 }
}

private fun Period.days(): Int = value * when (unit) {
    Period.Unit.DAY -> 1
    Period.Unit.WEEK -> 7
    Period.Unit.MONTH -> 30
    Period.Unit.YEAR -> 365
    Period.Unit.UNKNOWN -> 0
}

private fun money(micros: Long, currency: String, locale: Locale): String =
    NumberFormat.getCurrencyInstance(locale).apply { this.currency = Currency.getInstance(currency) }
        .format(micros / 1_000_000.0)

internal fun plans(packages: List<Package>, locale: Locale): List<ProPlan> {
    val monthly = packages.firstOrNull { it.packageType == PackageType.MONTHLY }?.product?.price?.amountMicros
    return packages.mapNotNull { pack ->
        val length = when (pack.packageType) {
            PackageType.ANNUAL -> PlanLength.Yearly
            PackageType.MONTHLY -> PlanLength.Monthly
            PackageType.WEEKLY -> PlanLength.Weekly
            else -> return@mapNotNull null
        }
        val price = pack.product.price
        val yearly = length == PlanLength.Yearly
        ProPlan(
            length = length,
            price = price.formatted,
            perMonth = if (yearly) money(price.amountMicros / 12, price.currencyCode, locale) else null,
            savedPercent = if (yearly && monthly != null) savedPercent(price.amountMicros, monthly) else null,
            trialDays = pack.product.defaultOption?.freePhase?.billingPeriod?.days()?.takeIf { it > 0 },
            pack = pack,
        )
    }.sortedBy { it.length }
}
