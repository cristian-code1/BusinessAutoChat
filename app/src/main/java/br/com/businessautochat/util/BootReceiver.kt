package br.com.businessautochat.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Placeholder para reiniciar agendamentos do WorkManager após boot.
 * Será expandido na etapa de automação.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // TODO: reschedule WorkManager tasks
        }
    }
}
