package com.example.smartlightswitch

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.util.Log

/**
 * [RuleTimer] backed by AlarmManager, so timers survive process death and Doze mode.
 * A timer is running while its PendingIntent exists; [AutomationAlarmReceiver] cancels it on fire.
 */
class AlarmRuleTimer(private val context: Context) : RuleTimer {

    override fun start(rule: AutomationRule) {
        val am = context.getSystemService(AlarmManager::class.java)
        val pi = pendingIntent(rule, PendingIntent.FLAG_UPDATE_CURRENT)!!
        val triggerAt = SystemClock.elapsedRealtime() + rule.delayMinutes * 60_000L

        // On API 31+ exact alarms require the SCHEDULE_EXACT_ALARM permission to be granted
        // by the user via Settings. If it hasn't been, fall back to inexact (±5-15 min) so
        // the automation still fires rather than silently failing.
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
        if (canExact) {
            am.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pi)
            Log.d(TAG, "Exact alarm scheduled for rule '${rule.name}' in ${rule.delayMinutes} min")
        } else {
            am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pi)
            Log.w(TAG, "SCHEDULE_EXACT_ALARM not granted – using inexact alarm for rule '${rule.name}'")
        }
    }

    override fun cancel(rule: AutomationRule) {
        val pi = pendingIntent(rule, PendingIntent.FLAG_NO_CREATE) ?: return
        context.getSystemService(AlarmManager::class.java).cancel(pi)
        pi.cancel()
        Log.d(TAG, "Alarm cancelled for rule '${rule.name}'")
    }

    override fun isRunning(rule: AutomationRule): Boolean =
        pendingIntent(rule, PendingIntent.FLAG_NO_CREATE) != null

    private fun pendingIntent(rule: AutomationRule, flag: Int): PendingIntent? =
        PendingIntent.getBroadcast(
            context,
            rule.id.hashCode(),
            Intent(context, AutomationAlarmReceiver::class.java)
                .putExtra(AutomationAlarmReceiver.EXTRA_RULE_ID, rule.id),
            flag or PendingIntent.FLAG_IMMUTABLE
        )

    companion object {
        private const val TAG = "AlarmRuleTimer"
    }
}
