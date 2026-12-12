package com.example.lab1.domain.usecase

import com.example.lab1.domain.model.*
import com.example.lab1.domain.repository.*
import com.example.lab1.domain.rule.*

/** Rules are independent of Android and the screen; missing ML context never blocks a safety action. */
class ApplySmartRuleUseCase(private val engine: DecisionEngine = DecisionEngine()) {
    fun onShake(settings: RuleSettings, currentlyOn: Boolean): LightDecision? =
        engine.onShake(settings.automatic, currentlyOn)?.let { it.copy(vibrate = it.vibrate && settings.vibrationEnabled) }
    fun onCommand(command: LightCommand, currentlyOn: Boolean) = engine.onCommand(command, currentlyOn)
}
