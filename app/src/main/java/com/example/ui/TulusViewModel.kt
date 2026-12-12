package com.example.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.GoogleAuthHelper
import com.example.auth.GoogleAuthResult
import com.example.data.local.AppLanguage
import com.example.data.local.DemoDataGenerator
import com.example.data.local.PreferencesManager
import com.example.data.local.ServiceLogEntity
import com.example.data.local.ThemeMode
import com.example.data.local.TulusDatabase
import com.example.data.local.VehicleEntity
import com.example.data.model.MalaysiaCarSpecs
import com.example.data.remote.CloudFirestoreRepository
import com.example.data.repository.TulusRepository
import com.example.ui.i18n.EnStrings
import com.example.ui.i18n.TulusStrings
import com.example.ui.i18n.stringsFor
import com.example.util.Formatters
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class UrgencyLevel {
    GREEN, AMBER, RED
}

data class HealthBadge(
    val level: UrgencyLevel,
    val title: String,
    val detail: String
)

enum class TulusTab {
    GARAGE, SPECS, LOG, EXPENSES, PRO
}

enum class StorageMode {
    LOCAL_GUEST,
    LOCAL_PRO_TESTING,
    LOCAL_FREE_ACCOUNT,
    CLOUD_PRO
}

data class TulusUiState(
    val activeTab: TulusTab = TulusTab.GARAGE,
    val vehicles: List<VehicleEntity> = emptyList(),
    val logs: List<ServiceLogEntity> = emptyList(),
    val activeVehicleId: String = "",
    val selectedSpecId: String = "myvi-g3",
    val currentUser: FirebaseUser? = null,
    val isGuestMode: Boolean = true,
    val isSigningIn: Boolean = false,
    val authErrorMessage: String? = null,
    val isPro: Boolean = false,
    val language: AppLanguage = AppLanguage.EN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val storageUsedKb: Double = 0.0,
    val upgradePromptMessage: String? = null,
    val showProCheckout: Boolean = false,
    val toastMessage: String? = null
) {
    val isAuthenticatedOrGuest: Boolean
        get() = currentUser != null || isGuestMode

    val storageMode: StorageMode
        get() = when {
            currentUser != null && isPro -> StorageMode.CLOUD_PRO
            currentUser != null -> StorageMode.LOCAL_FREE_ACCOUNT
            isPro -> StorageMode.LOCAL_PRO_TESTING
            else -> StorageMode.LOCAL_GUEST
        }

    val visibleVehicles: List<VehicleEntity>
        get() = vehicles

    val activeVehicle: VehicleEntity?
        get() = if (!isPro) {
            vehicles.firstOrNull()
        } else {
            vehicles.firstOrNull { it.id == activeVehicleId } ?: vehicles.firstOrNull()
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TulusViewModel(application: Application) : AndroidViewModel(application) {

    private val localRepository: TulusRepository
    private val cloudRepository: CloudFirestoreRepository

    private val _activeTab = MutableStateFlow(TulusTab.GARAGE)
    private val _selectedSpecId = MutableStateFlow("myvi-g3")
    private val _storageUsedKb = MutableStateFlow(0.0)
    private val _upgradePromptMessage = MutableStateFlow<String?>(null)
    private val _showProCheckout = MutableStateFlow(false)
    private val _toastMessage = MutableStateFlow<String?>(null)
    private val _isSigningIn = MutableStateFlow(false)
    private val _authErrorMessage = MutableStateFlow<String?>(null)
    private val _pendingCheckoutAfterSignIn = MutableStateFlow(false)

    private val authUserFlow = GoogleAuthHelper.authStateFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        MalaysiaCarSpecs.initialize(application)
        val db = TulusDatabase.getInstance(application)
        val prefs = PreferencesManager(application)
        localRepository = TulusRepository(application, db.tulusDao(), prefs)
        cloudRepository = CloudFirestoreRepository(application)

        viewModelScope.launch {
            localRepository.ensureInitialDemoData()
            refreshStorageStats()
        }
    }

    // Free Tier (Guest OR Signed-In Free) reads ONLY from local Room storage.
    // Pro Tier (Signed-In + Pro) reads & syncs from Cloud Firestore.
    private val activeVehiclesFlow = combine(
        authUserFlow,
        localRepository.isProFlow
    ) { user, proPref ->
        user to (user != null && proPref)
    }.flatMapLatest { (user, useCloud) ->
        if (useCloud && user != null) {
            cloudRepository.observeVehicles(user.uid)
        } else {
            localRepository.vehiclesFlow
        }
    }

    private val activeLogsFlow = combine(
        authUserFlow,
        localRepository.isProFlow
    ) { user, proPref ->
        user to (user != null && proPref)
    }.flatMapLatest { (user, useCloud) ->
        if (useCloud && user != null) {
            cloudRepository.observeServiceLogs(user.uid)
        } else {
            localRepository.logsFlow
        }
    }

    val uiState: StateFlow<TulusUiState> = combine(
        _activeTab,
        activeVehiclesFlow,
        activeLogsFlow,
        localRepository.activeVehicleIdFlow,
        authUserFlow,
        localRepository.isGuestModeFlow,
        localRepository.isProFlow,
        localRepository.languageFlow,
        localRepository.themeModeFlow,
        _storageUsedKb,
        _upgradePromptMessage,
        _showProCheckout,
        _toastMessage,
        _isSigningIn,
        _authErrorMessage
    ) { values ->
        val tab = values[0] as TulusTab
        @Suppress("UNCHECKED_CAST")
        val vehicles = values[1] as List<VehicleEntity>
        @Suppress("UNCHECKED_CAST")
        val logs = values[2] as List<ServiceLogEntity>
        val activeVehId = values[3] as String
        val user = values[4] as FirebaseUser?
        val isGuest = values[5] as Boolean
        val isProPref = values[6] as Boolean
        val language = values[7] as AppLanguage
        val themeMode = values[8] as ThemeMode
        val storageKb = values[9] as Double
        val upgradeMsg = values[10] as String?
        val showCheckout = values[11] as Boolean
        val toastMsg = values[12] as String?
        val signingIn = values[13] as Boolean
        val authErr = values[14] as String?

        // Pro features work in Guest testing mode (local Room DB) or signed-in (Cloud Firestore)
        val effectivePro = isProPref

        TulusUiState(
            activeTab = tab,
            vehicles = vehicles,
            logs = logs,
            activeVehicleId = if (!effectivePro && vehicles.isNotEmpty()) vehicles.first().id else activeVehId,
            selectedSpecId = _selectedSpecId.value,
            currentUser = user,
            isGuestMode = isGuest,
            isSigningIn = signingIn,
            authErrorMessage = authErr,
            isPro = effectivePro,
            language = language,
            themeMode = themeMode,
            storageUsedKb = storageKb,
            upgradePromptMessage = upgradeMsg,
            showProCheckout = showCheckout,
            toastMessage = toastMsg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TulusUiState()
    )

    private fun currentStrings(): TulusStrings = stringsFor(uiState.value.language)

    fun signInWithGoogle(activity: Activity, openCheckoutAfter: Boolean = false) {
        if (_isSigningIn.value) return
        _pendingCheckoutAfterSignIn.value = openCheckoutAfter
        _authErrorMessage.value = null
        _isSigningIn.value = true

        viewModelScope.launch {
            when (val res = GoogleAuthHelper.signInWithGoogle(activity)) {
                is GoogleAuthResult.Success -> {
                    val shouldOpenCheckout = _pendingCheckoutAfterSignIn.value
                    _pendingCheckoutAfterSignIn.value = false
                    onSignedInSuccess(res.user, openCheckout = shouldOpenCheckout)
                }
                GoogleAuthResult.Cancelled -> {
                    _pendingCheckoutAfterSignIn.value = false
                }
                GoogleAuthResult.NoCredential -> {
                    _pendingCheckoutAfterSignIn.value = false
                    val msg = if (uiState.value.language == AppLanguage.MS) {
                        "Tiada akaun Google ditemui pada peranti ini. Anda boleh teruskan sebagai Tetamu (Storan Tempatan)."
                    } else {
                        "No Google account credential found on this device. You can continue as Guest (Local Storage)."
                    }
                    _authErrorMessage.value = msg
                    _toastMessage.value = msg
                }
                is GoogleAuthResult.Error -> {
                    _pendingCheckoutAfterSignIn.value = false
                    _authErrorMessage.value = res.message
                    _toastMessage.value = res.message
                }
            }
            _isSigningIn.value = false
        }
    }

    private suspend fun onSignedInSuccess(user: FirebaseUser, openCheckout: Boolean) {
        localRepository.setGuestMode(false)
        _upgradePromptMessage.value = null
        val planTier = if (uiState.value.isPro) "pro" else "free"
        cloudRepository.ensureUserProfile(user, planTier)
        if (uiState.value.isPro) {
            val (localVehs, localLogs) = localRepository.getLocalSnapshot()
            cloudRepository.migrateLocalToCloudIfEmpty(localVehs, localLogs)
        }
        if (openCheckout) {
            _activeTab.value = TulusTab.PRO
            _showProCheckout.value = true
        } else {
            val label = user.displayName ?: user.email ?: "Google"
            _toastMessage.value = if (uiState.value.language == AppLanguage.MS) {
                "Log masuk berjaya sebagai $label"
            } else {
                "Signed in as $label"
            }
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch {
            _authErrorMessage.value = null
            localRepository.setProMode(false)
            localRepository.setGuestMode(true)
            localRepository.ensureInitialDemoData()
            refreshStorageStats()
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            localRepository.setProMode(false)
            localRepository.setGuestMode(true)
            GoogleAuthHelper.signOut(context)
            _activeTab.value = TulusTab.GARAGE
            _toastMessage.value = if (uiState.value.language == AppLanguage.MS) {
                "Log keluar berjaya. Kembali ke Mod Tetamu."
            } else {
                "Signed out. Switched back to Guest Mode."
            }
        }
    }

    fun selectTab(tab: TulusTab) {
        _activeTab.value = tab
    }

    fun openSpecsForCar(specId: String) {
        _selectedSpecId.value = specId
        _activeTab.value = TulusTab.SPECS
    }

    fun selectSpecModel(specId: String) {
        _selectedSpecId.value = specId
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            localRepository.setLanguage(language)
        }
    }

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            localRepository.setThemeMode(themeMode)
        }
    }

    fun selectVehicle(vehicle: VehicleEntity, index: Int) {
        if (!uiState.value.isPro && index >= 1) {
            _upgradePromptMessage.value = if (uiState.value.language == AppLanguage.MS) {
                "Pengurusan berbilang kenderaan (sehingga 10 kereta) adalah ciri TulusCar Pro."
            } else {
                "Multi-vehicle garage management (up to 10 vehicles) is a TulusCar Pro feature."
            }
            return
        }
        viewModelScope.launch {
            localRepository.setActiveVehicleId(vehicle.id)
        }
    }

    fun updateOdometer(vehicleId: String, newOdometer: Int) {
        viewModelScope.launch {
            val state = uiState.value
            if (state.storageMode == StorageMode.CLOUD_PRO) {
                val res = cloudRepository.updateOdometer(vehicleId, newOdometer)
                if (res.isFailure) {
                    _toastMessage.value = "Cloud sync failed: ${res.exceptionOrNull()?.message}"
                    return@launch
                }
            } else {
                localRepository.updateOdometer(vehicleId, newOdometer)
            }
            _toastMessage.value = if (state.language == AppLanguage.MS) {
                "Odometer dikemaskini ke ${Formatters.formatKm(newOdometer)}"
            } else {
                "Odometer updated to ${Formatters.formatKm(newOdometer)}"
            }
        }
    }

    fun addVehicle(specId: String, plate: String, year: Int, odometer: Int) {
        val state = uiState.value
        if (!state.isPro && state.vehicles.isNotEmpty()) {
            _upgradePromptMessage.value = if (state.language == AppLanguage.MS) {
                "Pelan Percuma menyokong 1 kenderaan. Naik taraf ke TulusCar Pro untuk mengurus hingga 10 kenderaan!"
            } else {
                "Free Tier supports 1 vehicle. Upgrade to TulusCar Pro to manage up to 10 family vehicles!"
            }
            return
        }
        if (state.vehicles.size >= 10) {
            _toastMessage.value = if (state.language == AppLanguage.MS) {
                "Had maksimum 10 kenderaan TulusCar Pro telah dicapai."
            } else {
                "Maximum 10 household vehicles reached on TulusCar Pro."
            }
            return
        }
        val spec = MalaysiaCarSpecs.findById(specId)
        val cleanModel = spec.name.substringBefore(" (")
        val newVeh = VehicleEntity(
            id = "veh-${System.currentTimeMillis()}",
            specId = specId,
            model = cleanModel,
            year = year,
            plate = plate.trim().uppercase().ifBlank { "MY CAR" },
            odometer = odometer,
            nextOilDueKm = odometer + spec.serviceIntervalKm,
            nextOilDueDate = "2027-06-30",
            aircondLastKm = odometer,
            aircondIntervalKm = 10000
        )
        viewModelScope.launch {
            if (state.storageMode == StorageMode.CLOUD_PRO) {
                val res = cloudRepository.addVehicle(newVeh)
                if (res.isFailure) {
                    _toastMessage.value = "Cloud sync failed: ${res.exceptionOrNull()?.message}"
                    return@launch
                }
                localRepository.setActiveVehicleId(newVeh.id)
            } else {
                localRepository.addVehicle(newVeh)
                refreshStorageStats()
            }
            _toastMessage.value = if (state.language == AppLanguage.MS) {
                "${newVeh.plate} ditambah ke Garaj Saya"
            } else {
                "Added ${newVeh.plate} to My Garage"
            }
        }
    }

    fun saveServiceLog(
        vehicleId: String,
        category: String,
        providerType: String,
        providerName: String,
        dateIso: String,
        mileage: Int,
        nextDueMileage: Int,
        costRm: Double,
        warrantyMonths: Int,
        notes: String,
        receiptPath: String?
    ) {
        val log = ServiceLogEntity(
            id = "log-${System.currentTimeMillis()}",
            vehicleId = vehicleId,
            category = category,
            providerType = providerType,
            providerName = providerName.trim(),
            dateIso = dateIso,
            mileage = mileage,
            nextDueMileage = nextDueMileage,
            costRm = costRm,
            warrantyMonths = warrantyMonths,
            notes = notes.trim(),
            receiptPath = receiptPath
        )
        viewModelScope.launch {
            val state = uiState.value
            if (state.storageMode == StorageMode.CLOUD_PRO) {
                val target = state.vehicles.firstOrNull { it.id == vehicleId }
                val updatedVehicle = target?.let { localRepository.computeUpdatedVehicleAfterLog(it, log) }
                val res = cloudRepository.addServiceLog(log, updatedVehicle)
                if (res.isFailure) {
                    _toastMessage.value = "Cloud save failed: ${res.exceptionOrNull()?.message}"
                    return@launch
                }
            } else {
                localRepository.addServiceLog(log)
                refreshStorageStats()
            }
            _toastMessage.value = if (state.language == AppLanguage.MS) {
                "Servis disimpan! Garis masa & odometer dikemaskini."
            } else {
                "Service saved! Garage timeline & odometer updated."
            }
            _activeTab.value = TulusTab.GARAGE
        }
    }

    fun setProMode(enabled: Boolean) {
        val state = uiState.value
        if (enabled) {
            _showProCheckout.value = true
            return
        }
        viewModelScope.launch {
            localRepository.setProMode(false)
            if (state.currentUser != null) {
                cloudRepository.updatePlanTier("free")
            }
            val localSnapshot = localRepository.getLocalSnapshot()
            if (localSnapshot.first.isNotEmpty()) {
                localRepository.setActiveVehicleId(localSnapshot.first.first().id)
            }
            _toastMessage.value = if (state.language == AppLanguage.MS) {
                "Ditukar ke Mod Tetamu Percuma (Storan Tempatan)."
            } else {
                "Switched to Guest Free Tier (Local Device Storage)."
            }
        }
    }

    fun openProCheckout() {
        _showProCheckout.value = true
    }

    fun dismissProCheckout() {
        _showProCheckout.value = false
    }

    suspend fun completeDummyProPurchase(referenceId: String) {
        activateProCloudInternal(referenceId)
    }

    private suspend fun activateProCloudInternal(referenceId: String? = null) {
        val user = uiState.value.currentUser
        val refSuffix = if (!referenceId.isNullOrBlank()) " ($referenceId)" else ""
        if (user == null) {
            localRepository.setGuestMode(true)
            localRepository.setProMode(true)
            _toastMessage.value = if (uiState.value.language == AppLanguage.MS) {
                "TulusCar Pro aktif dalam Mod Ujian Tetamu$refSuffix (Storan Tempatan)."
            } else {
                "TulusCar Pro active in Guest Testing mode$refSuffix (Local Storage)."
            }
            return
        }
        cloudRepository.ensureUserProfile(user, "pro")
        val (localVehs, localLogs) = localRepository.getLocalSnapshot()
        val migRes = cloudRepository.migrateLocalToCloudIfEmpty(localVehs, localLogs)
        localRepository.setProMode(true)
        val count = migRes.getOrDefault(0)
        _toastMessage.value = if (uiState.value.language == AppLanguage.MS) {
            if (count > 0) "TulusCar Pro aktif$refSuffix! $count kenderaan disegerak ke Cloud Firestore."
            else "TulusCar Pro (Cloud Firestore) diaktifkan$refSuffix."
        } else {
            if (count > 0) "TulusCar Pro active$refSuffix! Migrated $count vehicles to Cloud Firestore."
            else "TulusCar Pro (Cloud Firestore) activated$refSuffix."
        }
    }

    fun promptUpgrade(message: String) {
        _upgradePromptMessage.value = message
    }

    fun dismissUpgradePrompt() {
        _upgradePromptMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun resetDemoData() {
        viewModelScope.launch {
            val state = uiState.value
            if (state.storageMode == StorageMode.CLOUD_PRO) {
                val res = cloudRepository.resetCloudDemoData(emptyList(), emptyList())
                if (res.isFailure) {
                    _toastMessage.value = "Cloud clear failed: ${res.exceptionOrNull()?.message}"
                    return@launch
                }
                localRepository.setActiveVehicleId("")
            } else {
                localRepository.resetDemoData()
                refreshStorageStats()
            }
            _toastMessage.value = if (state.language == AppLanguage.MS) {
                "Semua data garaj telah dikosongkan."
            } else {
                "All garage vehicles and logs cleared."
            }
            _activeTab.value = TulusTab.GARAGE
        }
    }

    suspend fun generateBackupJson(): String {
        return if (uiState.value.storageMode == StorageMode.CLOUD_PRO) {
            cloudRepository.buildCloudJsonBackup()
        } else {
            localRepository.buildJsonBackup()
        }
    }

    private suspend fun refreshStorageStats() {
        val bytes = localRepository.calculateLocalStorageBytes()
        _storageUsedKb.value = bytes / 1024.0
    }

    fun computeHealthBadges(
        vehicle: VehicleEntity,
        logs: List<ServiceLogEntity>,
        strings: TulusStrings = EnStrings
    ): List<HealthBadge> {
        val badges = mutableListOf<HealthBadge>()
        val kmLeftOil = vehicle.nextOilDueKm - vehicle.odometer

        // 1. Engine Oil & Filter
        when {
            kmLeftOil <= 0 -> badges.add(
                HealthBadge(
                    UrgencyLevel.RED,
                    strings.statusOverdue,
                    strings.oilOverdueDetail(Formatters.formatKm(kotlin.math.abs(kmLeftOil)))
                )
            )
            kmLeftOil <= 1000 -> badges.add(
                HealthBadge(
                    UrgencyLevel.AMBER,
                    strings.statusDueSoon,
                    strings.oilDueSoonDetail(
                        Formatters.formatKm(kmLeftOil),
                        Formatters.formatDateMY(vehicle.nextOilDueDate)
                    )
                )
            )
            else -> badges.add(
                HealthBadge(
                    UrgencyLevel.GREEN,
                    strings.statusUpToDate,
                    strings.oilUpToDateDetail(
                        Formatters.formatKm(vehicle.nextOilDueKm),
                        Formatters.formatDateMY(vehicle.nextOilDueDate)
                    )
                )
            )
        }

        // 2. Battery Warranty status
        val batteryLog = logs
            .filter { it.vehicleId == vehicle.id && it.category == "Battery" && it.warrantyMonths > 0 }
            .maxByOrNull { it.dateIso }
        if (batteryLog != null) {
            val warranty = Formatters.getWarrantyStatus(batteryLog.dateIso, batteryLog.warrantyMonths)
            if (warranty != null) {
                when {
                    warranty.isExpired -> badges.add(
                        HealthBadge(
                            UrgencyLevel.RED,
                            strings.statusWarrantyExpired,
                            strings.batteryExpiredDetail(kotlin.math.abs(warranty.daysRemaining))
                        )
                    )
                    warranty.isExpiringSoon -> badges.add(
                        HealthBadge(
                            UrgencyLevel.AMBER,
                            strings.statusDueSoon,
                            strings.batteryExpiringSoonDetail(warranty.daysRemaining)
                        )
                    )
                    else -> badges.add(
                        HealthBadge(
                            UrgencyLevel.GREEN,
                            strings.statusWarrantyActive,
                            strings.batteryActiveDetail(warranty.daysRemaining)
                        )
                    )
                }
            }
        }

        // 3. Aircond Cabin Filter / Alignment check
        val kmSinceAircond = vehicle.odometer - vehicle.aircondLastKm
        val interval = vehicle.aircondIntervalKm.coerceAtLeast(5000)
        when {
            kmSinceAircond >= interval -> badges.add(
                HealthBadge(
                    UrgencyLevel.RED,
                    strings.statusOverdue,
                    strings.aircondOverdueDetail(Formatters.formatKm(kmSinceAircond - interval))
                )
            )
            interval - kmSinceAircond <= 1500 -> badges.add(
                HealthBadge(
                    UrgencyLevel.AMBER,
                    strings.statusDueSoon,
                    strings.aircondDueSoonDetail(Formatters.formatKm(interval - kmSinceAircond))
                )
            )
        }

        return badges
    }
}
