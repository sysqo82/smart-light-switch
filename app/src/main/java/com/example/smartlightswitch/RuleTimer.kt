package com.example.smartlightswitch

/** Countdown for a rule's delayed action. The single source of truth for "is a timer running". */
interface RuleTimer {
    /** Starts (or replaces) the countdown of [AutomationRule.delayMinutes] for [rule]. */
    fun start(rule: AutomationRule)
    fun cancel(rule: AutomationRule)
    fun isRunning(rule: AutomationRule): Boolean
}

/** Decides what a DP change means for a rule's timer. */
object RuleTimerFlow {

    enum class Outcome { STARTED, CANCELLED, NONE }

    fun onDp(rule: AutomationRule, dpBool: Boolean, timer: RuleTimer): Outcome = when {
        // Trigger fired → restart timer
        dpBool == rule.triggerValue -> {
            timer.cancel(rule)
            timer.start(rule)
            Outcome.STARTED
        }
        // Cancel condition met while a timer is running → stop timer
        dpBool == rule.cancelValue && rule.cancelDp == rule.triggerDp && timer.isRunning(rule) -> {
            timer.cancel(rule)
            Outcome.CANCELLED
        }
        else -> Outcome.NONE
    }
}
