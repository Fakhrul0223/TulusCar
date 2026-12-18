package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.TulusAuthHelper
import com.example.auth.TulusAuthResult
import com.example.data.local.AppLanguage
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
import com.example.util.NetworkMonitor
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class UrgencyLevel {
    RED, AMBER, GREEN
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
    CLOUD_OFFLINE,
    CLOUD_SYNCED
}

data class TulusUiState(
    val activeTab: TulusTab = TulusTab.GARAGE,
    val vehicles: List<VehicleEntity> = emptyList(),
    val logs: List<ServiceLogEntity> = emptyList(),
    val activeVehicleId: String = "",
    val selectedSpecId: String = "myvi-g3",
    val currentUser: FirebaseUser? = null,
    val isOnline: Boolean = true,
    val hasPendingCloudSync: Boolean = false,
    val isGuestMode: Boolean = true,
    val isSigningIn: Boolean = false,
    val showAuthDialog: Boolean = false,
    val authDialogCreateMode: Boolean = true,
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
            currentUser != null && isOnline -> StorageMode.CLOUD_SYNCED
            currentUser != null && !isOnline -> StorageMode.CLOUD_OFFLINE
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

class TulusViewModel(application: Application) : AndroidViewModel(application) {

    private val localRepository: TulusRepository
    private val cloudRepository: CloudFirestoreRepository
    private val networkMonitor: NetworkMonitor

    private val _activeTab = MutableStateFlow(TulusTab.GARAGE)
    private val _selectedSpecId = MutableStateFlow("myvi-g3")
    private val _storageUsedKb = MutableStateFlow(0.0)
    private val _upgradePromptMessage = MutableStateFlow<String?>(null)
    private val _showProCheckout = MutableStateFlow(false)
    private val _toastMessage = MutableStateFlow<String?>(null)
    private val _isSigningIn = MutableStateFlow(false)
    private val _showAuthDialog = MutableStateFlow(false)
    private val _authDialogCreateMode = MutableStateFlow(true)
    private val _authErrorMessage = MutableStateFlow<String?>(null)

    private val authUserFlow = TulusAuthHelper.authStateFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val isOnlineFlow: StateFlow<Boolean>
    private val syncMutex = Mutex()

    init {
        MalaysiaCarSpecs.initialize(application)
        val db = TulusDatabase.getInstance(application)
        val prefs = PreferencesManager(application)
        localRepository = TulusRepository(application, db.tulusDao(), prefs)
        cloudRepository = CloudFirestoreRepository(application)
        networkMonitor = NetworkMonitor(application)

        isOnlineFlow = networkMonitor.isOnlineFlow
            .stateIn(viewModelScope, SharingStarted.Eagerly, networkMonitor.isCurrentlyOnline())
    }

    val uiState: StateFlow<TulusUiState> = combine(
        _activeTab,
        localRepository.vehiclesFlow,
        localRepository.logsFlow,
        localRepository.activeVehicleIdFlow,
        authUserFlow,
        isOnlineFlow,
        localRepository.pendingCloudSyncFlow,
        localRepository.isGuestModeFlow,
        localRepository.isProFlow,
        localRepository.languageFlow,
        localRepository.themeModeFlow,
        _storageUsedKb,
        _upgradePromptMessage,
        _showProCheckout,
        _toastMessage,
        _isSigningIn,
        _showAuthDialog,
        _authDialogCreateMode,
        _authErrorMessage
    ) { values ->
        val tab = values[0] as TulusTab
        @Suppress("UNCHECKED_CAST")
        val vehicles = values[1] as List<VehicleEntity>
        @Suppress("UNCHECKED_CAST")
        val logs = values[2] as List<ServiceLogEntity>
        val activeVehId = values[3] as String
        val user = values[4] as FirebaseUser?
        val online = values[5] as Boolean
        val pendingSync = values[6] as Boolean
        val isGuest = values[7] as Boolean
        val isProPref = values[8] as Boolean
        val language = values[9] as AppLanguage
        val themeMode = values[10] as ThemeMode
        val storageKb = values[11] as Double
        val upgradeMsg = values[12] as String?
        val showCheckout = values[13] as Boolean
        val toastMsg = values[14] as String?
        val signingIn = values[15] as Boolean
        val showAuthDlg = values[16] as Boolean
        val createMode = values[17] as Boolean
        val authErr = values[18] as String?

        TulusUiState(
            activeTab = tab,
            vehicles = vehicles,
            logs = logs,
            activeVehicleId = if (!isProPref && vehicles.isNotEmpty()) vehicles.first().id else activeVehId,
            selectedSpecId = _selectedSpecId.value,
            currentUser = user,
            isOnline = online,
            hasPendingCloudSync = pendingSync,
            isGuestMode = isGuest,
            isSigningIn = signingIn,
            showAuthDialog = showAuthDlg,
            authDialogCreateMode = createMode,
            authErrorMessage = authErr,
            isPro = isProPref,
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

    init {
        viewModelScope.launch {
            localRepository.ensureInitialDemoData()
            refreshStorageStats()
        }

        // Auto-sync offline edits + real-time bi-directional cloud listeners whenever signed in & online
        viewModelScope.launch {
            combine(authUserFlow, isOnlineFlow) { user, online ->
                user to online
            }.collectLatest { (user, online) ->
                if (user != null && online) {
                    syncUserWithFirebase(user, showSuccessToast = false)

                    coroutineScope {
                        launch {
                            combine(
                                cloudRepository.observeVehicles(user.uid),
                                cloudRepository.observeServiceLogs(user.uid)
                            ) { cloudVehs, cloudLogs ->
                                cloudVehs to cloudLogs
                            }.collect { (cloudVehs, cloudLogs) ->
                                if (!localRepository.hasPendingCloudSync() &&
                                    localRepository.getPendingDeletedVehicleIds().isEmpty() &&
                                    !syncMutex.isLocked
                                ) {
                                    localRepository.mergeCloudIntoLocal(
                                        cloudVehicles = cloudVehs,
                                        cloudLogs = cloudLogs,
                                        replaceExisting = true,
                                        preserveReceiptPaths = true
                                    )
                                    refreshStorageStats()
                                }
                            }
                        }

                        launch {
                            cloudRepository.observeUserPlanTier(user.uid).collect { tier ->
                                if (tier == "pro" && !localRepository.isPro()) {
                                    localRepository.setProMode(true)
                                }
                            }
                        }

                        launch {
                            localRepository.pendingCloudSyncFlow.collectLatest { pending ->
                                if (pending) {
                                    delay(2000)
                                    if (networkMonitor.isCurrentlyOnline() && authUserFlow.value?.uid == user.uid) {
                                        syncUserWithFirebase(user, showSuccessToast = false)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun isMs(): Boolean = uiState.value.language == AppLanguage.MS

    fun openAuthDialog(createMode: Boolean = true) {
        _authErrorMessage.value = null
        _authDialogCreateMode.value = createMode
        _showAuthDialog.value = true
    }

    fun dismissAuthDialog() {
        _authErrorMessage.value = null
        _showAuthDialog.value = false
    }

    fun setAuthDialogMode(createMode: Boolean) {
        _authErrorMessage.value = null
        _authDialogCreateMode.value = createMode
    }

    fun createAccount(username: String, email: String, password: String) {
        if (_isSigningIn.value) return
        _authErrorMessage.value = null
        _isSigningIn.value = true

        viewModelScope.launch {
            when (val res = TulusAuthHelper.createAccount(getApplication(), username, email, password, uiState.value.language)) {
                is TulusAuthResult.Success -> {
                    _showAuthDialog.value = false
                    onSignedInSuccess(res.user, isNewRegistration = true)
                }
                is TulusAuthResult.Error -> {
                    _authErrorMessage.value = res.message
                }
            }
            _isSigningIn.value = false
        }
    }

    fun signInWithUsername(username: String, password: String) {
        if (_isSigningIn.value) return
        _authErrorMessage.value = null
        _isSigningIn.value = true

        viewModelScope.launch {
            when (val res = TulusAuthHelper.signInWithUsername(getApplication(), username, password, uiState.value.language)) {
                is TulusAuthResult.Success -> {
                    _showAuthDialog.value = false
                    onSignedInSuccess(res.user, isNewRegistration = false)
                }
                is TulusAuthResult.Error -> {
                    _authErrorMessage.value = res.message
                }
            }
            _isSigningIn.value = false
        }
    }

    fun sendPasswordReset(username: String) {
        if (_isSigningIn.value) return
        _authErrorMessage.value = null
        _isSigningIn.value = true

        viewModelScope.launch {
            val res = TulusAuthHelper.sendPasswordReset(getApplication(), username, uiState.value.language)
            if (res.isSuccess) {
                val masked = res.getOrNull().orEmpty()
                _toastMessage.value = if (isMs()) {
                    "Pautan tetapan semula kata laluan dihantar ke $masked"
                } else {
                    "Password reset email sent to $masked"
                }
            } else {
                _authErrorMessage.value = res.exceptionOrNull()?.message
            }
            _isSigningIn.value = false
        }
    }

    private suspend fun onSignedInSuccess(user: FirebaseUser, isNewRegistration: Boolean) {
        localRepository.setGuestMode(false)
        _upgradePromptMessage.value = null
        val online = networkMonitor.isCurrentlyOnline()
        if (online) {
            syncUserWithFirebase(user, showSuccessToast = false)
        } else {
            localRepository.setPendingCloudSync(true)
        }
        val label = user.displayName?.takeIf { it.isNotBlank() } ?: user.email ?: "TulusCar"
        _toastMessage.value = when {
            isNewRegistration && online -> if (isMs()) {
                "Akaun dicipta & disegerakkan ke awan sebagai $label"
            } else {
                "Account created & synced to cloud as $label"
            }
            isNewRegistration -> if (isMs()) {
                "Akaun dicipta ($label). Data akan disegerak bila internet disambung."
            } else {
                "Account created ($label). Data will sync once internet connects."
            }
            online -> if (isMs()) {
                "Log masuk berjaya & disegerakkan ke awan ($label)"
            } else {
                "Signed in & synced to cloud ($label)"
            }
            else -> if (isMs()) {
                "Log masuk sebagai $label (Luar talian — auto-segerak bila online)"
            } else {
                "Signed in as $label (Offline — auto-syncs when online)"
            }
        }
    }

    fun syncNow() {
        val user = uiState.value.currentUser
        if (user == null) {
            openAuthDialog(createMode = true)
            return
        }
        if (!networkMonitor.isCurrentlyOnline()) {
            _toastMessage.value = if (isMs()) {
                "Tiada sambungan internet. Data kekal selamat di peranti & akan auto-segerak bila online."
            } else {
                "No internet connection. Your data stays safe locally and will auto-sync when online."
            }
            return
        }
        viewModelScope.launch {
            syncUserWithFirebase(user, showSuccessToast = true)
        }
    }

    fun onAppResumed() {
        val user = authUserFlow.value ?: return
        if (!networkMonitor.isCurrentlyOnline()) return
        viewModelScope.launch {
            if (localRepository.hasPendingCloudSync()) {
                syncUserWithFirebase(user, showSuccessToast = false)
            }
        }
    }

    private suspend fun syncUserWithFirebase(user: FirebaseUser, showSuccessToast: Boolean) {
        syncMutex.withLock {
            val localIsPro = localRepository.isPro()
            val profileRes = cloudRepository.ensureUserProfile(user, localIsPro)
            if (profileRes.isFailure) {
                localRepository.setPendingCloudSync(true)
                if (showSuccessToast) {
                    _toastMessage.value = profileRes.exceptionOrNull()?.message
                }
                return
            }

            val effectiveTier = profileRes.getOrNull()
            if (effectiveTier == "pro" && !localIsPro) {
                localRepository.setProMode(true)
            }

            val lastUid = localRepository.getLastSyncedUid()
            val isSwitchingAccount = lastUid.isNotBlank() && lastUid != user.uid
            if (isSwitchingAccount) {
                localRepository.clearPendingDeletedVehicleIds()
            }
            var uploadedCount = 0

            // 1. Flush any offline vehicle deletions, then push local vehicles & logs
            if (!isSwitchingAccount) {
                val pendingDeletes = localRepository.getPendingDeletedVehicleIds()
                for (deletedId in pendingDeletes) {
                    val delRes = cloudRepository.deleteVehicle(deletedId)
                    if (delRes.isSuccess) {
                        localRepository.removePendingDeletedVehicleId(deletedId)
                    } else {
                        localRepository.setPendingCloudSync(true)
                        if (showSuccessToast) {
                            _toastMessage.value = delRes.exceptionOrNull()?.message
                        }
                        return
                    }
                }

                val (localVehs, localLogs) = localRepository.getLocalSnapshot()
                if (localVehs.isNotEmpty() || localLogs.isNotEmpty()) {
                    val pushRes = cloudRepository.syncLocalGarageToCloud(localVehs, localLogs)
                    if (pushRes.isFailure) {
                        localRepository.setPendingCloudSync(true)
                        if (showSuccessToast) {
                            _toastMessage.value = pushRes.exceptionOrNull()?.message
                        }
                        return
                    }
                    uploadedCount = pushRes.getOrDefault(0)
                }
            }

            // 2. Pull cloud snapshot and update local Room cache so offline mode has latest data
            val snapRes = cloudRepository.fetchCloudSnapshot(user.uid)
            if (snapRes.isSuccess) {
                val (cloudVehs, cloudLogs) = snapRes.getOrThrow()
                localRepository.mergeCloudIntoLocal(
                    cloudVehicles = cloudVehs,
                    cloudLogs = cloudLogs,
                    replaceExisting = true,
                    preserveReceiptPaths = !isSwitchingAccount
                )
                localRepository.setLastSyncedUid(user.uid)
                localRepository.setPendingCloudSync(false)
                refreshStorageStats()
                val isMalay = localRepository.getLanguage() == AppLanguage.MS
                if (showSuccessToast) {
                    _toastMessage.value = if (isMalay) {
                        "Data disegerakkan ke simpanan awan!"
                    } else {
                        "Data synced to cloud!"
                    }
                } else if (uploadedCount > 0) {
                    _toastMessage.value = if (isMalay) {
                        "$uploadedCount rekod luar talian diauto-segerakkan ke awan"
                    } else {
                        "$uploadedCount offline record(s) auto-synced to cloud"
                    }
                }
            } else {
                localRepository.setPendingCloudSync(true)
                if (showSuccessToast) {
                    _toastMessage.value = snapRes.exceptionOrNull()?.message
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            localRepository.setGuestMode(true)
            localRepository.setPendingCloudSync(false)
            localRepository.clearPendingDeletedVehicleIds()
            TulusAuthHelper.signOut()
            _toastMessage.value = if (isMs()) {
                "Log keluar berjaya. Kembali ke Mod Tetamu (Storan Peranti)."
            } else {
                "Signed out. Switched back to Guest Mode (Local Device)."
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
            _upgradePromptMessage.value = if (isMs()) {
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
            localRepository.updateOdometer(vehicleId, newOdometer)
            if (state.currentUser != null) {
                if (networkMonitor.isCurrentlyOnline()) {
                    val res = cloudRepository.updateOdometer(vehicleId, newOdometer)
                    if (res.isFailure) localRepository.setPendingCloudSync(true)
                } else {
                    localRepository.setPendingCloudSync(true)
                }
            }
            _toastMessage.value = if (state.language == AppLanguage.MS) {
                "Odometer dikemaskini ke ${Formatters.formatKm(newOdometer)}"
            } else {
                "Odometer updated to ${Formatters.formatKm(newOdometer)}"
            }
        }
    }

    fun updateComplianceDates(
        vehicleId: String,
        roadTaxExpiryIso: String,
        insuranceExpiryIso: String
    ) {
        viewModelScope.launch {
            val state = uiState.value
            localRepository.updateComplianceDates(vehicleId, roadTaxExpiryIso, insuranceExpiryIso)
            if (state.currentUser != null) {
                if (networkMonitor.isCurrentlyOnline()) {
                    val res = cloudRepository.updateComplianceDates(
                        vehicleId,
                        roadTaxExpiryIso,
                        insuranceExpiryIso
                    )
                    if (res.isFailure) localRepository.setPendingCloudSync(true)
                } else {
                    localRepository.setPendingCloudSync(true)
                }
            }
            _toastMessage.value = if (state.language == AppLanguage.MS) {
                "Peringatan Cukai Jalan & Insurans disimpan."
            } else {
                "Road Tax & Insurance reminders updated."
            }
        }
    }

    fun addVehicle(
        specId: String,
        plate: String,
        year: Int,
        odometer: Int,
        roadTaxExpiryIso: String = "",
        insuranceExpiryIso: String = ""
    ) {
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
            aircondIntervalKm = 10000,
            roadTaxExpiryIso = roadTaxExpiryIso.trim(),
            insuranceExpiryIso = insuranceExpiryIso.trim()
        )
        viewModelScope.launch {
            localRepository.addVehicle(newVeh)
            refreshStorageStats()
            var syncedCloud = false
            if (state.currentUser != null) {
                if (networkMonitor.isCurrentlyOnline()) {
                    val res = cloudRepository.addVehicle(newVeh)
                    if (res.isSuccess) syncedCloud = true
                    else localRepository.setPendingCloudSync(true)
                } else {
                    localRepository.setPendingCloudSync(true)
                }
            }
            _toastMessage.value = when {
                syncedCloud -> if (state.language == AppLanguage.MS) {
                    "${newVeh.plate} ditambah & disimpan ke awan"
                } else {
                    "Added ${newVeh.plate} & saved to cloud"
                }
                state.currentUser != null -> if (state.language == AppLanguage.MS) {
                    "${newVeh.plate} disimpan di peranti (akan segerak ke awan bila online)"
                } else {
                    "Added ${newVeh.plate} locally (will sync to cloud when online)"
                }
                else -> if (state.language == AppLanguage.MS) {
                    "${newVeh.plate} ditambah ke Garaj Saya"
                } else {
                    "Added ${newVeh.plate} to My Garage"
                }
            }
        }
    }

    fun removeVehicle(vehicleId: String) {
        viewModelScope.launch {
            val state = uiState.value
            val target = state.vehicles.firstOrNull { it.id == vehicleId } ?: return@launch
            localRepository.removeVehicle(vehicleId)
            refreshStorageStats()

            var syncedCloud = false
            if (state.currentUser != null) {
                localRepository.addPendingDeletedVehicleId(vehicleId)
                if (networkMonitor.isCurrentlyOnline()) {
                    val res = cloudRepository.deleteVehicle(vehicleId)
                    if (res.isSuccess) {
                        localRepository.removePendingDeletedVehicleId(vehicleId)
                        syncedCloud = true
                    } else {
                        localRepository.setPendingCloudSync(true)
                    }
                } else {
                    localRepository.setPendingCloudSync(true)
                }
            }

            _toastMessage.value = when {
                syncedCloud -> if (state.language == AppLanguage.MS) {
                    "${target.plate} dibuang dari garaj & awan"
                } else {
                    "Removed ${target.plate} from garage & cloud"
                }
                state.currentUser != null -> if (state.language == AppLanguage.MS) {
                    "${target.plate} dibuang di peranti (akan segerak ke awan bila online)"
                } else {
                    "Removed ${target.plate} locally (will sync to cloud when online)"
                }
                else -> if (state.language == AppLanguage.MS) {
                    "${target.plate} dibuang dari Garaj Saya"
                } else {
                    "Removed ${target.plate} from My Garage"
                }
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
        receiptPath: String?,
        newRoadTaxExpiryIso: String? = null,
        newInsuranceExpiryIso: String? = null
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
            val updatedVehicle = localRepository.addServiceLog(
                log = log,
                newRoadTaxExpiryIso = newRoadTaxExpiryIso,
                newInsuranceExpiryIso = newInsuranceExpiryIso
            )
            refreshStorageStats()
            var syncedCloud = false
            if (state.currentUser != null) {
                if (networkMonitor.isCurrentlyOnline()) {
                    val res = cloudRepository.addServiceLog(log, updatedVehicle)
                    if (res.isSuccess) syncedCloud = true
                    else localRepository.setPendingCloudSync(true)
                } else {
                    localRepository.setPendingCloudSync(true)
                }
            }
            _toastMessage.value = when {
                syncedCloud -> if (state.language == AppLanguage.MS) {
                    "Rekod disimpan & disegerakkan ke awan!"
                } else {
                    "Saved & synced to cloud!"
                }
                state.currentUser != null -> if (state.language == AppLanguage.MS) {
                    "Rekod disimpan di peranti (menunggu internet untuk segerak awan)."
                } else {
                    "Saved locally (waiting for internet to sync to cloud)."
                }
                else -> if (state.language == AppLanguage.MS) {
                    "Servis disimpan! Garis masa & odometer dikemaskini."
                } else {
                    "Service saved! Garage timeline & odometer updated."
                }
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
            if (state.currentUser != null && networkMonitor.isCurrentlyOnline()) {
                cloudRepository.updatePlanTier("free")
            }
            val localSnapshot = localRepository.getLocalSnapshot()
            if (localSnapshot.first.isNotEmpty()) {
                localRepository.setActiveVehicleId(localSnapshot.first.first().id)
            }
            _toastMessage.value = if (state.language == AppLanguage.MS) {
                "Ditukar ke Pelan Percuma."
            } else {
                "Switched to Free Tier."
            }
        }
    }

    fun dismissProCheckout() {
        _showProCheckout.value = false
    }

    suspend fun completeDummyProPurchase(referenceId: String) {
        activateProInternal(referenceId)
    }

    private suspend fun activateProInternal(referenceId: String? = null) {
        val user = uiState.value.currentUser
        val refSuffix = if (!referenceId.isNullOrBlank()) " ($referenceId)" else ""
        localRepository.setProMode(true)
        if (user == null) {
            localRepository.setGuestMode(true)
            _toastMessage.value = if (isMs()) {
                "TulusCar Pro aktif dalam Mod Tetamu$refSuffix (Storan Peranti)."
            } else {
                "TulusCar Pro active in Guest Mode$refSuffix (Local Storage)."
            }
            return
        }
        if (networkMonitor.isCurrentlyOnline()) {
            cloudRepository.ensureUserProfile(user, localIsPro = true)
            syncUserWithFirebase(user, showSuccessToast = false)
            _toastMessage.value = if (isMs()) {
                "TulusCar Pro aktif$refSuffix & disegerakkan ke awan!"
            } else {
                "TulusCar Pro active$refSuffix & synced to cloud!"
            }
        } else {
            localRepository.setPendingCloudSync(true)
            _toastMessage.value = if (isMs()) {
                "TulusCar Pro aktif$refSuffix (akan segerak ke awan bila online)."
            } else {
                "TulusCar Pro active$refSuffix (will sync to cloud when online)."
            }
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
            localRepository.resetDemoData()
            refreshStorageStats()
            if (state.currentUser != null && networkMonitor.isCurrentlyOnline()) {
                val res = cloudRepository.resetCloudDemoData(emptyList(), emptyList())
                if (res.isFailure) {
                    _toastMessage.value = "Cloud clear failed: ${res.exceptionOrNull()?.message}"
                    return@launch
                }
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
        val state = uiState.value
        return if (state.currentUser != null && networkMonitor.isCurrentlyOnline()) {
            runCatching { cloudRepository.buildCloudJsonBackup() }
                .getOrElse { localRepository.buildJsonBackup() }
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

        // 1. Road Tax Expiry Reminder
        Formatters.getExpiryDateStatus(vehicle.roadTaxExpiryIso)?.let { rtStatus ->
            when {
                rtStatus.isExpired -> badges.add(
                    HealthBadge(
                        UrgencyLevel.RED,
                        strings.statusOverdue,
                        strings.roadTaxExpiredDetail(
                            kotlin.math.abs(rtStatus.daysRemaining),
                            rtStatus.expiryFormatted
                        )
                    )
                )
                rtStatus.isExpiringSoon -> badges.add(
                    HealthBadge(
                        UrgencyLevel.AMBER,
                        strings.statusDueSoon,
                        strings.roadTaxExpiringSoonDetail(
                            rtStatus.daysRemaining,
                            rtStatus.expiryFormatted
                        )
                    )
                )
                else -> badges.add(
                    HealthBadge(
                        UrgencyLevel.GREEN,
                        strings.statusUpToDate,
                        strings.roadTaxActiveDetail(
                            rtStatus.daysRemaining,
                            rtStatus.expiryFormatted
                        )
                    )
                )
            }
        }

        // 2. Vehicle Insurance Expiry Reminder
        Formatters.getExpiryDateStatus(vehicle.insuranceExpiryIso)?.let { insStatus ->
            when {
                insStatus.isExpired -> badges.add(
                    HealthBadge(
                        UrgencyLevel.RED,
                        strings.statusOverdue,
                        strings.insuranceExpiredDetail(
                            kotlin.math.abs(insStatus.daysRemaining),
                            insStatus.expiryFormatted
                        )
                    )
                )
                insStatus.isExpiringSoon -> badges.add(
                    HealthBadge(
                        UrgencyLevel.AMBER,
                        strings.statusDueSoon,
                        strings.insuranceExpiringSoonDetail(
                            insStatus.daysRemaining,
                            insStatus.expiryFormatted
                        )
                    )
                )
                else -> badges.add(
                    HealthBadge(
                        UrgencyLevel.GREEN,
                        strings.statusUpToDate,
                        strings.insuranceActiveDetail(
                            insStatus.daysRemaining,
                            insStatus.expiryFormatted
                        )
                    )
                )
            }
        }

        // 3. Engine Oil & Filter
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

        // 4. Battery Warranty status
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

        // 5. Aircond Cabin Filter / Alignment check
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

        return badges.sortedBy { it.level.ordinal }
    }
}
