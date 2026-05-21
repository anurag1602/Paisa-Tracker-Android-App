package com.example.data.receiver

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import java.util.regex.Pattern

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (message in messages) {
                val body = message.displayMessageBody ?: continue
                parseTransactionSms(context, body)
            }
        }
    }

    private fun parseTransactionSms(context: Context, text: String) {
        // Indian bank formats usually look like:
        // "Rs. 250.00 debited from A/c XX1234 on 21-05-2026. Ref No 61314. Info: Swiggy."
        // "Spent Rs.450 at Starbucks"
        // "Your A/c XX4567 has been debited by Rs.1200 on 21/05"
        
        val isDebit = text.contains("debited", ignoreCase = true) || 
                      text.contains("spent", ignoreCase = true) || 
                      text.contains("withdrawn", ignoreCase = true)

        if (!isDebit) return

        // Regex for capturing amounts like Rs. 450, Rs 120.00, Rs.450.50, INR 120
        val amountPattern = Pattern.compile("(?i)(?:Rs\\.?|INR)\\s*([\\d,]+\\.?\\d*)")
        val amountMatcher = amountPattern.matcher(text)

        if (amountMatcher.find()) {
            val rawAmount = amountMatcher.group(1)?.replace(",", "") ?: return
            val amount = rawAmount.toDoubleOrNull() ?: return

            // Extract merchant info if possible
            val merchant = extractMerchant(text)

            triggerUpiNotification(context, amount, merchant)
        }
    }

    private fun extractMerchant(text: String): String {
        // Scan for "Info: [Merchant]" or "at [Merchant]" or "to [Merchant]"
        val infoPattern = Pattern.compile("(?i)(?:info:|at|to|via)\\s*([A-Za-z\\s0-9'\\-]{3,15})")
        val infoMatcher = infoPattern.matcher(text)
        if (infoMatcher.find()) {
            val m = infoMatcher.group(1)?.trim() ?: ""
            if (m.isNotEmpty()) return m
        }
        return "UPI Merchant"
    }

    private fun triggerUpiNotification(context: Context, amount: Double, merchant: String) {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("EXTRA_PREFILL_AMOUNT", amount)
            putExtra("EXTRA_PREFILL_TITLE", merchant)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            (System.currentTimeMillis() % 10000).toInt(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, "upi_detected")
            .setSmallIcon(android.R.drawable.ic_menu_save) // Standard Android save icon as a bullet fallback
            .setContentTitle("₹${amount.toInt()} Spend Detected! 💡")
            .setContentText("Spent at $merchant. Tap to instantly log this expense.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.notify((System.currentTimeMillis() % 10000).toInt(), notification)
    }
}
