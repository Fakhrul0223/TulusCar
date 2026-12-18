package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AppLanguage
import com.example.data.local.ServiceLogEntity
import com.example.data.local.VehicleEntity
import com.example.data.model.MalaysiaCarSpecs
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.IndigoTax
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.VerifiedTeal
import com.example.ui.theme.WarmAmber
import com.example.util.Formatters
import com.example.util.PdfDossierExporter
import java.io.File
import java.util.Calendar
import java.util.Date
import kotlin.math.max
import kotlin.math.roundToInt

private val BUCKET_ORDER = listOf(
    "Servicing" to DeepNavy,
    "Parts" to VerifiedTeal,
    "Tyres & Battery" to WarmAmber,
    "Tax & Insurance" to IndigoTax
)

private fun mapCategoryToBucket(category: String): String = when (category) {
    "Engine Oil & Filter" -> "Servicing"
    "Tyres & Alignment", "Battery" -> "Tyres & Battery"
    "Road Tax & Insurance" -> "Tax & Insurance"
    else -> "Parts"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesDossierScreen(
    vehicles: List<VehicleEntity>,
    activeVehicle: VehicleEntity?,
    logs: List<ServiceLogEntity>,
    isPro: Boolean,
    onPromptUpgrade: (String) -> Unit,
    onGoToGarage: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val availableVehicles = remember(vehicles, isPro) {
        if (isPro) vehicles else vehicles.take(1)
    }

    var filterVehicleId by remember(activeVehicle?.id, availableVehicles) {
        mutableStateOf(activeVehicle?.id ?: availableVehicles.firstOrNull()?.id ?: "all")
    }
    var filterExpanded by remember { mutableStateOf(false) }
    var showDossierPreview by remember { mutableStateOf(false) }

    val filteredLogs = remember(logs, filterVehicleId, availableVehicles) {
        logs.filter { log ->
            if (filterVehicleId == "all") {
                availableVehicles.any { it.id == log.vehicleId }
            } else {
                log.vehicleId == filterVehicleId
            }
        }.sortedByDescending { it.dateIso }
    }

    val nowCal = remember { Calendar.getInstance() }
    val currentMonth = nowCal.get(Calendar.MONTH)
    val currentYear = nowCal.get(Calendar.YEAR)

    val thisMonthSpend = remember(filteredLogs) {
        filteredLogs.filter { log ->
            val d = Formatters.parseIsoDate(log.dateIso)
            if (d != null) {
                val c = Calendar.getInstance().apply { time = d }
                c.get(Calendar.MONTH) == currentMonth && c.get(Calendar.YEAR) == currentYear
            } else false
        }.sumOf { it.costRm }
    }

    val ytdSpend = remember(filteredLogs) {
        filteredLogs.filter { log ->
            val d = Formatters.parseIsoDate(log.dateIso)
            if (d != null) {
                val c = Calendar.getInstance().apply { time = d }
                c.get(Calendar.YEAR) == currentYear
            } else false
        }.sumOf { it.costRm }
    }

    val totalSpend = remember(filteredLogs) { filteredLogs.sumOf { it.costRm } }

    val targetVehicle = availableVehicles.firstOrNull { it.id == filterVehicleId }
        ?: activeVehicle
        ?: availableVehicles.firstOrNull()

    val trackedKm = remember(filteredLogs, targetVehicle) {
        val mileages = filteredLogs.map { it.mileage }.filter { it > 0 }
        val minKm = mileages.minOrNull() ?: 0
        val maxKm = targetVehicle?.odometer ?: (mileages.maxOrNull() ?: 0)
        max(1000, if (maxKm - minKm > 0) maxKm - minKm else max(maxKm, 10000))
    }
    val costPerKm = totalSpend / trackedKm.toDouble()

    val bucketTotals = remember(filteredLogs) {
        val map = linkedMapOf(
            "Servicing" to 0.0,
            "Parts" to 0.0,
            "Tyres & Battery" to 0.0,
            "Tax & Insurance" to 0.0
        )
        filteredLogs.forEach { log ->
            val b = mapCategoryToBucket(log.category)
            map[b] = (map[b] ?: 0.0) + log.costRm
        }
        map
    }

    val filterLabel = if (filterVehicleId == "all") {
        strings.allGarageVehicles
    } else {
        targetVehicle?.let { "${it.plate} — ${it.model}" } ?: strings.selectVehicle
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header & Vehicle Filter
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DeepNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = strings.ownershipAnalytics,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF5EEAD4),
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = strings.expensesResaleValue,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = strings.ownershipAnalytics,
                            tint = Color(0xFF5EEAD4)
                        )
                    }

                    ExposedDropdownMenuBox(
                        expanded = filterExpanded,
                        onExpandedChange = { filterExpanded = !filterExpanded }
                    ) {
                        OutlinedTextField(
                            value = filterLabel,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = filterExpanded)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = VerifiedTeal,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = filterExpanded,
                            onDismissRequest = { filterExpanded = false }
                        ) {
                            availableVehicles.forEach { veh ->
                                DropdownMenuItem(
                                    text = { Text("${veh.plate} — ${veh.model}") },
                                    onClick = {
                                        filterVehicleId = veh.id
                                        filterExpanded = false
                                    }
                                )
                            }
                            if (availableVehicles.size > 1) {
                                DropdownMenuItem(
                                    text = { Text(strings.allGarageVehicles, fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        filterVehicleId = "all"
                                        filterExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (availableVehicles.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = strings.expensesEmptyTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = strings.expensesEmptySubtitle,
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
                                .testTag("expenses_empty_go_garage_button")
                        ) {
                            Text(strings.goToGarageAddCar, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3 Summary Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExpenseMetricCard(
                    label = strings.thisMonth,
                    value = Formatters.formatRM(thisMonthSpend),
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                ExpenseMetricCard(
                    label = strings.yearToDate,
                    value = Formatters.formatRM(ytdSpend),
                    valueColor = VerifiedTeal,
                    modifier = Modifier.weight(1f)
                )
                ExpenseMetricCard(
                    label = strings.costPerKm,
                    value = String.format(java.util.Locale.US, "RM %.2f", costPerKm),
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Donut Chart & Category Breakdown
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.spendBreakdownByCategory,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${strings.totalLabel}: ${Formatters.formatRM(totalSpend)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val trackArcColor = MaterialTheme.colorScheme.surfaceVariant
                        Box(
                            modifier = Modifier.size(110.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                                val stroke = Stroke(width = 24f, cap = StrokeCap.Butt)
                                drawArc(
                                    color = trackArcColor,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = stroke
                                )
                                if (totalSpend > 0.0) {
                                    var startAngle = -90f
                                    BUCKET_ORDER.forEach { (name, color) ->
                                        val valRm = bucketTotals[name] ?: 0.0
                                        if (valRm > 0.0) {
                                            val sweep = ((valRm / totalSpend) * 360.0).toFloat()
                                            drawArc(
                                                color = color,
                                                startAngle = startAngle,
                                                sweepAngle = sweep,
                                                useCenter = false,
                                                style = stroke
                                            )
                                            startAngle += sweep
                                        }
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = strings.recordsLabel,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = filteredLogs.size.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Category Bars
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BUCKET_ORDER.forEach { (name, color) ->
                                val valRm = bucketTotals[name] ?: 0.0
                                val pct = if (totalSpend > 0) ((valRm / totalSpend) * 100.0).roundToInt() else 0
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(color)
                                            )
                                            Text(
                                                text = strings.expenseBucketLabel(name),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Text(
                                            text = "${Formatters.formatRM(valRm)} ($pct%)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { pct / 100f },
                                        color = color,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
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
            }
        }

        // One-Tap PDF Resale Dossier CTA
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(DeepNavy, VerifiedTeal)))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = "PDF Resale Dossier",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (!isPro) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = "Pro feature",
                                                tint = Color.White,
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                        Text(
                                            text = strings.tulusProResaleTool,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = strings.boostResaleTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = strings.boostResaleSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (!isPro) {
                                    onPromptUpgrade(
                                        if (strings.appLanguage == AppLanguage.MS) {
                                            "Sijil Servis Jual Semula Sah (PDF) ialah ciri TulusCar Pro yang meningkatkan kepercayaan pembeli kereta terpakai."
                                        } else {
                                            "The Verified Resale Service Certificate (PDF) is a TulusCar Pro feature that boosts second-hand resale trust."
                                        }
                                    )
                                } else if (targetVehicle == null) {
                                    onGoToGarage()
                                } else {
                                    showDossierPreview = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = DeepNavy
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("generate_pdf_dossier_button")
                        ) {
                            if (!isPro) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = WarmAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = strings.generateResaleCertificate,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }

    // Dossier Preview & Print/PDF Modal
    if (showDossierPreview && targetVehicle != null) {
        val dossierLogs = remember(logs, targetVehicle.id) {
            logs.filter { it.vehicleId == targetVehicle.id }
                .sortedByDescending { it.dateIso }
        }
        val spec = remember(targetVehicle.specId) {
            MalaysiaCarSpecs.findById(targetVehicle.specId)
        }
        ResaleDossierPreviewDialog(
            vehicle = targetVehicle,
            spec = spec,
            logs = dossierLogs,
            onDismiss = { showDossierPreview = false },
            onPrintPdf = {
                PdfDossierExporter.printOrSavePdf(
                    context = context,
                    vehicle = targetVehicle,
                    spec = spec,
                    logs = dossierLogs
                )
            }
        )
    }
}

@Composable
private fun ExpenseMetricCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ResaleDossierPreviewDialog(
    vehicle: VehicleEntity,
    spec: com.example.data.model.CarSpec,
    logs: List<ServiceLogEntity>,
    onDismiss: () -> Unit,
    onPrintPdf: () -> Unit
) {
    val strings = LocalAppStrings.current
    val totalSpend = remember(logs) { logs.sumOf { it.costRm } }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler { onDismiss() }

        // Intentional white A4 paper sheet preview for official PDF export
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepNavy)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.resaleCertificateTitle(vehicle.plate),
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onPrintPdf,
                        colors = ButtonDefaults.buttonColors(containerColor = VerifiedTeal),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("print_save_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = strings.printSavePdf,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.printSavePdf, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close dossier preview",
                            tint = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = Color(0xFFFEFEFE),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, SlateBorder),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.tuluscar_logo_mark),
                                        contentDescription = strings.appName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(3.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = strings.appName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = DeepNavy
                                    )
                                    Text(
                                        text = strings.tagline,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VerifiedTeal
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = strings.vehicleHealthServiceDossier,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF334155)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Surface(
                                color = Color(0xFFECFDF5),
                                border = BorderStroke(1.dp, VerifiedTeal),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = strings.verifiedLogbook,
                                        tint = VerifiedTeal,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = strings.verifiedLogbook,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = VerifiedTeal
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${strings.generatedLabel}: ${Formatters.formatDateMY(Date())}",
                                fontSize = 10.sp,
                                color = SlateMuted
                            )
                        }
                    }

                    HorizontalDivider(thickness = 2.dp, color = DeepNavy)

                    Surface(
                        color = Color(0xFFF8FAFC),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.vehicleModelLabel, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = DeepNavy, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(vehicle.model, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = DeepNavy)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.plateYearLabel, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                                    Text("${vehicle.plate} (${vehicle.year})", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DeepNavy)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.verifiedOdometerLabel, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                                    Text(Formatters.formatKm(vehicle.odometer), fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VerifiedTeal)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.loggedInvestmentLabel, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                                    Text("${Formatters.formatRM(totalSpend)} (${logs.size})", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = DeepNavy)
                                }
                            }
                        }
                    }

                    Surface(
                        color = Color(0xFFF1F5F9),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${strings.oemSpecBaseline}: ${spec.engineCode} • ${spec.components.firstOrNull()?.value ?: ""}",
                            fontSize = 11.sp,
                            color = Color(0xFF334155),
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.verifiedMileageProgression,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepNavy
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            logs.sortedBy { it.mileage }.forEach { log ->
                                Surface(
                                    color = Color.White,
                                    border = BorderStroke(1.dp, SlateBorder),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                        Text(Formatters.formatKm(log.mileage), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepNavy)
                                        Text(Formatters.formatDateMY(log.dateIso), fontSize = 9.sp, color = SlateMuted)
                                    }
                                }
                            }
                            Surface(
                                color = Color(0xFFECFDF5),
                                border = BorderStroke(1.dp, VerifiedTeal),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                    Text(Formatters.formatKm(vehicle.odometer), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = VerifiedTeal)
                                    Text(strings.currentLabel, fontSize = 9.sp, color = VerifiedTeal)
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.itemizedServiceLedger,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepNavy
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, SlateBorder, RoundedCornerShape(10.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(DeepNavy)
                                    .padding(8.dp)
                            ) {
                                Text("Date", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text("Service", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.6f))
                                Text("Mileage", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                                Text("Cost", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                            }
                            logs.forEachIndexed { idx, log ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (idx % 2 == 0) Color.White else Color(0xFFF8FAFC))
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(Formatters.formatDateMY(log.dateIso), fontSize = 10.sp, color = SlateMuted, modifier = Modifier.weight(1f))
                                    Column(modifier = Modifier.weight(1.6f)) {
                                        Text(strings.categoryLabel(log.category), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DeepNavy)
                                        Text(strings.providerTypeLabel(log.providerType), fontSize = 9.sp, color = SlateMuted)
                                    }
                                    Text(Formatters.formatKm(log.mileage), fontSize = 10.sp, textAlign = TextAlign.End, color = DeepNavy, modifier = Modifier.weight(0.9f))
                                    Text(Formatters.formatRM(log.costRm), fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, color = DeepNavy, modifier = Modifier.weight(0.9f))
                                }
                            }
                        }
                    }

                    val withReceipts = logs.filter { !it.receiptPath.isNullOrBlank() && File(it.receiptPath).exists() }
                    if (withReceipts.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = strings.attachedOfficialReceipts,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepNavy
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                withReceipts.forEach { log ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, SlateBorder),
                                        color = Color(0xFFF8FAFC),
                                        modifier = Modifier.width(120.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(6.dp)) {
                                            AsyncImage(
                                                model = File(log.receiptPath!!),
                                                contentDescription = log.category,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(80.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = strings.categoryLabel(log.category),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DeepNavy,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = Formatters.formatDateMY(log.dateIso),
                                                fontSize = 8.sp,
                                                color = SlateMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
