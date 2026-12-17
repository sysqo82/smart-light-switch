package com.example.smartlightswitch

import com.example.smartlightswitch.RuleTimerFlow.Outcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleTimerFlowTest {

    private class FakeRuleTimer : RuleTimer {
        val running = HashSet<String>()
        var starts = 0
        override fun start(rule: AutomationRule) { running.add(rule.id); starts++ }
        override fun cancel(rule: AutomationRule) { running.remove(rule.id) }
        override fun isRunning(rule: AutomationRule) = rule.id in running
    }

    private val rule = AutomationRule(name = "Auto off", deviceId = "d1", deviceName = "Lamp", delayMinutes = 10)
    private val timer = FakeRuleTimer()

    @Test fun triggerStartsTimer() {
        assertEquals(Outcome.STARTED, RuleTimerFlow.onDp(rule, true, timer))
        assertTrue(timer.isRunning(rule))
    }

    @Test fun triggerWhileRunningRestartsTimer() {
        RuleTimerFlow.onDp(rule, true, timer)
        assertEquals(Outcome.STARTED, RuleTimerFlow.onDp(rule, true, timer))
        assertEquals(2, timer.starts)
        assertTrue(timer.isRunning(rule))
    }

    @Test fun cancelValueWhileRunningCancelsTimer() {
        RuleTimerFlow.onDp(rule, true, timer)
        assertEquals(Outcome.CANCELLED, RuleTimerFlow.onDp(rule, false, timer))
        assertFalse(timer.isRunning(rule))
    }

    /** The bug this fixes: a timer still running after a process restart must be cancellable. */
    @Test fun cancelWorksForTimerStartedBeforeRestart() {
        timer.running.add(rule.id) // timer state lives in the RuleTimer, not in the caller
        assertEquals(Outcome.CANCELLED, RuleTimerFlow.onDp(rule, false, timer))
        assertFalse(timer.isRunning(rule))
    }

    @Test fun cancelValueWithNoTimerDoesNothing() {
        assertEquals(Outcome.NONE, RuleTimerFlow.onDp(rule, false, timer))
    }

    @Test fun cancelIgnoredWhenCancelDpDiffersFromTriggerDp() {
        val r = rule.copy(cancelDp = "2")
        RuleTimerFlow.onDp(r, true, timer)
        assertEquals(Outcome.NONE, RuleTimerFlow.onDp(r, false, timer))
        assertTrue(timer.isRunning(r))
    }
}
