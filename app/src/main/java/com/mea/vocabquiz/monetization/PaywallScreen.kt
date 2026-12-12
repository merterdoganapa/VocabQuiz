package com.mea.vocabquiz.monetization

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.mea.core_ui.components.Mascot
import com.mea.core_ui.components.MascotMood
import com.mea.core_ui.theme.Spacing
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PurchasesError
import com.revenuecat.purchases.models.StoreTransaction
import com.revenuecat.purchases.ui.revenuecatui.Paywall
import com.revenuecat.purchases.ui.revenuecatui.PaywallListener
import com.revenuecat.purchases.ui.revenuecatui.PaywallOptions
import com.revenuecat.purchases.ui.revenuecatui.customercenter.CustomerCenter
import com.mea.core_data.R as CoreR

/**
 * The Pro offer: the paywall designed in the RevenueCat dashboard for the current offering. It shows the
 * prices, buys, restores and reports its own errors.
 */
@Composable
fun PaywallScreen(money: AppMonetization) {
    val pro by money.isPro.collectAsState()
    BackHandler(onBack = money::closePaywall)
    LaunchedEffect(pro) { if (pro) money.closePaywall() }

    if (!money.purchases.prepareScreens()) {
        Unavailable(money::closePaywall)
        return
    }
    val options = remember(money) {
        PaywallOptions.Builder(dismissRequest = money::closePaywall)
            .setShouldDisplayDismissButton(true)
            .setListener(object : PaywallListener {
                override fun onPurchaseStarted(rcPackage: Package) = money.purchases.purchaseStarted(rcPackage.product.id)

                override fun onPurchaseCompleted(customerInfo: CustomerInfo, storeTransaction: StoreTransaction) {
                    money.purchases.purchaseCompleted()
                    money.onPurchased(customerInfo)
                }

                override fun onPurchaseError(error: PurchasesError) = money.purchases.purchaseFailed(error.code.name)

                override fun onRestoreCompleted(customerInfo: CustomerInfo) = money.onPurchased(customerInfo)
            })
            .build()
    }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { Paywall(options) }
}

/** RevenueCat's screen for managing, cancelling and restoring a subscription. */
@Composable
fun CustomerCenterScreen(money: AppMonetization) {
    BackHandler(onBack = money::closeCustomerCenter)
    if (!money.purchases.prepareScreens()) {
        Unavailable(money::closeCustomerCenter)
        return
    }
    CustomerCenter(modifier = Modifier.fillMaxSize(), onDismiss = money::closeCustomerCenter)
}

/** For a build without a store key: says so instead of opening an empty screen. */
@Composable
private fun Unavailable(onClose: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterVertically),
        ) {
            Mascot(MascotMood.Sleepy)
            Text(stringResource(CoreR.string.pro_unavailable), textAlign = TextAlign.Center)
            TextButton(onClick = onClose) { Text(stringResource(CoreR.string.pro_close)) }
        }
    }
}
