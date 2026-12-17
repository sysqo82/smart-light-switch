package com.example.smartlightswitch

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.thingclips.smart.home.sdk.ThingHomeSdk
import com.thingclips.smart.sdk.api.IResultCallback
import org.json.JSONObject

/**
 * Receives alarms scheduled by [AlarmRuleTimer] and executes the automation action.
 * Using AlarmManager ensures the timer fires even when the process is dead or in Doze mode.
 */
class AutomationAlarmReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "AutomationAlarmReceiver"
        const val EXTRA_RULE_ID = "rule_id"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val ruleId = intent.getStringExtra(EXTRA_RULE_ID) ?: run {
            Log.w(TAG, "Alarm fired with no rule_id"); return
        }
        val rule = AutomationRepository.getRules(context).find { it.id == ruleId } ?: run {
            Log.w(TAG, "Rule $ruleId not found – may have been deleted"); return
        }
        // The timer has fired, so it is no longer running
        AlarmRuleTimer(context).cancel(rule)

        if (!rule.enabled) {
            Log.d(TAG, "Rule '${rule.name}' is disabled – skipping action"); return
        }

        Log.d(TAG, "Alarm fired for rule '${rule.name}' – executing action")

        val pendingResult = goAsync()
        val device = ThingHomeSdk.newDeviceInstance(rule.deviceId)
        val dpJson = JSONObject().put(rule.actionDp, rule.actionValue).toString()
        device.publishDps(dpJson, object : IResultCallback {
            override fun onSuccess() {
                Log.d(TAG, "Action for '${rule.name}' succeeded")
                finish()
            }
            override fun onError(code: String?, error: String?) {
                Log.e(TAG, "Action for '${rule.name}' failed: $error ($code)")
                finish()
            }
            private fun finish() {
                // Let the service refresh its timer counter
                runCatching { AutomationService.start(context) }
                    .onFailure { Log.w(TAG, "Could not refresh AutomationService", it) }
                pendingResult.finish()
            }
        })
    }
}
