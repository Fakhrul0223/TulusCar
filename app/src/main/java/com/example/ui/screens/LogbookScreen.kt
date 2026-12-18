package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.data.local.VehicleEntity
import com.example.ui.StorageMode
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.VerifiedTeal
import com.example.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Date

private val SERVICE_CATEGORIES = listOf(
    "Engine Oil & Filter",
    "Battery",
    "Tyres & Alignment",
    "Belting / Wear & Tear",
    "Brake Pads",
    "Road Tax & Insurance"
)

private val PROVIDER_TYPES = listOf(
    "Independent Workshop",
    "Authorized Service Centre",
    "DIY / Online Purchase"
)

private val WARRANTY_OPTIONS = listOf(6, 12, 18, 24)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogbookScreen(
    vehicles: List<VehicleEntity>,
    activeVehicle: VehicleEntity?,
    isPro: Boolean,
    storageMode: StorageMode = StorageMode.LOCAL_GUEST,
    onGoToGarage: () -> Unit = {},
    onSaveLog: (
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
        newRoadTaxExpiryIso: String?,
        newInsuranceExpiryIso: String?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current

    val availableVehicles = remember(vehicles, isPro) {
        if (isPro) vehicles else vehicles.take(1)
    }

    var selectedVehicleId by remember(activeVehicle?.id, availableVehicles) {
        mutableStateOf(
            availableVehicles.firstOrNull { it.id == activeVehicle?.id }?.id
                ?: availableVehicles.firstOrNull()?.id.orEmpty()
        )
    }
    var vehicleDropdownExpanded by remember { mutableStateOf(false) }

    var category by remember { mutableStateOf(SERVICE_CATEGORIES.first()) }
    var categoryExpanded by remember { mutableStateOf(false) }

    var providerType by remember { mutableStateOf(PROVIDER_TYPES.first()) }
    var providerName by remember { mutableStateOf("") }
    var dateIso by remember { mutableStateOf(Formatters.toIsoDate()) }
    var showDatePicker by remember { mutableStateOf(false) }

    var roadTaxExpiryIso by remember { mutableStateOf("") }
    var insuranceExpiryIso by remember { mutableStateOf("") }
    var activeCompliancePicker by remember { mutableStateOf<String?>(null) }

    val selectedVehicle = availableVehicles.firstOrNull { it.id == selectedVehicleId }
        ?: availableVehicles.firstOrNull()

    var mileageText by remember { mutableStateOf((selectedVehicle?.odometer ?: 0).toString()) }
    var nextDueText by remember { mutableStateOf(((selectedVehicle?.odometer ?: 0) + 10000).toString()) }
    var costText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var receiptPath by remember { mutableStateOf<String?>(null) }
    var isProcessingPhoto by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    var trackWarranty by remember { mutableStateOf(false) }
    var warrantyMonths by remember { mutableIntStateOf(12) }

    LaunchedEffect(selectedVehicle?.id) {
        selectedVehicle?.let {
            mileageText = it.odometer.toString()
            nextDueText = (it.odometer + 10000).toString()
        }
    }

    LaunchedEffect(category) {
        if (category == "Road Tax & Insurance") {
            val defaultNextYear = Formatters.addMonthsToIso(dateIso, 12)
            if (roadTaxExpiryIso.isBlank()) roadTaxExpiryIso = defaultNextYear
            if (insuranceExpiryIso.isBlank()) insuranceExpiryIso = defaultNextYear
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessingPhoto = true
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    Formatters.compressAndSaveReceipt(context, uri)
                }
                receiptPath = saved
                isProcessingPhoto = false
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            isProcessingPhoto = true
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    Formatters.compressAndSaveReceipt(context, uri)
                }
                receiptPath = saved
                isProcessingPhoto = false
            }
        }
    }

    val previewWarranty = remember(trackWarranty, dateIso, warrantyMonths) {
        if (trackWarranty) Formatters.getWarrantyStatus(dateIso, warrantyMonths) else null
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DeepNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.digitalMaintenanceVault,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF5EEAD4),
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = strings.logServiceReceiptWarranty,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = when (storageMode) {
                            StorageMode.CLOUD_SYNCED -> strings.logStorageCloudNotice
                            StorageMode.CLOUD_OFFLINE -> strings.internetOfflineSavedLocally
                            StorageMode.LOCAL_PRO_TESTING -> strings.logStorageLocalProNotice
                            StorageMode.LOCAL_GUEST -> strings.logStorageLocalNotice
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
            }
        }

        if (availableVehicles.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = strings.logEmptyGarageTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = strings.logEmptyGarageSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onGoToGarage,
                            colors = ButtonDefaults.buttonColors(containerColor = VerifiedTeal),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("log_empty_go_garage_button")
                        ) {
                            Text(strings.goToGarageAddCar, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
        // Main Form Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Vehicle Selector
                    ExposedDropdownMenuBox(
                        expanded = vehicleDropdownExpanded,
                        onExpandedChange = { vehicleDropdownExpanded = !vehicleDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedVehicle?.let { "${it.plate} — ${it.model} (${it.year})" }
                                ?: strings.selectVehicle,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(strings.selectVehicle) },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = vehicleDropdownExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("log_vehicle_selector")
                        )
                        ExposedDropdownMenu(
                            expanded = vehicleDropdownExpanded,
                            onDismissRequest = { vehicleDropdownExpanded = false }
                        ) {
                            availableVehicles.forEach { veh ->
                                DropdownMenuItem(
                                    text = { Text("${veh.plate} — ${veh.model} (${veh.year})") },
                                    onClick = {
                                        selectedVehicleId = veh.id
                                        mileageText = veh.odometer.toString()
                                        nextDueText = (veh.odometer + 10000).toString()
                                        vehicleDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Service Category
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = !categoryExpanded }
                    ) {
                        OutlinedTextField(
                            value = strings.categoryLabel(category),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(strings.serviceCategory) },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("log_category_selector")
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            SERVICE_CATEGORIES.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(strings.categoryLabel(cat)) },
                                    onClick = {
                                        category = cat
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Service Provider Type
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.serviceProviderType,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PROVIDER_TYPES.forEach { pt ->
                                val selected = providerType == pt
                                Surface(
                                    onClick = { providerType = pt },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) DeepNavy else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) DeepNavy else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("provider_${pt.lowercase().replace(" ", "_").replace("/", "_")}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = strings.providerTypeLabel(pt),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 14.sp,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Workshop / Official Store Name
                    OutlinedTextField(
                        value = providerName,
                        onValueChange = { providerName = it },
                        label = { Text(strings.workshopStoreNameOptional) },
                        placeholder = { Text(strings.workshopStorePlaceholder) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("log_provider_name_input")
                    )

                    // Date (DD/MM/YYYY) & Total Cost (RM)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = { showDatePicker = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 56.dp)
                                .testTag("log_date_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = strings.serviceDate,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = strings.serviceDate,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = Formatters.formatDateMY(dateIso),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = costText,
                            onValueChange = { input ->
                                costText = input.filter { it.isDigit() || it == '.' }
                            },
                            label = { Text(strings.totalCostRm) },
                            placeholder = { Text("0.00") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("log_cost_input")
                        )
                    }

                    // Current Mileage & Next Due Mileage
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = mileageText,
                            onValueChange = { input -> mileageText = input.filter { it.isDigit() } },
                            label = { Text(strings.currentMileageKm) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("log_mileage_input")
                        )
                        OutlinedTextField(
                            value = nextDueText,
                            onValueChange = { input -> nextDueText = input.filter { it.isDigit() } },
                            label = { Text(strings.nextDueKm) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("log_next_due_input")
                        )
                    }

                    // Road Tax & Insurance Expiry Pickers when logging Road Tax & Insurance
                    if (category == "Road Tax & Insurance") {
                        Surface(
                            color = VerifiedTeal.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, VerifiedTeal.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = strings.roadTaxAndInsuranceTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = VerifiedTeal
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        onClick = { activeCompliancePicker = "roadTax" },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 54.dp)
                                            .testTag("log_roadtax_expiry_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarToday,
                                                contentDescription = strings.roadTaxExpiryLabel,
                                                tint = VerifiedTeal,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = strings.roadTaxExpiryLabel,
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = if (roadTaxExpiryIso.isNotBlank()) Formatters.formatDateMY(roadTaxExpiryIso) else strings.notSetLabel,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        onClick = { activeCompliancePicker = "insurance" },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 54.dp)
                                            .testTag("log_insurance_expiry_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarToday,
                                                contentDescription = strings.insuranceExpiryLabel,
                                                tint = VerifiedTeal,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = strings.insuranceExpiryLabel,
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = if (insuranceExpiryIso.isNotBlank()) Formatters.formatDateMY(insuranceExpiryIso) else strings.notSetLabel,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Receipt Photo Upload
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = strings.receiptPhotoLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (receiptPath == null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val tmpFile = File(
                                            context.cacheDir,
                                            "cam_receipt_${System.currentTimeMillis()}.jpg"
                                        )
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            tmpFile
                                        )
                                        pendingCameraUri = uri
                                        cameraLauncher.launch(uri)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("capture_receipt_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = strings.takePhoto,
                                        tint = VerifiedTeal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.takePhoto,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("pick_receipt_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoLibrary,
                                        contentDescription = strings.gallery,
                                        tint = VerifiedTeal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isProcessingPhoto) strings.saving else strings.gallery,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                AsyncImage(
                                    model = File(receiptPath!!),
                                    contentDescription = "Uploaded receipt preview",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 200.dp)
                                )
                                IconButton(
                                    onClick = { receiptPath = null },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .background(AlertRed, CircleShape)
                                        .size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove receipt",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Warranty Tracker Toggle
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = strings.trackPartsWarranty,
                                        tint = VerifiedTeal,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = strings.trackPartsWarranty,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = strings.warrantyHint,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = trackWarranty,
                                    onCheckedChange = { trackWarranty = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = VerifiedTeal
                                    ),
                                    modifier = Modifier.testTag("warranty_tracker_switch")
                                )
                            }

                            if (trackWarranty) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    WARRANTY_OPTIONS.forEach { months ->
                                        val selected = warrantyMonths == months
                                        Surface(
                                            onClick = { warrantyMonths = months },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selected) VerifiedTeal else MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) VerifiedTeal else MaterialTheme.colorScheme.outline
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "$months ${strings.monthsShort}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }

                                previewWarranty?.let { pw ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = strings.warrantyPreview,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = if (pw.isExpired) {
                                                    "${strings.expiredLabel} (${pw.expiryFormatted})"
                                                } else {
                                                    strings.daysLeftValidUntil(pw.daysRemaining, pw.expiryFormatted)
                                                },
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = VerifiedTeal
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { pw.percentRemaining / 100f },
                                            color = VerifiedTeal,
                                            trackColor = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(50))
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Notes
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(strings.notesPartNumbers) },
                        placeholder = { Text(strings.notesPlaceholder) },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("log_notes_input")
                    )

                    // Save CTA
                    Button(
                        onClick = {
                            val vehId = selectedVehicle?.id ?: return@Button
                            onSaveLog(
                                vehId,
                                category,
                                providerType,
                                providerName,
                                dateIso,
                                mileageText.toIntOrNull() ?: (selectedVehicle.odometer),
                                nextDueText.toIntOrNull() ?: 0,
                                costText.toDoubleOrNull() ?: 0.0,
                                if (trackWarranty) warrantyMonths else 0,
                                notes,
                                receiptPath,
                                if (category == "Road Tax & Insurance") roadTaxExpiryIso.takeIf { it.isNotBlank() } else null,
                                if (category == "Road Tax & Insurance") insuranceExpiryIso.takeIf { it.isNotBlank() } else null
                            )
                            costText = ""
                            providerName = ""
                            notes = ""
                            receiptPath = null
                            trackWarranty = false
                        },
                        enabled = selectedVehicle != null,
                        colors = ButtonDefaults.buttonColors(containerColor = VerifiedTeal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("save_log_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.saveToDigitalLogbook,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.parseIsoDate(dateIso)?.time ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dateIso = Formatters.toIsoDate(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.cancel)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    activeCompliancePicker?.let { target ->
        val currentIso = if (target == "roadTax") roadTaxExpiryIso else insuranceExpiryIso
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.parseIsoDate(currentIso)?.time
                ?: Formatters.parseIsoDate(Formatters.addMonthsToIso(dateIso, 12))?.time
                ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { activeCompliancePicker = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val formatted = Formatters.toIsoDate(Date(millis))
                            if (target == "roadTax") {
                                roadTaxExpiryIso = formatted
                            } else {
                                insuranceExpiryIso = formatted
                            }
                        }
                        activeCompliancePicker = null
                    }
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { activeCompliancePicker = null }) {
                    Text(strings.cancel)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
