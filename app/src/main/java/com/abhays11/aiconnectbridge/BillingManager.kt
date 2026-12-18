package com.abhays11.aiconnectbridge

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*

/**
 * Minimal Play Billing (Library 7) flow: connect → query product →
 * launch purchase → acknowledge. Reports entitlement via callback.
 * Product id must exist in Play Console for a real purchase sheet.
 */
class BillingManager(context: Context) : PurchasesUpdatedListener {

    private var onEntitlement: (Boolean) -> Unit = {}
    private var productDetails: ProductDetails? = null

    private val client = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()

    fun start(onEntitlement: (Boolean) -> Unit) {
        this.onEntitlement = onEntitlement
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryProduct(); queryOwned()
                } else onEntitlement(false)
            }
            override fun onBillingServiceDisconnected() { /* retry on next start() */ }
        })
    }

    private fun queryProduct() {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(listOf(
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(PRODUCT_ID)
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build()
            )).build()
        client.queryProductDetailsAsync(params) { _, details ->
            productDetails = details.firstOrNull()
        }
    }

    private fun queryOwned() {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS).build()
        client.queryPurchasesAsync(params) { _, purchases ->
            onEntitlement(purchases.any { it.purchaseState == Purchase.PurchaseState.PURCHASED })
            purchases.filter { !it.isAcknowledged }.forEach { acknowledge(it) }
        }
    }

    fun launchPurchase(activity: Activity) {
        val details = productDetails ?: return
        val offer = details.subscriptionOfferDetails?.firstOrNull() ?: return
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(
                BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(details)
                    .setOfferToken(offer.offerToken)
                    .build()
            )).build()
        client.launchBillingFlow(activity, params)
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: List<Purchase>?) {
        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
            purchases?.forEach { if (!it.isAcknowledged) acknowledge(it) }
            onEntitlement(purchases?.any { it.purchaseState == Purchase.PurchaseState.PURCHASED } == true)
        }
    }

    private fun acknowledge(purchase: Purchase) {
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken).build()
        client.acknowledgePurchase(params) { }
    }

    companion object { const val PRODUCT_ID = "aiconnect_pro_monthly" }
}
