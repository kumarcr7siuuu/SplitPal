package com.example.version1sp.ui.theme.payment

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast

object UpiPaymentHandler {

    // Common UPI App Packages
    const val GOOGLE_PAY_PACKAGE = "com.google.android.apps.nbu.paisa.user"
    const val PHONEPE_PACKAGE = "com.phonepe.app"
    const val PAYTM_PACKAGE = "net.one97.paytm"
    const val BHIM_PACKAGE = "in.org.npci.upiapp"
    const val CRED_PACKAGE = "com.dreamplug.androidapp"

    data class UpiApp(
        val name: String,
        val packageName: String,
        val icon: android.graphics.drawable.Drawable?
    )

    /**
     * Creates a basic UPI intent with the provided details.
     */
    fun createUpiIntent(
        name: String,
        upiId: String, // Recipient VPA (Virtual Payment Address) usually phone number + @upi provider
        amount: String,
        note: String = "Payment via SplitPal",
        transactionRefId: String = System.currentTimeMillis().toString() // Unique Ref ID
    ): Intent {
        val uri = Uri.parse("upi://pay").buildUpon()
            .appendQueryParameter("pa", upiId) // Payee VPA
            .appendQueryParameter("pn", name) // Payee Name
            .appendQueryParameter("tn", note) // Transaction Note
            .appendQueryParameter("am", amount) // Amount
            .appendQueryParameter("cu", "INR") // Currency
            .appendQueryParameter("tr", transactionRefId) // Transaction Ref ID
            .build()
        
        return Intent(Intent.ACTION_VIEW, uri)
    }

    /**
     * Checks if a specific app is installed.
     */
    fun isAppInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    /**
     * Returns a list of all installed UPI-enabled apps on the device.
     */
    fun getInstalledUpiApps(context: Context): List<UpiApp> {
        val upiIntent = Uri.parse("upi://pay").buildUpon()
            .appendQueryParameter("pa", "test@upi") // Dummy VPA to filter apps
            .appendQueryParameter("pn", "Test")
            .appendQueryParameter("am", "1.00")
            .appendQueryParameter("cu", "INR")
            .build()
            
        val intent = Intent(Intent.ACTION_VIEW, upiIntent)
        val resolveInfos = context.packageManager.queryIntentActivities(
            intent,
            PackageManager.MATCH_ALL
        )
        
        return resolveInfos.map { resolveInfo ->
            UpiApp(
                name = resolveInfo.loadLabel(context.packageManager).toString(),
                packageName = resolveInfo.activityInfo.packageName,
                icon = resolveInfo.loadIcon(context.packageManager)
            )
        }
    }
}
