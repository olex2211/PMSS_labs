package com.example.lab1

import androidx.lifecycle.viewModelScope
import com.example.lab1.domain.model.RuleSettings
import com.example.lab1.domain.repository.SettingsRepository
import com.example.lab1.domain.repository.SilentLogger
import com.example.lab1.presentation.settings.SettingsAction
import com.example.lab1.presentation.settings.SettingsEvent
import com.example.lab1.presentation.settings.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    private val store = object : SettingsRepository {
        override val rules = MutableStateFlow(RuleSettings())
        var fail = false
        override fun cameraAllowed() = true
        override suspend fun save(settings: RuleSettings) {
            check(!fail) { "Storage exception" }
            rules.value = settings
        }
    }
    private lateinit var vm: SettingsViewModel

    @Before fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        vm = SettingsViewModel(store, SilentLogger)
    }

    @After fun tearDown() {
        vm.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test fun dashboardEditsAreRetainedOnTheNextSettingsSave() {
        store.rules.value = RuleSettings(thresholdG = 3f, automatic = false)
        assertEquals("3.0", vm.state.value.thresholdText)
        vm.onAction(SettingsAction.VibrationChanged(false))
        vm.onAction(SettingsAction.Save)
        assertEquals(RuleSettings(3f, automatic = false, vibrationEnabled = false), store.rules.value)
    }

    @Test fun invalidDraftKeepsTheSavedThresholdAndAcceptsACorrectedComma() {
        vm.onAction(SettingsAction.ThresholdTextChanged("999"))
        vm.onAction(SettingsAction.Save)
        assertNotNull(vm.state.value.thresholdError)
        assertEquals(2.5f, store.rules.value.thresholdG)
        vm.onAction(SettingsAction.ThresholdTextChanged("2,8"))
        vm.onAction(SettingsAction.Save)
        assertNull(vm.state.value.thresholdError)
        assertEquals(2.8f, store.rules.value.thresholdG)
    }

    @Test fun failedResetKeepsTheActiveRuleAndShowsASafeError() = runTest {
        store.rules.value = RuleSettings(thresholdG = 3f)
        store.fail = true
        vm.onAction(SettingsAction.Reset)
        assertEquals(SettingsEvent.ShowMessage("Something went wrong"), vm.events.first())
        assertEquals(3f, vm.state.value.thresholdG)
        assertFalse(vm.state.value.saving)
        store.fail = false
        vm.onAction(SettingsAction.Reset)
        assertEquals(RuleSettings(), store.rules.value)
    }
}
