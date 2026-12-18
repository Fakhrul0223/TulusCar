package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AppLanguage
import com.example.data.local.ServiceLogEntity
import com.example.data.local.VehicleEntity
import com.example.data.model.MalaysiaCarSpecs
import com.example.ui.HealthBadge
import com.example.ui.UrgencyLevel
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBg
import com.example.ui.theme.AlertRedBorder
import com.example.ui.theme.AlertRedDark
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepNavyLight
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.CardWhite
import com.example.ui.theme.VerifiedGreenBg
import com.example.ui.theme.VerifiedGreenBorder
import com.example.ui.theme.VerifiedGreenDark
import com.example.ui.theme.VerifiedTeal
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberBg
import com.example.ui.theme.WarmAmberBorder
import com.example.ui.theme.WarmAmberDark
import com.example.util.Formatters
import java.io.File
import java.util.Date
import kotlin.math.abs

@Composable
fun GarageScreen(
    vehicles: List<VehicleEntity>,
    activeVehicle: VehicleEntity?,
    logs: List<ServiceLogEntity>,
    isPro: Boolean,
    isGuest: Boolean,
    healthBadges: List<HealthBadge>,
    onSelectVehicle: (VehicleEntity, Int) -> Unit,
    onUpdateOdometer: (String, Int) -> Unit,
    onUpdateComplianceDates: (String, String, String) -> Unit,
    onAddVehicle: (
        specId: String,
        plate: String,
        year: Int,
        odometer: Int,
        roadTaxExpiryIso: String,
        insuranceExpiryIso: String
    ) -> Unit,
    onRemoveVehicle: (String) -> Unit,
    onOpenAuthDialog: (createMode: Boolean) -> Unit,
    onPromptUpgrade: (String) -> Unit,
    onGoToSpecs: (String) -> Unit,
    onGoToLog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var showOdoDialog by remember { mutableStateOf(false) }
    var showComplianceDialog by remember { mutableStateOf(false) }
    var showAddCarDialog by remember { mutableStateOf(false) }
    var detailVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var previewReceiptLog by remember { mutableStateOf<ServiceLogEntity?>(null) }

    val vehicleLogs = remember(logs, activeVehicle?.id) {
        logs.filter { it.vehicleId == activeVehicle?.id }
            .sortedByDescending { it.dateIso }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Horizontal Car Switcher Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPro) strings.myGarageProHeader(vehicles.size) else strings.myGarageFreeHeader(vehicles.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        onClick = {
                            if (!isPro && vehicles.isNotEmpty()) {
                                onPromptUpgrade(
                                    if (strings.appLanguage == AppLanguage.MS) {
                                        "Pelan Percuma menyokong 1 kenderaan. Naik taraf ke TulusCar Pro untuk mengurus hingga 10 kenderaan!"
                                    } else {
                                        "Free Tier supports 1 vehicle. Upgrade to TulusCar Pro to manage up to 10 family vehicles!"
                                    }
                                )
                            } else {
                                showAddCarDialog = true
                            }
                        },
                        shape = RoundedCornerShape(50),
                        color = VerifiedTeal.copy(alpha = 0.14f),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("add_vehicle_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = strings.addCar,
                                tint = VerifiedTeal,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.addCar,
                                style = MaterialTheme.typography.labelMedium,
                                color = VerifiedTeal,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (vehicles.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(vehicles, key = { _, v -> v.id }) { index, vehicle ->
                            val isSelected = vehicle.id == activeVehicle?.id
                            val isLocked = !isPro && index >= 1
                            VehicleSwitcherChip(
                                vehicle = vehicle,
                                isSelected = isSelected,
                                isLocked = isLocked,
                                onClick = { onSelectVehicle(vehicle, index) },
                                modifier = Modifier.testTag("car_switcher_${vehicle.id}")
                            )
                        }
                    }
                }
            }
        }

        // Cloud Backup Recommendation ("Saranan") for Guest / Unauthenticated users
        if (isGuest) {
            item {
                CloudRecommendationBanner(
                    onCreateAccountClick = { onOpenAuthDialog(true) }
                )
            }
        }

        if (activeVehicle == null) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.linearGradient(listOf(DeepNavy, DeepNavyLight)))
                                .padding(20.dp)
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    color = Color(0xFFFEFEFE),
                                    shape = RoundedCornerShape(18.dp),
                                    shadowElevation = 3.dp,
                                    modifier = Modifier.size(96.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.tuluscar_logo_full),
                                        contentDescription = strings.appName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(6.dp)
                                    )
                                }
                                Text(
                                    text = strings.emptyGarageTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = strings.emptyGarageSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { showAddCarDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VerifiedTeal,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 52.dp)
                                    .testTag("empty_garage_add_car_button")
                            ) {
                                Text(
                                    text = strings.emptyGarageAddFirstCar,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            OutlinedButton(
                                onClick = { onGoToSpecs(MalaysiaCarSpecs.all.first().id) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("empty_garage_browse_specs_button")
                            ) {
                                Text(
                                    text = strings.emptyGarageBrowseSpecs,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Active Vehicle Hero Card + Road Tax & Insurance Strip + Health Badges
            item {
                ActiveVehicleHeroCard(
                    vehicle = activeVehicle,
                    healthBadges = healthBadges,
                    onOpenDetail = { detailVehicle = activeVehicle },
                    onOpenOdoUpdater = { showOdoDialog = true },
                    onEditCompliance = { showComplianceDialog = true },
                    onOpenSpecs = { onGoToSpecs(activeVehicle.specId) }
                )
            }

            // Maintenance Timeline Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.recentMaintenanceTimeline,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(
                        onClick = onGoToLog,
                        modifier = Modifier.testTag("timeline_log_service_button")
                    ) {
                        Text(
                            text = strings.logService,
                            color = VerifiedTeal,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = strings.logService,
                            tint = VerifiedTeal,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (vehicleLogs.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = strings.noMaintenanceLogged(activeVehicle.plate),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onGoToLog,
                                colors = ButtonDefaults.buttonColors(containerColor = VerifiedTeal)
                            ) {
                                Text(strings.addFirstServiceRecord)
                            }
                        }
                    }
                }
            } else {
                items(vehicleLogs, key = { it.id }) { log ->
                    ServiceTimelineCard(
                        log = log,
                        onPreviewReceipt = { previewReceiptLog = log }
                    )
                }
            }
        }
    }

    // Quick Odometer Updater Dialog
    if (showOdoDialog && activeVehicle != null) {
        OdometerUpdateDialog(
            vehicle = activeVehicle,
            onDismiss = { showOdoDialog = false },
            onSave = { newOdo ->
                onUpdateOdometer(activeVehicle.id, newOdo)
                showOdoDialog = false
            }
        )
    }

    // Road Tax & Insurance Expiry Reminders Dialog
    if (showComplianceDialog && activeVehicle != null) {
        ComplianceRemindersDialog(
            vehicle = activeVehicle,
            onDismiss = { showComplianceDialog = false },
            onSave = { roadTaxIso, insuranceIso ->
                onUpdateComplianceDates(activeVehicle.id, roadTaxIso, insuranceIso)
                showComplianceDialog = false
            }
        )
    }

    // Add Vehicle Dialog
    if (showAddCarDialog) {
        AddVehicleDialog(
            onDismiss = { showAddCarDialog = false },
            onCreate = { specId, plate, year, odo, roadTaxIso, insuranceIso ->
                onAddVehicle(specId, plate, year, odo, roadTaxIso, insuranceIso)
                showAddCarDialog = false
            }
        )
    }

    // Vehicle Detail & Remove Car Dialog (opened by clicking the car detail header)
    detailVehicle?.let { selectedVehicle ->
        val logsForVehicle = remember(logs, selectedVehicle.id) {
            logs.filter { it.vehicleId == selectedVehicle.id }
        }
        VehicleDetailDialog(
            vehicle = selectedVehicle,
            serviceLogs = logsForVehicle,
            onDismiss = { detailVehicle = null },
            onOpenSpecs = {
                detailVehicle = null
                onGoToSpecs(selectedVehicle.specId)
            },
            onEditCompliance = {
                detailVehicle = null
                showComplianceDialog = true
            },
            onRemoveConfirmed = {
                detailVehicle = null
                onRemoveVehicle(selectedVehicle.id)
            }
        )
    }

    // Receipt Lightbox Dialog
    previewReceiptLog?.let { log ->
        ReceiptPreviewDialog(
            log = log,
            onDismiss = { previewReceiptLog = null }
        )
    }
}

@Composable
private fun CloudRecommendationBanner(
    onCreateAccountClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, VerifiedTeal.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VerifiedTeal.copy(alpha = 0.06f))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CloudUpload,
                    contentDescription = strings.cloudRecommendationTitle,
                    tint = VerifiedTeal,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = strings.cloudRecommendationTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = strings.cloudRecommendationBody,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onCreateAccountClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerifiedTeal,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("garage_cloud_recommendation_cta")
            ) {
                Text(
                    text = strings.cloudRecommendationCta,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun VehicleSwitcherChip(
    vehicle: VehicleEntity,
    isSelected: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = when {
        isSelected -> DeepNavy
        isLocked -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = if (isSelected) DeepNavy else MaterialTheme.colorScheme.outline

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (isSelected) 4.dp else 1.dp,
        modifier = modifier.defaultMinSize(minHeight = 56.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected) Color.White.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.DirectionsCar,
                    contentDescription = if (isLocked) "Locked Pro vehicle" else vehicle.model,
                    tint = when {
                        isLocked -> WarmAmber
                        isSelected -> Color.White
                        else -> MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = vehicle.plate,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = when {
                            isSelected -> Color.White
                            isLocked -> MaterialTheme.colorScheme.onSurfaceVariant
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                    if (isLocked) {
                        Surface(
                            color = WarmAmberBg,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "PRO",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = WarmAmberDark,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${vehicle.model} (${vehicle.year})",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (isSelected) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ActiveVehicleHeroCard(
    vehicle: VehicleEntity,
    healthBadges: List<HealthBadge>,
    onOpenDetail: () -> Unit,
    onOpenOdoUpdater: () -> Unit,
    onEditCompliance: () -> Unit,
    onOpenSpecs: () -> Unit
) {
    val strings = LocalAppStrings.current
    val kmToNextOil = vehicle.nextOilDueKm - vehicle.odometer
    val roadTaxStatus = remember(vehicle.roadTaxExpiryIso) {
        Formatters.getExpiryDateStatus(vehicle.roadTaxExpiryIso)
    }
    val insuranceStatus = remember(vehicle.insuranceExpiryIso) {
        Formatters.getExpiryDateStatus(vehicle.insuranceExpiryIso)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Gradient Navy Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(DeepNavy, DeepNavyLight)))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenDetail)
                                .padding(end = 8.dp, top = 2.dp, bottom = 2.dp)
                                .testTag("vehicle_detail_trigger")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "${vehicle.plate}  •  ${vehicle.year}",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    color = Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = strings.carDetailsBadge,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF5EEAD4)
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = strings.vehicleDetailsTitle,
                                            tint = Color(0xFF5EEAD4),
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = vehicle.model,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }

                        Button(
                            onClick = onOpenSpecs,
                            colors = ButtonDefaults.buttonColors(containerColor = VerifiedTeal),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("hero_oem_specs_button")
                        ) {
                            Text(
                                text = strings.oemSpecs,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Odometer Box
                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = strings.currentOdometer,
                                    tint = Color(0xFF5EEAD4),
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = strings.currentOdometer,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White.copy(alpha = 0.78f),
                                        letterSpacing = 0.6.sp
                                    )
                                    Text(
                                        text = Formatters.formatKm(vehicle.odometer),
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = Color.White
                                    )
                                }
                            }

                            Button(
                                onClick = onOpenOdoUpdater,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CardWhite,
                                    contentColor = DeepNavy
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("update_odometer_button")
                            ) {
                                Text(
                                    text = strings.updateKm,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    // Service Countdown Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${strings.nextOilLabel}: ${Formatters.formatKm(vehicle.nextOilDueKm)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = if (kmToNextOil > 0) {
                                "${Formatters.formatKm(kmToNextOil)} ${strings.leftLabel}"
                            } else {
                                "${Formatters.formatKm(abs(kmToNextOil))} ${strings.overdueLabel}"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = when {
                                kmToNextOil <= 0 -> Color(0xFFFCA5A5)
                                kmToNextOil <= 1000 -> Color(0xFFFCD34D)
                                else -> Color(0xFF6EE7B7)
                            }
                        )
                    }
                }
            }

            // Road Tax & Vehicle Insurance Expiry Strip
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.roadTaxAndInsuranceTitle,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedButton(
                            onClick = onEditCompliance,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, VerifiedTeal.copy(alpha = 0.5f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("edit_compliance_reminders_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.EditCalendar,
                                contentDescription = strings.editReminders,
                                tint = VerifiedTeal,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = strings.editReminders,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = VerifiedTeal
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ComplianceExpiryTile(
                            label = strings.roadTaxExpiryLabel,
                            expiryIso = vehicle.roadTaxExpiryIso,
                            status = roadTaxStatus,
                            onClick = onEditCompliance,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("roadtax_tile")
                        )
                        ComplianceExpiryTile(
                            label = strings.insuranceExpiryLabel,
                            expiryIso = vehicle.insuranceExpiryIso,
                            status = insuranceStatus,
                            onClick = onEditCompliance,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("insurance_tile")
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // Color-Coded Urgency Pills
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.vehicleHealthStatus,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                healthBadges.forEach { badge ->
                    UrgencyPillRow(badge)
                }
            }
        }
    }
}

@Composable
private fun ComplianceExpiryTile(
    label: String,
    expiryIso: String,
    status: com.example.util.WarrantyStatus?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val pillColor = when {
        status == null -> MaterialTheme.colorScheme.onSurfaceVariant
        status.isExpired -> AlertRed
        status.isExpiringSoon -> WarmAmber
        else -> VerifiedTeal
    }
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            when {
                status == null -> MaterialTheme.colorScheme.outline
                status.isExpired -> AlertRedBorder
                status.isExpiringSoon -> WarmAmberBorder
                else -> VerifiedTeal.copy(alpha = 0.4f)
            }
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.defaultMinSize(minHeight = 64.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (expiryIso.isNotBlank()) Formatters.formatDateMY(expiryIso) else strings.setExpiryReminder,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (expiryIso.isNotBlank()) MaterialTheme.colorScheme.onSurface else VerifiedTeal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (status != null) {
                Text(
                    text = if (status.isExpired) {
                        strings.expiredDaysAgoShort(abs(status.daysRemaining))
                    } else {
                        strings.expiresInDaysShort(status.daysRemaining)
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = pillColor
                )
            } else {
                Text(
                    text = strings.notSetLabel,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun UrgencyPillRow(badge: HealthBadge) {
    val (bg, border, pillColor, textColor, icon) = when (badge.level) {
        UrgencyLevel.GREEN -> Tuple5(
            VerifiedGreenBg,
            VerifiedGreenBorder,
            VerifiedTeal,
            VerifiedGreenDark,
            Icons.Default.CheckCircle
        )
        UrgencyLevel.AMBER -> Tuple5(
            WarmAmberBg,
            WarmAmberBorder,
            WarmAmber,
            WarmAmberDark,
            Icons.Default.Warning
        )
        UrgencyLevel.RED -> Tuple5(
            AlertRedBg,
            AlertRedBorder,
            AlertRed,
            AlertRedDark,
            Icons.Default.Error
        )
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = pillColor,
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = badge.title,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = badge.title.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
            Text(
                text = badge.detail,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private data class Tuple5<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)

@Composable
private fun ServiceTimelineCard(
    log: ServiceLogEntity,
    onPreviewReceipt: () -> Unit
) {
    val strings = LocalAppStrings.current
    val warranty = remember(log.dateIso, log.warrantyMonths) {
        Formatters.getWarrantyStatus(log.dateIso, log.warrantyMonths)
    }
    val hasReceipt = remember(log.receiptPath) {
        !log.receiptPath.isNullOrBlank() && File(log.receiptPath).exists()
    }

    val providerIcon = when {
        log.providerType.contains("DIY", ignoreCase = true) -> Icons.Default.ShoppingBag
        log.providerType.contains("Authorized", ignoreCase = true) -> Icons.Default.Business
        else -> Icons.Default.Build
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.categoryLabel(log.category),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = providerIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = strings.providerTypeLabel(log.providerType),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = buildString {
                            append(Formatters.formatDateMY(log.dateIso))
                            append(" • ")
                            append(Formatters.formatKm(log.mileage))
                            if (log.providerName.isNotBlank()) {
                                append(" • ${log.providerName}")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Formatters.formatRM(log.costRm),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (hasReceipt) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            onClick = onPreviewReceipt,
                            color = VerifiedTeal.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 32.dp)
                                .testTag("view_receipt_${log.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Receipt,
                                    contentDescription = strings.receiptLabel,
                                    tint = VerifiedTeal,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = strings.receiptLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VerifiedTeal
                                )
                            }
                        }
                    }
                }
            }

            if (log.notes.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = log.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (warranty != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                val barColor = when {
                    warranty.isExpired -> AlertRed
                    warranty.isExpiringSoon -> WarmAmber
                    else -> VerifiedTeal
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Warranty",
                                tint = barColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${log.warrantyMonths} ${strings.monthsShort}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = if (warranty.isExpired) {
                                "${strings.expiredLabel} (${warranty.expiryFormatted})"
                            } else {
                                strings.daysLeftValidUntil(warranty.daysRemaining, warranty.expiryFormatted)
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = barColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = { warranty.percentRemaining / 100f },
                        color = barColor,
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

@Composable
private fun OdometerUpdateDialog(
    vehicle: VehicleEntity,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    val strings = LocalAppStrings.current
    var odoText by remember { mutableStateOf(vehicle.odometer.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = strings.updateOdometerTitle(vehicle.plate),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = odoText,
                    onValueChange = { input -> odoText = input.filter { it.isDigit() } },
                    label = { Text(strings.newMileageKm) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("odometer_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(100, 500, 1000).forEach { inc ->
                        OutlinedButton(
                            onClick = {
                                val curr = odoText.toIntOrNull() ?: vehicle.odometer
                                odoText = (curr + inc).toString()
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                        ) {
                            Text("+$inc km", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = odoText.toIntOrNull()
                    if (parsed != null && parsed >= 0) {
                        onSave(parsed)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VerifiedTeal),
                modifier = Modifier.testTag("save_odometer_button")
            ) {
                Text(strings.saveAndRecalculate)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComplianceRemindersDialog(
    vehicle: VehicleEntity,
    onDismiss: () -> Unit,
    onSave: (roadTaxExpiryIso: String, insuranceExpiryIso: String) -> Unit
) {
    val strings = LocalAppStrings.current
    var roadTaxIso by remember { mutableStateOf(vehicle.roadTaxExpiryIso) }
    var insuranceIso by remember { mutableStateOf(vehicle.insuranceExpiryIso) }
    var activePicker by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${strings.roadTaxAndInsuranceTitle} (${vehicle.plate})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ExpiryDateSelectorRow(
                    label = strings.roadTaxExpiryLabel,
                    isoDate = roadTaxIso,
                    onPick = { activePicker = "roadTax" },
                    onClear = { roadTaxIso = "" },
                    testTag = "dialog_roadtax_picker"
                )
                ExpiryDateSelectorRow(
                    label = strings.insuranceExpiryLabel,
                    isoDate = insuranceIso,
                    onPick = { activePicker = "insurance" },
                    onClear = { insuranceIso = "" },
                    testTag = "dialog_insurance_picker"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(roadTaxIso, insuranceIso) },
                colors = ButtonDefaults.buttonColors(containerColor = VerifiedTeal),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("save_compliance_reminders_button")
            ) {
                Text(strings.saveReminders)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(strings.cancel)
            }
        }
    )

    activePicker?.let { target ->
        val currentIso = if (target == "roadTax") roadTaxIso else insuranceIso
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.parseIsoDate(currentIso)?.time
                ?: Formatters.parseIsoDate(Formatters.addMonthsToIso(Formatters.toIsoDate(), 12))?.time
                ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { activePicker = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val formatted = Formatters.toIsoDate(Date(millis))
                            if (target == "roadTax") roadTaxIso = formatted else insuranceIso = formatted
                        }
                        activePicker = null
                    }
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { activePicker = null }) {
                    Text(strings.cancel)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun ExpiryDateSelectorRow(
    label: String,
    isoDate: String,
    onPick: () -> Unit,
    onClear: () -> Unit,
    testTag: String
) {
    val strings = LocalAppStrings.current
    Surface(
        onClick = onPick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = label,
                    tint = VerifiedTeal,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isoDate.isNotBlank()) Formatters.formatDateMY(isoDate) else strings.notSetLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            if (isoDate.isNotBlank()) {
                TextButton(
                    onClick = onClear,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(strings.clearDateLabel, fontSize = 11.sp, color = AlertRed)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddVehicleDialog(
    onDismiss: () -> Unit,
    onCreate: (
        specId: String,
        plate: String,
        year: Int,
        odometer: Int,
        roadTaxExpiryIso: String,
        insuranceExpiryIso: String
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    val allBrands = remember(MalaysiaCarSpecs.totalEntries) { MalaysiaCarSpecs.brands }
    val brandCounts = remember(MalaysiaCarSpecs.totalEntries) { MalaysiaCarSpecs.brandCounts }

    var brandExpanded by remember { mutableStateOf(false) }
    var modelExpanded by remember { mutableStateOf(false) }

    val defaultSpec = remember(MalaysiaCarSpecs.totalEntries) {
        MalaysiaCarSpecs.findById("myvi-g3")
    }
    var selectedBrand by remember { mutableStateOf(defaultSpec.make) }
    val brandModels = remember(selectedBrand, MalaysiaCarSpecs.totalEntries) {
        MalaysiaCarSpecs.forBrand(selectedBrand)
    }
    var selectedSpec by remember { mutableStateOf(defaultSpec) }
    var plate by remember { mutableStateOf("") }
    var plateError by remember { mutableStateOf(false) }
    var year by remember { mutableStateOf("2024") }
    var odometer by remember { mutableStateOf("") }
    var roadTaxExpiryIso by remember { mutableStateOf("") }
    var insuranceExpiryIso by remember { mutableStateOf("") }
    var activePicker by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = strings.addVehicleTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Step 1: Car Brand Selector (15 Brands)
                ExposedDropdownMenuBox(
                    expanded = brandExpanded,
                    onExpandedChange = { brandExpanded = !brandExpanded }
                ) {
                    OutlinedTextField(
                        value = "$selectedBrand (${brandCounts[selectedBrand] ?: brandModels.size})",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.carBrandLabel) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = brandExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("add_car_brand_selector")
                    )
                    ExposedDropdownMenu(
                        expanded = brandExpanded,
                        onDismissRequest = { brandExpanded = false },
                        modifier = Modifier.heightIn(max = 300.dp)
                    ) {
                        allBrands.forEach { brand ->
                            val count = brandCounts[brand] ?: 0
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "$brand ($count)",
                                        fontSize = 13.sp,
                                        fontWeight = if (brand == selectedBrand) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    selectedBrand = brand
                                    val models = MalaysiaCarSpecs.forBrand(brand)
                                    if (models.isNotEmpty() && selectedSpec.make != brand) {
                                        selectedSpec = models.first()
                                    }
                                    brandExpanded = false
                                }
                            )
                        }
                    }
                }

                // Step 2: Car Model / Generation Selector filtered to chosen Brand
                ExposedDropdownMenuBox(
                    expanded = modelExpanded,
                    onExpandedChange = { modelExpanded = !modelExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedSpec.shortName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.malaysianCarModel) },
                        supportingText = if (selectedSpec.productionYears.isNotBlank()) {
                            { Text("${selectedSpec.productionYears} • ${selectedSpec.engineCode}", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        } else null,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("add_car_model_selector")
                    )
                    ExposedDropdownMenu(
                        expanded = modelExpanded,
                        onDismissRequest = { modelExpanded = false },
                        modifier = Modifier.heightIn(max = 320.dp)
                    ) {
                        brandModels.forEach { spec ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = spec.shortName,
                                            fontSize = 13.sp,
                                            fontWeight = if (spec.id == selectedSpec.id) FontWeight.Bold else FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${spec.productionYears} • ${spec.engineCode}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                },
                                onClick = {
                                    selectedSpec = spec
                                    modelExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = plate,
                        onValueChange = {
                            plate = it.uppercase()
                            if (plateError && plate.isNotBlank()) plateError = false
                        },
                        label = { Text(strings.plateNo) },
                        placeholder = { Text("VAB 8821") },
                        isError = plateError,
                        supportingText = if (plateError) {
                            { Text(strings.plateRequiredError) }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("add_car_plate_input")
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text(strings.yearLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.8f)
                    )
                }

                OutlinedTextField(
                    value = odometer,
                    onValueChange = { odometer = it.filter { c -> c.isDigit() } },
                    label = { Text(strings.currentOdometerKm) },
                    placeholder = { Text("e.g. 45000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // Optional Road Tax & Insurance Expiry Reminders
                ExpiryDateSelectorRow(
                    label = strings.roadTaxExpiryLabel,
                    isoDate = roadTaxExpiryIso,
                    onPick = { activePicker = "roadTax" },
                    onClear = { roadTaxExpiryIso = "" },
                    testTag = "add_car_roadtax_picker"
                )
                ExpiryDateSelectorRow(
                    label = strings.insuranceExpiryLabel,
                    isoDate = insuranceExpiryIso,
                    onPick = { activePicker = "insurance" },
                    onClear = { insuranceExpiryIso = "" },
                    testTag = "add_car_insurance_picker"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (plate.isBlank()) {
                        plateError = true
                    } else {
                        onCreate(
                            selectedSpec.id,
                            plate,
                            year.toIntOrNull() ?: 2024,
                            odometer.toIntOrNull() ?: 0,
                            roadTaxExpiryIso,
                            insuranceExpiryIso
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VerifiedTeal),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("confirm_add_car_button")
            ) {
                Text(strings.addVehicleButton)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(strings.cancel)
            }
        }
    )

    activePicker?.let { target ->
        val currentIso = if (target == "roadTax") roadTaxExpiryIso else insuranceExpiryIso
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.parseIsoDate(currentIso)?.time
                ?: Formatters.parseIsoDate(Formatters.addMonthsToIso(Formatters.toIsoDate(), 12))?.time
                ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { activePicker = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val formatted = Formatters.toIsoDate(Date(millis))
                            if (target == "roadTax") roadTaxExpiryIso = formatted else insuranceExpiryIso = formatted
                        }
                        activePicker = null
                    }
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { activePicker = null }) {
                    Text(strings.cancel)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun ReceiptPreviewDialog(
    log: ServiceLogEntity,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepNavy)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.categoryLabel(log.category),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White
                        )
                        Text(
                            text = "${Formatters.formatDateMY(log.dateIso)} • ${Formatters.formatRM(log.costRm)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close receipt preview",
                            tint = Color.White
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = log.receiptPath?.let { File(it) },
                        contentDescription = "Receipt image for ${log.category}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun VehicleDetailDialog(
    vehicle: VehicleEntity,
    serviceLogs: List<ServiceLogEntity>,
    onDismiss: () -> Unit,
    onOpenSpecs: () -> Unit,
    onEditCompliance: () -> Unit,
    onRemoveConfirmed: () -> Unit
) {
    val strings = LocalAppStrings.current
    var showConfirmDelete by remember { mutableStateOf(false) }
    val totalSpendRm = remember(serviceLogs) { serviceLogs.sumOf { it.costRm } }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(DeepNavy, DeepNavyLight)))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = strings.vehicleDetailsTitle,
                            tint = Color(0xFF5EEAD4),
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = strings.vehicleDetailsTitle,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5EEAD4)
                            )
                            Text(
                                text = vehicle.model,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "${vehicle.plate} • ${vehicle.year}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.cancel,
                            tint = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VehicleDetailSpecRow(
                        label = strings.currentOdometer,
                        value = Formatters.formatKm(vehicle.odometer)
                    )
                    VehicleDetailSpecRow(
                        label = strings.nextOilLabel,
                        value = "${Formatters.formatKm(vehicle.nextOilDueKm)} (${Formatters.formatDateMY(vehicle.nextOilDueDate)})"
                    )
                    VehicleDetailSpecRow(
                        label = strings.roadTaxExpiryLabel,
                        value = if (vehicle.roadTaxExpiryIso.isNotBlank()) Formatters.formatDateMY(vehicle.roadTaxExpiryIso) else strings.notSetLabel
                    )
                    VehicleDetailSpecRow(
                        label = strings.insuranceExpiryLabel,
                        value = if (vehicle.insuranceExpiryIso.isNotBlank()) Formatters.formatDateMY(vehicle.insuranceExpiryIso) else strings.notSetLabel
                    )
                    VehicleDetailSpecRow(
                        label = strings.loggedServicesSummary,
                        value = strings.servicesCountAmount(serviceLogs.size, Formatters.formatRM(totalSpendRm))
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onEditCompliance,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(
                                text = strings.editReminders,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = onOpenSpecs,
                            colors = ButtonDefaults.buttonColors(containerColor = VerifiedTeal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(
                                text = strings.oemSpecs,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    OutlinedButton(
                        onClick = { showConfirmDelete = true },
                        border = BorderStroke(1.dp, AlertRedBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = AlertRedBg,
                            contentColor = AlertRedDark
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("remove_car_from_detail_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = strings.removeCarFromGarage,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.removeCarFromGarage,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }

    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = strings.removeCarFromGarage,
                    tint = AlertRed,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = strings.removeCarConfirmTitle(vehicle.plate),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = strings.removeCarConfirmBody(vehicle.model, vehicle.plate, serviceLogs.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDelete = false
                        onRemoveConfirmed()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlertRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("confirm_remove_car_button")
                ) {
                    Text(strings.removeCarConfirmAction)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showConfirmDelete = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun VehicleDetailSpecRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.9f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1.1f)
        )
    }
}
