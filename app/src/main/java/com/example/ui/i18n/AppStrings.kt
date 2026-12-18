package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.local.AppLanguage

interface TulusStrings {
    // App & Nav
    val appName: String
    val tagline: String
    val tabGarage: String
    val tabSpecs: String
    val tabLog: String
    val tabExpenses: String
    val tabPro: String

    // Auth / Welcome & Custom Account Dialog
    val authSubtitle: String
    val authCloudNote: String
    val createAccountLabel: String
    val signInAccountLabel: String
    val usernameLabel: String
    val usernameHint: String
    val emailLabel: String
    val gmailAssuranceTitle: String
    val gmailAssuranceBody: String
    val passwordLabel: String
    val signInPasswordLabel: String
    val forgotPasswordLabel: String
    val creatingAccountLabel: String
    val signingIn: String
    val continueAsGuest: String
    val freeLocalBullet: String
    val proCloudBullet: String
    val cloudRecommendationTitle: String
    val cloudRecommendationBody: String
    val cloudRecommendationCta: String
    val noGoogleNeededNote: String
    val internetOnlineCloudSynced: String
    val internetOfflineSavedLocally: String
    val syncNowLabel: String
    val languageLabel: String
    val themeLabel: String
    val themeSystem: String
    val themeLight: String
    val themeDark: String

    // Garage Screen
    val myGarageProHeader: (Int) -> String
    val myGarageFreeHeader: (Int) -> String
    val addCar: String
    val emptyGarageTitle: String
    val emptyGarageSubtitle: String
    val emptyGarageAddFirstCar: String
    val emptyGarageBrowseSpecs: String
    val oemSpecs: String
    val currentOdometer: String
    val updateKm: String
    val nextOilLabel: String
    val leftLabel: String
    val overdueLabel: String
    val vehicleHealthStatus: String
    val recentMaintenanceTimeline: String
    val logService: String
    val noMaintenanceLogged: (String) -> String
    val addFirstServiceRecord: String
    val receiptLabel: String
    val updateOdometerTitle: (String) -> String
    val newMileageKm: String
    val saveAndRecalculate: String
    val cancel: String
    val confirm: String
    val addVehicleTitle: String
    val malaysianCarModel: String
    val plateNo: String
    val plateRequiredError: String
    val yearLabel: String
    val currentOdometerKm: String
    val addVehicleButton: String
    val roadTaxExpiryLabel: String
    val insuranceExpiryLabel: String
    val roadTaxAndInsuranceTitle: String
    val setExpiryReminder: String
    val editReminders: String
    val notSetLabel: String
    val expiresInDaysShort: (Int) -> String
    val expiredDaysAgoShort: (Int) -> String
    val clearDateLabel: String
    val saveReminders: String
    val carDetailsBadge: String
    val vehicleDetailsTitle: String
    val loggedServicesSummary: String
    val servicesCountAmount: (Int, String) -> String
    val removeCarFromGarage: String
    val removeCarConfirmTitle: (String) -> String
    val removeCarConfirmBody: (String, String, Int) -> String
    val removeCarConfirmAction: String

    // Health Badges
    val statusOverdue: String
    val statusDueSoon: String
    val statusUpToDate: String
    val statusWarrantyExpired: String
    val statusWarrantyActive: String
    val oilOverdueDetail: (String) -> String
    val oilDueSoonDetail: (String, String) -> String
    val oilUpToDateDetail: (String, String) -> String
    val roadTaxExpiredDetail: (Int, String) -> String
    val roadTaxExpiringSoonDetail: (Int, String) -> String
    val roadTaxActiveDetail: (Int, String) -> String
    val insuranceExpiredDetail: (Int, String) -> String
    val insuranceExpiringSoonDetail: (Int, String) -> String
    val insuranceActiveDetail: (Int, String) -> String
    val batteryExpiredDetail: (Int) -> String
    val batteryExpiringSoonDetail: (Int) -> String
    val batteryActiveDetail: (Int) -> String
    val aircondOverdueDetail: (String) -> String
    val aircondDueSoonDetail: (String) -> String

    // Specs & Shop Screen
    val workshopQuoteChecker: String
    val oemSpecGuideTitle: String
    val oemVerified: String
    val databaseCoverageBadge: (Int, Int) -> String
    val carBrandLabel: String
    val allBrandsLabel: String
    val searchSpecsPlaceholder: String
    val noMatchingModels: String
    val officialSourcesTitle: String
    val compareQuoteTitle: String
    val compareQuoteSubtitle: String
    val componentLabel: String
    val quoteRmLabel: String
    val officialStoreBenchmark: String
    val diffVsOnlineAvg: String
    val highMarkupAdvisory: (String) -> String
    val moderateMarkupAdvisory: String
    val fairPriceAdvisory: String
    val oemSpecsSectionHeader: String
    val estOnline: String
    val verifiedOfficialStore: String
    val buyAuthenticSpec: String

    // Logbook Screen
    val digitalMaintenanceVault: String
    val logServiceReceiptWarranty: String
    val logStorageCloudNotice: String
    val logStorageLocalProNotice: String
    val logStorageLocalNotice: String
    val selectVehicle: String
    val serviceCategory: String
    val serviceProviderType: String
    val workshopStoreNameOptional: String
    val workshopStorePlaceholder: String
    val serviceDate: String
    val totalCostRm: String
    val currentMileageKm: String
    val nextDueKm: String
    val receiptPhotoLabel: String
    val takePhoto: String
    val gallery: String
    val saving: String
    val trackPartsWarranty: String
    val warrantyHint: String
    val warrantyPreview: String
    val monthsShort: String
    val expiredLabel: String
    val daysLeftValidUntil: (Int, String) -> String
    val notesPartNumbers: String
    val notesPlaceholder: String
    val saveToDigitalLogbook: String

    val logEmptyGarageTitle: String
    val logEmptyGarageSubtitle: String
    val goToGarageAddCar: String

    // Expenses & Dossier Screen
    val ownershipAnalytics: String
    val expensesResaleValue: String
    val expensesEmptyTitle: String
    val expensesEmptySubtitle: String
    val allGarageVehicles: String
    val thisMonth: String
    val yearToDate: String
    val costPerKm: String
    val spendBreakdownByCategory: String
    val totalLabel: String
    val recordsLabel: String
    val tulusProResaleTool: String
    val boostResaleTitle: String
    val boostResaleSubtitle: String
    val generateResaleCertificate: String
    val resaleCertificateTitle: (String) -> String
    val printSavePdf: String
    val vehicleHealthServiceDossier: String
    val verifiedLogbook: String
    val generatedLabel: String
    val vehicleModelLabel: String
    val plateYearLabel: String
    val verifiedOdometerLabel: String
    val loggedInvestmentLabel: String
    val oemSpecBaseline: String
    val verifiedMileageProgression: String
    val currentLabel: String
    val itemizedServiceLedger: String
    val attachedOfficialReceipts: String

    // Pro & Account Screen
    val accountAndStorageSection: String
    val guestUserLabel: String
    val guestProUserLabel: String
    val signedInTulusAccount: String
    val guestModeDesc: String
    val activeStorageMode: String
    val storageCloudFirestore: String
    val storageCloudOfflineQueued: String
    val storageLocalProDevice: String
    val storageLocalDevice: String
    val signOut: String
    val switchAccountOrLogin: String
    val appearanceAndLanguage: String
    val planControlTitle: String
    val planControlSubtitle: String
    val proGuestDummyPaymentNotice: String
    val activePlanStatus: String
    val proActiveBadge: String
    val proLocalActiveBadge: String
    val freeActiveBadge: String
    val monthly: String
    val yearly: String
    val save28: String
    val freeTierTitle: String
    val currentBadge: String
    val activeBadge: String
    val perMonth: String
    val perYear: String
    val freeTierDesc: String
    val freeTierFeatures: List<String>
    val proTierTitle: String
    val proTierYearlySub: String
    val proTierMonthlySub: String
    val proTierFeatures: List<String>
    val switchBackToFree: String
    val activateProPlan: String
    val vaultAndBackupTitle: String
    val localDeviceStorageUsed: String
    val cloudSyncStatusLabel: String
    val cloudSyncReady: String
    val offlineReady: String
    val backupJson: String
    val resetDemoData: String
    val resetConfirmTitle: String
    val resetConfirmBody: String
    val resetDemoConfirm: String

    // Upgrade Prompt Dialog
    val unlockProTitle: String
    val viewProPlans: String
    val stayOnFree: String

    // Dummy Payment Checkout
    val checkoutTitle: String
    val checkoutSandboxBadge: String
    val checkoutSandboxNotice: String
    val checkoutBillingAccount: String
    val checkoutSelectMethod: String
    val checkoutMethodFpx: String
    val checkoutMethodFpxSub: String
    val checkoutMethodTng: String
    val checkoutMethodTngSub: String
    val checkoutMethodDuitNow: String
    val checkoutMethodDuitNowSub: String
    val checkoutMethodCard: String
    val checkoutMethodCardSub: String
    val checkoutPayButton: (String) -> String
    val checkoutProcessing: (String) -> String
    val checkoutSuccessTitle: String
    val checkoutSuccessSub: String
    val checkoutSuccessLocalSub: String
    val checkoutRefLabel: String
    val checkoutAmountPaidLabel: String
    val checkoutMethodUsedLabel: String
    val checkoutStatusPaidDemo: String
    val checkoutDoneButton: String

    fun categoryLabel(raw: String): String = when (raw) {
        "Engine Oil & Filter" -> if (appLanguage == AppLanguage.MS) "Minyak Enjin & Penapis" else raw
        "Battery" -> if (appLanguage == AppLanguage.MS) "Bateri" else raw
        "Tyres & Alignment" -> if (appLanguage == AppLanguage.MS) "Tayar & Penjajaran" else raw
        "Belting / Wear & Tear" -> if (appLanguage == AppLanguage.MS) "Tali Sawat / Haus" else raw
        "Brake Pads" -> if (appLanguage == AppLanguage.MS) "Pad Brek" else raw
        "Road Tax & Insurance" -> if (appLanguage == AppLanguage.MS) "Cukai Jalan & Insurans" else raw
        else -> raw
    }

    fun providerTypeLabel(raw: String): String = when (raw) {
        "Independent Workshop" -> if (appLanguage == AppLanguage.MS) "Bengkel Bebas" else raw
        "Authorized Service Centre" -> if (appLanguage == AppLanguage.MS) "Pusat Servis Sah" else raw
        "DIY / Online Purchase" -> if (appLanguage == AppLanguage.MS) "DIY / Beli Dalam Talian" else raw
        else -> raw
    }

    fun expenseBucketLabel(raw: String): String = when (raw) {
        "Servicing" -> if (appLanguage == AppLanguage.MS) "Servis" else raw
        "Parts" -> if (appLanguage == AppLanguage.MS) "Alat Ganti" else raw
        "Tyres & Battery" -> if (appLanguage == AppLanguage.MS) "Tayar & Bateri" else raw
        "Tax & Insurance" -> if (appLanguage == AppLanguage.MS) "Cukai & Insurans" else raw
        else -> raw
    }

    val appLanguage: AppLanguage
        get() = if (tabGarage == "Garaj") AppLanguage.MS else AppLanguage.EN
}

object EnStrings : TulusStrings {
    override val appName = "TulusCar"
    override val tagline = "Telus. Adil. Tentu."
    override val tabGarage = "Garage"
    override val tabSpecs = "Specs & Shop"
    override val tabLog = "+ Log"
    override val tabExpenses = "Expenses"
    override val tabPro = "Pro / Account"

    override val authSubtitle = "Malaysian car logbook, OEM spec guide & verified parts companion."
    override val authCloudNote = "Guest mode works offline on this device. To save and back up your data in the cloud when connected to the internet, create your own TulusCar account (no Google account needed)."
    override val createAccountLabel = "Create TulusCar Account"
    override val signInAccountLabel = "Sign In"
    override val usernameLabel = "Username"
    override val usernameHint = "Letters, numbers, '.', '_' or '-' (e.g. ahmad_myvi) — used to sign in"
    override val emailLabel = "Email / Gmail"
    override val gmailAssuranceTitle = "Why do we ask for your Gmail / Email?"
    override val gmailAssuranceBody = "Your Gmail is used solely for cloud backup recovery and password reset if you forget your login. We NEVER access your Google account, send spam, or share your email with anyone."
    override val passwordLabel = "Password (min. 6 characters)"
    override val signInPasswordLabel = "Password"
    override val forgotPasswordLabel = "Forgot Password?"
    override val creatingAccountLabel = "Creating account..."
    override val signingIn = "Signing in..."
    override val continueAsGuest = "Continue as Guest (Device Storage)"
    override val freeLocalBullet = "Guest Mode: Stored locally on this device only"
    override val proCloudBullet = "TulusCar Account (No Google Needed): Auto-saved to cloud when online"
    override val cloudRecommendationTitle = "Recommendation: Back Up Your Data to Cloud"
    override val cloudRecommendationBody = "Your records are currently saved only on this device. To keep your vehicles, service history, and road tax reminders safely stored in the cloud when connected to the internet, create your own TulusCar account — no Google account required."
    override val cloudRecommendationCta = "Create Account / Sign In"
    override val noGoogleNeededNote = "No Google account needed — create your TulusCar username & password directly."
    override val internetOnlineCloudSynced = "Internet Connected — Synced to Cloud"
    override val internetOfflineSavedLocally = "Offline — Saved locally, auto-syncs when online"
    override val syncNowLabel = "Sync Now"
    override val languageLabel = "Language"
    override val themeLabel = "Theme"
    override val themeSystem = "System"
    override val themeLight = "Light"
    override val themeDark = "Dark"

    override val myGarageProHeader: (Int) -> String = { count -> "MY GARAGE ($count/10 PRO)" }
    override val myGarageFreeHeader: (Int) -> String = { count -> "MY GARAGE ($count/1 FREE TIER)" }
    override val addCar = "Add Car"
    override val emptyGarageTitle = "Your Garage is Empty"
    override val emptyGarageSubtitle = "No vehicles are pre-filled. Choose your car model, plate number, and current odometer to start tracking maintenance and OEM specs."
    override val emptyGarageAddFirstCar = "+ Add Your First Car"
    override val emptyGarageBrowseSpecs = "Browse OEM Spec Guide"
    override val oemSpecs = "OEM Specs"
    override val currentOdometer = "CURRENT ODOMETER"
    override val updateKm = "Update km"
    override val nextOilLabel = "Next Oil"
    override val leftLabel = "left"
    override val overdueLabel = "overdue"
    override val vehicleHealthStatus = "VEHICLE HEALTH & EXPIRY ALERTS"
    override val recentMaintenanceTimeline = "Recent Maintenance Timeline"
    override val logService = "Log Service"
    override val noMaintenanceLogged: (String) -> String = { plate -> "No maintenance records logged yet for $plate." }
    override val addFirstServiceRecord = "+ Add First Service Record"
    override val receiptLabel = "Receipt"
    override val updateOdometerTitle: (String) -> String = { plate -> "Update Odometer ($plate)" }
    override val newMileageKm = "New Mileage (km)"
    override val saveAndRecalculate = "Save & Recalculate"
    override val cancel = "Cancel"
    override val confirm = "Confirm"
    override val addVehicleTitle = "Add Vehicle to Garage"
    override val malaysianCarModel = "Malaysian Car Model"
    override val plateNo = "Plate No."
    override val plateRequiredError = "Please enter your car plate number"
    override val yearLabel = "Year"
    override val currentOdometerKm = "Current Odometer (km)"
    override val addVehicleButton = "Add Vehicle"
    override val roadTaxExpiryLabel = "Road Tax Expiry"
    override val insuranceExpiryLabel = "Insurance Expiry"
    override val roadTaxAndInsuranceTitle = "Road Tax & Insurance Reminders"
    override val setExpiryReminder = "Set expiry date"
    override val editReminders = "Edit"
    override val notSetLabel = "Not set"
    override val expiresInDaysShort: (Int) -> String = { days -> "${days}d left" }
    override val expiredDaysAgoShort: (Int) -> String = { days -> "Expired ${days}d" }
    override val clearDateLabel = "Clear"
    override val saveReminders = "Save Reminders"
    override val carDetailsBadge = "Details"
    override val vehicleDetailsTitle = "Vehicle Details"
    override val loggedServicesSummary = "Logged Services"
    override val servicesCountAmount: (Int, String) -> String = { count, total -> "$count record(s) • $total" }
    override val removeCarFromGarage = "Remove Car from Garage"
    override val removeCarConfirmTitle: (String) -> String = { plate -> "Remove $plate?" }
    override val removeCarConfirmBody: (String, String, Int) -> String = { model, plate, logCount ->
        if (logCount > 0) {
            "This will permanently remove $model ($plate), along with $logCount service record(s) and receipt photos from your garage."
        } else {
            "This will remove $model ($plate) from your garage."
        }
    }
    override val removeCarConfirmAction = "Remove Car"

    override val statusOverdue = "Expired / Due"
    override val statusDueSoon = "Due Soon"
    override val statusUpToDate = "Up to Date"
    override val statusWarrantyExpired = "Warranty Expired"
    override val statusWarrantyActive = "Warranty Active"
    override val oilOverdueDetail: (String) -> String = { km -> "Engine Oil & Filter overdue by $km!" }
    override val oilDueSoonDetail: (String, String) -> String = { km, date -> "Engine Oil & Filter due in $km ($date)" }
    override val oilUpToDateDetail: (String, String) -> String = { km, date -> "Engine Oil & Filter • Next due: $km or $date" }
    override val roadTaxExpiredDetail: (Int, String) -> String = { days, date -> "Road Tax expired $days days ago ($date)! Renew immediately." }
    override val roadTaxExpiringSoonDetail: (Int, String) -> String = { days, date -> "Road Tax expiring in $days days ($date)!" }
    override val roadTaxActiveDetail: (Int, String) -> String = { days, date -> "Road Tax active ($days days left • $date)" }
    override val insuranceExpiredDetail: (Int, String) -> String = { days, date -> "Vehicle Insurance expired $days days ago ($date)! Renew now." }
    override val insuranceExpiringSoonDetail: (Int, String) -> String = { days, date -> "Vehicle Insurance expiring in $days days ($date)!" }
    override val insuranceActiveDetail: (Int, String) -> String = { days, date -> "Vehicle Insurance active ($days days left • $date)" }
    override val batteryExpiredDetail: (Int) -> String = { days -> "Battery Warranty expired $days days ago" }
    override val batteryExpiringSoonDetail: (Int) -> String = { days -> "Battery Warranty Expiring in $days days" }
    override val batteryActiveDetail: (Int) -> String = { days -> "Battery protected ($days days remaining)" }
    override val aircondOverdueDetail: (String) -> String = { km -> "Aircond Cabin Filter / Alignment check ($km past interval)" }
    override val aircondDueSoonDetail: (String) -> String = { km -> "Aircond / Alignment check due in $km" }

    override val workshopQuoteChecker = "WORKSHOP QUOTE CHECKER"
    override val oemSpecGuideTitle = "Malaysian OEM Spec & Parts Guide"
    override val oemVerified = "OEM Verified"
    override val databaseCoverageBadge: (Int, Int) -> String = { brands, models -> "$brands Brands · $models Models (1985–2026)" }
    override val carBrandLabel = "Car Brand"
    override val allBrandsLabel = "All Brands"
    override val searchSpecsPlaceholder = "Search model, engine, or part no. (e.g. Vios, 2NR-VE, 90915)"
    override val noMatchingModels = "No vehicles match your search. Try another brand or part number."
    override val officialSourcesTitle = "OEM Reference Sources"
    override val compareQuoteTitle = "Compare Workshop Quote vs. Official Online Price"
    override val compareQuoteSubtitle = "Verify mechanic quotes on the spot before approving work."
    override val componentLabel = "Component"
    override val quoteRmLabel = "Quote (RM)"
    override val officialStoreBenchmark = "Official Store Benchmark:"
    override val diffVsOnlineAvg = "Difference vs. Online Avg:"
    override val highMarkupAdvisory: (String) -> String = { estSavings -> "High markup detected! Even factoring RM 20–35 workshop labour, buying from an Official Store below could save you ~$estSavings." }
    override val moderateMarkupAdvisory = "Slightly above online price. Confirm if labour & disposal fees are included."
    override val fairPriceAdvisory = "Fair Malaysian workshop price (includes standard labour/convenience)."
    override val oemSpecsSectionHeader = "OEM SPECIFICATIONS & VERIFIED PARTS LINKS"
    override val estOnline = "Est. Online"
    override val verifiedOfficialStore = "Verified Official Store"
    override val buyAuthenticSpec = "Buy Authentic Spec"

    override val digitalMaintenanceVault = "DIGITAL MAINTENANCE VAULT"
    override val logServiceReceiptWarranty = "Log Service, Receipt & Warranty"
    override val logStorageCloudNotice = "Synced to your TulusCar Pro cloud garage."
    override val logStorageLocalProNotice = "TulusCar Pro Testing Mode — saved locally on device."
    override val logStorageLocalNotice = "Guest / Free Tier stores records locally on your device."
    override val selectVehicle = "Select Vehicle"
    override val serviceCategory = "Service Category"
    override val serviceProviderType = "Service Provider Type"
    override val workshopStoreNameOptional = "Workshop / Official Store Name (Optional)"
    override val workshopStorePlaceholder = "e.g. Bengkel Maju / Shopee Mall Official"
    override val serviceDate = "Service Date"
    override val totalCostRm = "Total Cost (RM)"
    override val currentMileageKm = "Current Mileage (km)"
    override val nextDueKm = "Next Due (km)"
    override val receiptPhotoLabel = "Receipt Photo (Camera / Photo Picker)"
    override val takePhoto = "Take Photo"
    override val gallery = "Gallery"
    override val saving = "Saving..."
    override val trackPartsWarranty = "Track Parts Warranty"
    override val warrantyHint = "Ideal for batteries, tyres & absorbers"
    override val warrantyPreview = "Warranty Preview:"
    override val monthsShort = "Mo"
    override val expiredLabel = "Expired"
    override val daysLeftValidUntil: (Int, String) -> String = { days, date -> "$days days left — Valid until $date" }
    override val notesPartNumbers = "Notes / Part Numbers Used"
    override val notesPlaceholder = "e.g. 0W-20 FS + OEM Oil Filter 15601-P2A12"
    override val saveToDigitalLogbook = "Save to Digital Logbook"
    override val logEmptyGarageTitle = "Add a Car in My Garage First"
    override val logEmptyGarageSubtitle = "Your garage has no vehicles yet. Add your car first so services, receipts, and warranties are tied to it."
    override val goToGarageAddCar = "Go to Garage & Add Car"

    override val ownershipAnalytics = "OWNERSHIP ANALYTICS"
    override val expensesResaleValue = "Expenses & Resale Value"
    override val expensesEmptyTitle = "No Vehicles Added Yet"
    override val expensesEmptySubtitle = "Add your car in My Garage and log your first service to view RM spend analytics and generate a PDF Resale Dossier."
    override val allGarageVehicles = "All Garage Vehicles"
    override val thisMonth = "THIS MONTH"
    override val yearToDate = "YEAR-TO-DATE"
    override val costPerKm = "COST / KM"
    override val spendBreakdownByCategory = "Spend Breakdown by Category"
    override val totalLabel = "Total"
    override val recordsLabel = "RECORDS"
    override val tulusProResaleTool = "TULUSCAR PRO RESALE TOOL"
    override val boostResaleTitle = "Boost Your Used Car Value with Verified Service Proof"
    override val boostResaleSubtitle = "Export an official A4 dossier showing verified mileage progression, workshop receipts, and warranty records for Mudah / Carro / Carsome buyers."
    override val generateResaleCertificate = "Generate Verified Resale Service Certificate (PDF)"
    override val resaleCertificateTitle: (String) -> String = { plate -> "Resale Certificate ($plate)" }
    override val printSavePdf = "Print / Save PDF"
    override val vehicleHealthServiceDossier = "VEHICLE HEALTH & SERVICE DOSSIER"
    override val verifiedLogbook = "VERIFIED LOGBOOK"
    override val generatedLabel = "Generated"
    override val vehicleModelLabel = "VEHICLE MODEL"
    override val plateYearLabel = "PLATE / YEAR"
    override val verifiedOdometerLabel = "VERIFIED ODOMETER"
    override val loggedInvestmentLabel = "LOGGED INVESTMENT"
    override val oemSpecBaseline = "OEM Spec Baseline"
    override val verifiedMileageProgression = "VERIFIED MILEAGE PROGRESSION"
    override val currentLabel = "Current"
    override val itemizedServiceLedger = "ITEMIZED SERVICE & MAINTENANCE LEDGER"
    override val attachedOfficialReceipts = "ATTACHED OFFICIAL RECEIPTS"

    override val accountAndStorageSection = "ACCOUNT & CLOUD STORAGE"
    override val guestUserLabel = "Guest Mode (Local Storage Only)"
    override val guestProUserLabel = "Guest Pro Mode (Local Testing)"
    override val signedInTulusAccount = "TulusCar Cloud Account"
    override val guestModeDesc = "Recommendation: To save & back up your data in the cloud when connected to the internet, create your own TulusCar account (no Google account required)."
    override val activeStorageMode = "Active Storage:"
    override val storageCloudFirestore = "Cloud Storage (Online)"
    override val storageCloudOfflineQueued = "Local Cache (Sync on Internet)"
    override val storageLocalProDevice = "Local Device (Pro Testing)"
    override val storageLocalDevice = "Local Device (Guest Mode)"
    override val signOut = "Sign Out (Return to Guest)"
    override val switchAccountOrLogin = "Create Account / Sign In (No Google Needed)"
    override val appearanceAndLanguage = "LANGUAGE & APPEARANCE"
    override val planControlTitle = "Switch Mode: Free vs. Pro Plan"
    override val planControlSubtitle = "Create an account for cloud backup, or toggle Pro to unlock 10 vehicles & PDF Resale Dossier."
    override val proGuestDummyPaymentNotice = "Guest Mode Notice: Accessing Pro Mode uses a dummy payment only — no real payment or charge is required."
    override val activePlanStatus = "Active Plan Status:"
    override val proActiveBadge = "TulusCar Pro (Cloud)"
    override val proLocalActiveBadge = "TulusCar Pro (Guest Test)"
    override val freeActiveBadge = "Free Tier"
    override val monthly = "Monthly"
    override val yearly = "Yearly"
    override val save28 = "Save 28%"
    override val freeTierTitle = "Free Tier"
    override val currentBadge = "Current"
    override val activeBadge = "Active"
    override val perMonth = " / month"
    override val perYear = " / year"
    override val freeTierDesc = "Use offline as Guest, or create your own TulusCar account to save in the cloud when online."
    override val freeTierFeatures = listOf(
        "1 Vehicle in Garage",
        "Optional TulusCar Account (No Google Account Needed)",
        "Auto-Saves to Cloud When Online",
        "Full Malaysian Car Spec Guide & Road Tax Reminders"
    )
    override val proTierTitle = "TulusCar Pro"
    override val proTierYearlySub = "RM 4.99/mo equivalent — Save 28% vs monthly."
    override val proTierMonthlySub = "Or RM 59.90 / year (Save 28%)."
    override val proTierFeatures = listOf(
        "Up to 10 Household Vehicles",
        "Cloud Backup Sync When Online (With Account)",
        "Road Tax, Insurance & Warranty Expiry Alerts",
        "Unlimited Receipt Photo Vault",
        "One-Tap PDF Resale Service Dossier"
    )
    override val switchBackToFree = "Switch Back to Free Tier"
    override val activateProPlan = "Activate Pro Plan (Dummy Payment)"
    override val vaultAndBackupTitle = "DATA VAULT & BACKUP"
    override val localDeviceStorageUsed = "Local Device Storage Used"
    override val cloudSyncStatusLabel = "Cloud Sync Status"
    override val cloudSyncReady = "Cloud Synced (Online)"
    override val offlineReady = "Saved Locally (Offline Safe)"
    override val backupJson = "Backup JSON"
    override val resetDemoData = "Clear Garage Data"
    override val resetConfirmTitle = "Clear All Garage Data?"
    override val resetConfirmBody = "This removes all vehicles, service logs, and receipt photos so the next client starts with an empty garage."
    override val resetDemoConfirm = "Clear All"

    override val unlockProTitle = "Unlock TulusCar Pro"
    override val viewProPlans = "View Pro Plans"
    override val stayOnFree = "Stay on Free"

    override val checkoutTitle = "TulusCar Pro Checkout"
    override val checkoutSandboxBadge = "DEMO / SANDBOX"
    override val checkoutSandboxNotice = "Simulated Malaysian sandbox checkout — no real money or bank account will be charged."
    override val checkoutBillingAccount = "Active Mode"
    override val checkoutSelectMethod = "Select Payment Method (Demo)"
    override val checkoutMethodFpx = "FPX Online Banking"
    override val checkoutMethodFpxSub = "Maybank2u, CIMB Clicks, Public Bank, RHB"
    override val checkoutMethodTng = "Touch 'n Go eWallet"
    override val checkoutMethodTngSub = "Instant eWallet sandbox approval"
    override val checkoutMethodDuitNow = "DuitNow QR"
    override val checkoutMethodDuitNowSub = "Any Malaysian banking app or eWallet"
    override val checkoutMethodCard = "Visa / Mastercard (Test Card)"
    override val checkoutMethodCardSub = "Debit / Credit Card •••• 4242"
    override val checkoutPayButton: (String) -> String = { amount -> "Pay $amount Now (Demo)" }
    override val checkoutProcessing: (String) -> String = { method -> "Simulating $method approval..." }
    override val checkoutSuccessTitle = "Payment Successful (Demo)!"
    override val checkoutSuccessSub = "Your TulusCar Pro Cloud Sync is now active and synced to your cloud garage."
    override val checkoutSuccessLocalSub = "TulusCar Pro is now active in Guest Testing mode (saved locally on this device)."
    override val checkoutRefLabel = "Sandbox Ref"
    override val checkoutAmountPaidLabel = "Amount"
    override val checkoutMethodUsedLabel = "Method"
    override val checkoutStatusPaidDemo = "PAID (SANDBOX)"
    override val checkoutDoneButton = "Done — Open Pro Garage"
}

object MsStrings : TulusStrings {
    override val appName = "TulusCar"
    override val tagline = "Telus. Adil. Tentu."
    override val tabGarage = "Garaj"
    override val tabSpecs = "Spek & Beli"
    override val tabLog = "+ Rekod"
    override val tabExpenses = "Belanja"
    override val tabPro = "Pro / Akaun"

    override val authSubtitle = "Buku log penyelenggaraan kereta Malaysia, panduan spek OEM & alat ganti sah."
    override val authCloudNote = "Mod Tetamu berfungsi secara luar talian pada peranti ini. Jika mahu simpan data anda di awan apabila bersambung internet, cipta akaun TulusCar anda sendiri (tanpa perlu akaun Google)."
    override val createAccountLabel = "Cipta Akaun TulusCar"
    override val signInAccountLabel = "Log Masuk"
    override val usernameLabel = "Username"
    override val usernameHint = "Huruf, nombor, '.', '_' atau '-' (cth: ahmad_myvi) — diguna untuk log masuk"
    override val emailLabel = "Emel / Gmail"
    override val gmailAssuranceTitle = "Kenapa kami perlukan Gmail / Emel anda?"
    override val gmailAssuranceBody = "Gmail anda hanya digunakan sebagai pengesahan sandaran awan dan untuk menghantar pautan tetapan semula jika anda terlupa kata laluan. Kami TIDAK meminta akses akaun Google anda, tidak menghantar spam, dan tidak berkongsi emel anda dengan mana-mana pihak."
    override val passwordLabel = "Kata Laluan (min. 6 aksara)"
    override val signInPasswordLabel = "Kata Laluan"
    override val forgotPasswordLabel = "Lupa Kata Laluan?"
    override val creatingAccountLabel = "Mencipta akaun..."
    override val signingIn = "Sedang log masuk..."
    override val continueAsGuest = "Teruskan sebagai Tetamu (Storan Peranti)"
    override val freeLocalBullet = "Mod Tetamu: Disimpan secara tempatan pada peranti sahaja"
    override val proCloudBullet = "Akaun TulusCar (Tanpa Akaun Google): Disimpan automatik ke awan bila ada internet"
    override val cloudRecommendationTitle = "Saranan: Simpan Data Anda di Awan"
    override val cloudRecommendationBody = "Rekod anda kini disimpan pada peranti ini sahaja (Mod Tetamu). Jika mahu simpan dan sandarkan rekod kenderaan, servis serta peringatan cukai jalan di awan apabila disambungkan dengan internet, sila cipta akaun TulusCar anda sendiri — tanpa menggunakan akaun Google."
    override val cloudRecommendationCta = "Buat Akaun / Log Masuk"
    override val noGoogleNeededNote = "Tidak perlu log masuk akaun Google — cipta akaun terus guna username & kata laluan anda sendiri."
    override val internetOnlineCloudSynced = "Internet Disambung — Disimpan ke Awan"
    override val internetOfflineSavedLocally = "Luar Talian — Disimpan di peranti, auto-segerak bila ada internet"
    override val syncNowLabel = "Segerak Sekarang"
    override val languageLabel = "Bahasa"
    override val themeLabel = "Tema"
    override val themeSystem = "Sistem"
    override val themeLight = "Cerah"
    override val themeDark = "Gelap"

    override val myGarageProHeader: (Int) -> String = { count -> "GARAJ SAYA ($count/10 PRO)" }
    override val myGarageFreeHeader: (Int) -> String = { count -> "GARAJ SAYA ($count/1 PERCUMA)" }
    override val addCar = "Tambah Kereta"
    override val emptyGarageTitle = "Garaj Anda Kosong"
    override val emptyGarageSubtitle = "Tiada kereta dipraisi. Pilih model kereta, nombor plat dan odometer semasa anda untuk mula merekod servis serta spek OEM."
    override val emptyGarageAddFirstCar = "+ Tambah Kereta Pertama"
    override val emptyGarageBrowseSpecs = "Lihat Panduan Spek OEM"
    override val oemSpecs = "Spek OEM"
    override val currentOdometer = "ODOMETER SEMASA"
    override val updateKm = "Kemaskini km"
    override val nextOilLabel = "Minyak Seterusnya"
    override val leftLabel = "baki"
    override val overdueLabel = "lewat"
    override val vehicleHealthStatus = "STATUS KESIHATAN & PERINGATAN TAMAT TEMPOH"
    override val recentMaintenanceTimeline = "Garis Masa Penyelenggaraan Terkini"
    override val logService = "Rekod Servis"
    override val noMaintenanceLogged: (String) -> String = { plate -> "Belum ada rekod servis untuk $plate." }
    override val addFirstServiceRecord = "+ Tambah Rekod Servis Pertama"
    override val receiptLabel = "Resit"
    override val updateOdometerTitle: (String) -> String = { plate -> "Kemaskini Odometer ($plate)" }
    override val newMileageKm = "Jarak Perbatuan Baharu (km)"
    override val saveAndRecalculate = "Simpan & Kira Semula"
    override val cancel = "Batal"
    override val confirm = "Sahkan"
    override val addVehicleTitle = "Tambah Kenderaan ke Garaj"
    override val malaysianCarModel = "Model Kereta Malaysia"
    override val plateNo = "No. Plat"
    override val plateRequiredError = "Sila masukkan nombor plat kereta anda"
    override val yearLabel = "Tahun"
    override val currentOdometerKm = "Odometer Semasa (km)"
    override val addVehicleButton = "Tambah Kenderaan"
    override val roadTaxExpiryLabel = "Tamat Tempoh Cukai Jalan"
    override val insuranceExpiryLabel = "Tamat Tempoh Insurans"
    override val roadTaxAndInsuranceTitle = "Peringatan Cukai Jalan & Insurans"
    override val setExpiryReminder = "Tetapkan tarikh tamat"
    override val editReminders = "Ubah"
    override val notSetLabel = "Belum ditetapkan"
    override val expiresInDaysShort: (Int) -> String = { days -> "Baki $days hari" }
    override val expiredDaysAgoShort: (Int) -> String = { days -> "Tamat $days hari" }
    override val clearDateLabel = "Padam"
    override val saveReminders = "Simpan Peringatan"
    override val carDetailsBadge = "Butiran"
    override val vehicleDetailsTitle = "Butiran Kenderaan"
    override val loggedServicesSummary = "Rekod Servis"
    override val servicesCountAmount: (Int, String) -> String = { count, total -> "$count rekod • $total" }
    override val removeCarFromGarage = "Buang Kereta dari Garaj"
    override val removeCarConfirmTitle: (String) -> String = { plate -> "Buang $plate?" }
    override val removeCarConfirmBody: (String, String, Int) -> String = { model, plate, logCount ->
        if (logCount > 0) {
            "Tindakan ini akan memadam $model ($plate), berserta $logCount rekod servis dan foto resit daripada garaj anda."
        } else {
            "Tindakan ini akan membuang $model ($plate) daripada garaj anda."
        }
    }
    override val removeCarConfirmAction = "Buang Kereta"

    override val statusOverdue = "Tertunggak / Tamat"
    override val statusDueSoon = "Hampir Tamat"
    override val statusUpToDate = "Terkini"
    override val statusWarrantyExpired = "Waranti Tamat"
    override val statusWarrantyActive = "Waranti Aktif"
    override val oilOverdueDetail: (String) -> String = { km -> "Minyak Enjin & Penapis tertunggak sebanyak $km!" }
    override val oilDueSoonDetail: (String, String) -> String = { km, date -> "Minyak Enjin & Penapis perlu diservis dalam $km ($date)" }
    override val oilUpToDateDetail: (String, String) -> String = { km, date -> "Minyak Enjin & Penapis • Seterusnya: $km atau $date" }
    override val roadTaxExpiredDetail: (Int, String) -> String = { days, date -> "Cukai Jalan telah tamat tempoh $days hari lalu ($date)! Sila perbaharui segera." }
    override val roadTaxExpiringSoonDetail: (Int, String) -> String = { days, date -> "Cukai Jalan akan tamat tempoh dalam $days hari ($date)!" }
    override val roadTaxActiveDetail: (Int, String) -> String = { days, date -> "Cukai Jalan aktif (baki $days hari • $date)" }
    override val insuranceExpiredDetail: (Int, String) -> String = { days, date -> "Insurans Kenderaan telah tamat tempoh $days hari lalu ($date)! Perbaharui segera." }
    override val insuranceExpiringSoonDetail: (Int, String) -> String = { days, date -> "Insurans Kenderaan akan tamat tempoh dalam $days hari ($date)!" }
    override val insuranceActiveDetail: (Int, String) -> String = { days, date -> "Insurans Kenderaan aktif (baki $days hari • $date)" }
    override val batteryExpiredDetail: (Int) -> String = { days -> "Waranti Bateri tamat $days hari lalu" }
    override val batteryExpiringSoonDetail: (Int) -> String = { days -> "Waranti Bateri akan tamat dalam $days hari" }
    override val batteryActiveDetail: (Int) -> String = { days -> "Bateri dilindungi (baki $days hari)" }
    override val aircondOverdueDetail: (String) -> String = { km -> "Penapis Kabin Aircond / Penjajaran ($km melebihi selang)" }
    override val aircondDueSoonDetail: (String) -> String = { km -> "Pemeriksaan Aircond / Penjajaran dalam $km" }

    override val workshopQuoteChecker = "SEMAK SEBUT HARGA BENGKEL"
    override val oemSpecGuideTitle = "Panduan Spek OEM & Alat Ganti Malaysia"
    override val oemVerified = "Disahkan OEM"
    override val databaseCoverageBadge: (Int, Int) -> String = { brands, models -> "$brands Jenama · $models Model (1985–2026)" }
    override val carBrandLabel = "Jenama Kereta"
    override val allBrandsLabel = "Semua Jenama"
    override val searchSpecsPlaceholder = "Cari model, enjin, atau kod alat ganti (cth. Vios, 2NR-VE, 90915)"
    override val noMatchingModels = "Tiada model sepadan ditemui. Cuba jenama atau kod bahagian lain."
    override val officialSourcesTitle = "Sumber Rujukan OEM"
    override val compareQuoteTitle = "Banding Sebut Harga Bengkel vs. Harga Kedai Rasmi"
    override val compareQuoteSubtitle = "Semak harga mekanik serta-merta sebelum bersetuju."
    override val componentLabel = "Komponen"
    override val quoteRmLabel = "Sebut Harga (RM)"
    override val officialStoreBenchmark = "Penanda Aras Kedai Rasmi:"
    override val diffVsOnlineAvg = "Perbezaan vs. Purata Dalam Talian:"
    override val highMarkupAdvisory: (String) -> String = { estSavings -> "Harga agak tinggi dikesan! Walaupun termasuk upah bengkel RM 20–35, pembelian di Kedai Rasmi di bawah boleh menjimatkan ~$estSavings." }
    override val moderateMarkupAdvisory = "Sedikit melebihi harga dalam talian. Pastikan kos upah & pelupusan dimasukkan."
    override val fairPriceAdvisory = "Harga bengkel Malaysia yang berpatutan (termasuk upah standard)."
    override val oemSpecsSectionHeader = "SPESIFIKASI OEM & PAUTAN ALAT GANTI SAH"
    override val estOnline = "Anggaran Talian"
    override val verifiedOfficialStore = "Kedai Rasmi Disahkan"
    override val buyAuthenticSpec = "Beli Spek Tulen"

    override val digitalMaintenanceVault = "PETI BESI PENYELENGGARAAN DIGITAL"
    override val logServiceReceiptWarranty = "Rekod Servis, Resit & Waranti"
    override val logStorageCloudNotice = "Disegerakkan ke simpanan awan TulusCar Pro anda."
    override val logStorageLocalProNotice = "Mod Ujian TulusCar Pro — disimpan secara tempatan pada peranti."
    override val logStorageLocalNotice = "Mod Tetamu / Percuma menyimpan rekod secara tempatan pada peranti."
    override val selectVehicle = "Pilih Kenderaan"
    override val serviceCategory = "Kategori Servis"
    override val serviceProviderType = "Jenis Penyedia Servis"
    override val workshopStoreNameOptional = "Nama Bengkel / Kedai Rasmi (Pilihan)"
    override val workshopStorePlaceholder = "cth. Bengkel Maju / Shopee Mall Rasmi"
    override val serviceDate = "Tarikh Servis"
    override val totalCostRm = "Jumlah Kos (RM)"
    override val currentMileageKm = "Perbatuan Semasa (km)"
    override val nextDueKm = "Servis Seterusnya (km)"
    override val receiptPhotoLabel = "Foto Resit (Kamera / Galeri)"
    override val takePhoto = "Ambil Foto"
    override val gallery = "Galeri"
    override val saving = "Menyimpan..."
    override val trackPartsWarranty = "Jejak Waranti Alat Ganti"
    override val warrantyHint = "Sesuai untuk bateri, tayar & penyerap hentak"
    override val warrantyPreview = "Pratonton Waranti:"
    override val monthsShort = "Bln"
    override val expiredLabel = "Tamat Tempoh"
    override val daysLeftValidUntil: (Int, String) -> String = { days, date -> "Baki $days hari — Sah hingga $date" }
    override val notesPartNumbers = "Nota / Nombor Alat Ganti"
    override val notesPlaceholder = "cth. 0W-20 FS + Penapis Minyak OEM 15601-P2A12"
    override val saveToDigitalLogbook = "Simpan ke Buku Log Digital"
    override val logEmptyGarageTitle = "Tambah Kereta di Garaj Saya Dahulu"
    override val logEmptyGarageSubtitle = "Garaj anda masih kosong. Tambah kereta anda dahulu supaya servis, resit dan waranti dapat direkodkan."
    override val goToGarageAddCar = "Pergi ke Garaj & Tambah Kereta"

    override val ownershipAnalytics = "ANALITIK PEMILIKAN"
    override val expensesResaleValue = "Perbelanjaan & Nilai Jual Semula"
    override val expensesEmptyTitle = "Tiada Kenderaan Ditambah Lagi"
    override val expensesEmptySubtitle = "Tambah kereta anda di Garaj Saya dan rekod servis pertama untuk lihat analitik belanja RM & jana Dosier PDF."
    override val allGarageVehicles = "Semua Kenderaan Garaj"
    override val thisMonth = "BULAN INI"
    override val yearToDate = "TAHUN SEMASA"
    override val costPerKm = "KOS / KM"
    override val spendBreakdownByCategory = "Pecahan Belanja Mengikut Kategori"
    override val totalLabel = "Jumlah"
    override val recordsLabel = "REKOD"
    override val tulusProResaleTool = "ALAT JUAL SEMULA TULUSCAR PRO"
    override val boostResaleTitle = "Tingkatkan Nilai Kereta Terpakai dengan Bukti Servis Sah"
    override val boostResaleSubtitle = "Eksport dosier rasmi A4 yang memaparkan rekod perbatuan sah, resit bengkel & waranti untuk pembeli di Mudah / Carro / Carsome."
    override val generateResaleCertificate = "Jana Sijil Servis Jual Semula Sah (PDF)"
    override val resaleCertificateTitle: (String) -> String = { plate -> "Sijil Jual Semula ($plate)" }
    override val printSavePdf = "Cetak / Simpan PDF"
    override val vehicleHealthServiceDossier = "DOSIER KESIHATAN & SERVIS KENDERAAN"
    override val verifiedLogbook = "BUKU LOG DISAHKAN"
    override val generatedLabel = "Dijana"
    override val vehicleModelLabel = "MODEL KENDERAAN"
    override val plateYearLabel = "PLAT / TAHUN"
    override val verifiedOdometerLabel = "ODOMETER DISAHKAN"
    override val loggedInvestmentLabel = "JUMLAH PELABURAN"
    override val oemSpecBaseline = "Asas Spek OEM"
    override val verifiedMileageProgression = "JADUAL PERBATUAN DISAHKAN"
    override val currentLabel = "Semasa"
    override val itemizedServiceLedger = "LEJAR SERVIS & PENYELENGGARAAN TERPERINCI"
    override val attachedOfficialReceipts = "RESIT RASMI DILAMPIRKAN"

    override val accountAndStorageSection = "AKAUN & SIMPANAN AWAN"
    override val guestUserLabel = "Mod Tetamu (Storan Peranti Sahaja)"
    override val guestProUserLabel = "Mod Tetamu Pro (Ujian Peranti)"
    override val signedInTulusAccount = "Akaun Awan TulusCar"
    override val guestModeDesc = "Saranan: Untuk simpan & sandarkan data ke awan apabila bersambung internet, cipta akaun TulusCar anda sendiri (tidak perlu akaun Google)."
    override val activeStorageMode = "Storan Aktif:"
    override val storageCloudFirestore = "Simpanan Awan (Dalam Talian)"
    override val storageCloudOfflineQueued = "Storan Peranti (Auto-Segerak Bila Online)"
    override val storageLocalProDevice = "Storan Peranti (Ujian Pro)"
    override val storageLocalDevice = "Storan Peranti (Mod Tetamu)"
    override val signOut = "Log Keluar (Kembali ke Tetamu)"
    override val switchAccountOrLogin = "Cipta Akaun / Log Masuk (Tanpa Google)"
    override val appearanceAndLanguage = "BAHASA & PENAMPILAN"
    override val planControlTitle = "Tukar Mod: Percuma vs. Pelan Pro"
    override val planControlSubtitle = "Cipta akaun untuk sandaran awan, atau aktifkan Pro untuk 10 kenderaan & Dosier PDF."
    override val proGuestDummyPaymentNotice = "Nota Mod Tetamu: Ini adalah pembayaran simulasi (dummy payment) — tiada pembayaran sebenar dikenakan untuk akses ke Mod Pro."
    override val activePlanStatus = "Status Pelan Aktif:"
    override val proActiveBadge = "TulusCar Pro (Awan)"
    override val proLocalActiveBadge = "TulusCar Pro (Ujian Tetamu)"
    override val freeActiveBadge = "Pelan Percuma"
    override val monthly = "Bulanan"
    override val yearly = "Tahunan"
    override val save28 = "Jimat 28%"
    override val freeTierTitle = "Pelan Percuma"
    override val currentBadge = "Semasa"
    override val activeBadge = "Aktif"
    override val perMonth = " / bulan"
    override val perYear = " / tahun"
    override val freeTierDesc = "Guna luar talian sebagai Tetamu, atau cipta akaun TulusCar sendiri untuk simpan di awan bila online."
    override val freeTierFeatures = listOf(
        "1 Kenderaan dalam Garaj",
        "Akaun TulusCar Pilihan (Tanpa Akaun Google)",
        "Auto-Simpan ke Awan Bila Ada Internet",
        "Panduan Spek Kereta & Peringatan Cukai Jalan"
    )
    override val proTierTitle = "TulusCar Pro"
    override val proTierYearlySub = "Bersamaan RM 4.99/bln — Jimat 28% berbanding bulanan."
    override val proTierMonthlySub = "Atau RM 59.90 / tahun (Jimat 28%)."
    override val proTierFeatures = listOf(
        "Sehingga 10 Kenderaan Keluarga",
        "Segerak Awan Bila Ada Internet (Dengan Akaun)",
        "Amaran Tamat Tempoh Cukai Jalan, Insurans & Waranti",
        "Peti Resit Foto Tanpa Had",
        "Dosier PDF Nilai Jual Semula Satu Klik"
    )
    override val switchBackToFree = "Tukar ke Pelan Percuma"
    override val activateProPlan = "Aktifkan Pelan Pro (Dummy Payment)"
    override val vaultAndBackupTitle = "PETI DATA & SANDARAN"
    override val localDeviceStorageUsed = "Storan Peranti Digunakan"
    override val cloudSyncStatusLabel = "Status Segerak Awan"
    override val cloudSyncReady = "Disegerakkan ke Awan (Online)"
    override val offlineReady = "Disimpan di Peranti (Sedia Luar Talian)"
    override val backupJson = "Sandaran JSON"
    override val resetDemoData = "Kosongkan Garaj"
    override val resetConfirmTitle = "Kosongkan Semua Data Garaj?"
    override val resetConfirmBody = "Ini memadam semua kenderaan, rekod servis dan foto resit supaya klien seterusnya bermula dengan garaj kosong."
    override val resetDemoConfirm = "Kosongkan Semua"

    override val unlockProTitle = "Buka Kunci TulusCar Pro"
    override val viewProPlans = "Lihat Pelan Pro"
    override val stayOnFree = "Kekal Percuma"

    override val checkoutTitle = "Pembayaran TulusCar Pro"
    override val checkoutSandboxBadge = "DEMO / SIMULASI"
    override val checkoutSandboxNotice = "Pembayaran simulasi (sandbox) Malaysia — tiada wang sebenar atau akaun bank akan dicaj."
    override val checkoutBillingAccount = "Mod Aktif"
    override val checkoutSelectMethod = "Pilih Kaedah Pembayaran (Demo)"
    override val checkoutMethodFpx = "Perbankan Dalam Talian FPX"
    override val checkoutMethodFpxSub = "Maybank2u, CIMB Clicks, Public Bank, RHB"
    override val checkoutMethodTng = "Touch 'n Go eWallet"
    override val checkoutMethodTngSub = "Kelulusan pantas eWallet simulasi"
    override val checkoutMethodDuitNow = "DuitNow QR"
    override val checkoutMethodDuitNowSub = "Mana-mana aplikasi bank atau eWallet Malaysia"
    override val checkoutMethodCard = "Visa / Mastercard (Kad Ujian)"
    override val checkoutMethodCardSub = "Kad Debit / Kredit •••• 4242"
    override val checkoutPayButton: (String) -> String = { amount -> "Bayar $amount Sekarang (Demo)" }
    override val checkoutProcessing: (String) -> String = { method -> "Mensimulasikan kelulusan $method..." }
    override val checkoutSuccessTitle = "Pembayaran Berjaya (Demo)!"
    override val checkoutSuccessSub = "Pelan TulusCar Pro anda kini aktif dan disegerakkan ke simpanan awan anda."
    override val checkoutSuccessLocalSub = "TulusCar Pro kini aktif dalam Mod Ujian Tetamu (disimpan secara tempatan pada peranti ini)."
    override val checkoutRefLabel = "Rujukan Sandbox"
    override val checkoutAmountPaidLabel = "Jumlah"
    override val checkoutMethodUsedLabel = "Kaedah"
    override val checkoutStatusPaidDemo = "DIBAYAR (SANDBOX)"
    override val checkoutDoneButton = "Selesai — Buka Garaj Pro"
}

fun stringsFor(language: AppLanguage): TulusStrings = when (language) {
    AppLanguage.EN -> EnStrings
    AppLanguage.MS -> MsStrings
}

val LocalAppStrings = staticCompositionLocalOf<TulusStrings> { EnStrings }
