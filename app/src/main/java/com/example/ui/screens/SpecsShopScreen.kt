package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.TireRepair
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CarSpec
import com.example.data.model.ComponentSpec
import com.example.data.model.MalaysiaCarSpecs
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBg
import com.example.ui.theme.AlertRedBorder
import com.example.ui.theme.AlertRedDark
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LazadaBlue
import com.example.ui.theme.ShopeeOrange
import com.example.ui.theme.ShopeeOrangeDark
import com.example.ui.theme.VerifiedGreenBg
import com.example.ui.theme.VerifiedGreenBorder
import com.example.ui.theme.VerifiedGreenDark
import com.example.ui.theme.VerifiedTeal
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberBg
import com.example.ui.theme.WarmAmberBorder
import com.example.ui.theme.WarmAmberDark
import com.example.util.Formatters
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpecsShopScreen(
    selectedSpecId: String,
    onSelectSpecId: (String) -> Unit,
    onOpenUrlMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current

    val allBrands = remember(MalaysiaCarSpecs.totalEntries) { MalaysiaCarSpecs.brands }
    val brandCounts = remember(MalaysiaCarSpecs.totalEntries) { MalaysiaCarSpecs.brandCounts }

    val car: CarSpec = remember(selectedSpecId, MalaysiaCarSpecs.totalEntries) {
        MalaysiaCarSpecs.findById(selectedSpecId)
    }

    var selectedBrand by remember { mutableStateOf<String?>("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var modelDropdownExpanded by remember { mutableStateOf(false) }

    val filteredModels = remember(selectedBrand, searchQuery, MalaysiaCarSpecs.totalEntries) {
        MalaysiaCarSpecs.search(searchQuery, selectedBrand)
    }

    // Keep displayed car aligned when user changes brand filter or search query
    LaunchedEffect(filteredModels) {
        if (filteredModels.isNotEmpty() && filteredModels.none { it.id == car.id }) {
            onSelectSpecId(filteredModels.first().id)
        }
    }

    val quoteCandidates = remember(car.id) {
        car.shoppableComponents.ifEmpty { car.components }
    }
    var quoteCompKey by remember(car.id) {
        mutableStateOf(quoteCandidates.first().key)
    }
    var quoteCompExpanded by remember { mutableStateOf(false) }
    var workshopQuoteText by remember { mutableStateOf("240") }

    val selectedComp = car.componentByKey(quoteCompKey)
    val onlineAvg = ((selectedComp.onlineMinRm + selectedComp.onlineMaxRm) / 2.0).roundToInt()
    val quoteVal = workshopQuoteText.toDoubleOrNull() ?: 0.0
    val diffRm = quoteVal - onlineAvg
    val markupPct = if (onlineAvg > 0) ((diffRm / onlineAvg) * 100.0).roundToInt() else 0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Deep Navy Brand + Search + Model Selector Header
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.workshopQuoteChecker,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF5EEAD4),
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = strings.oemSpecGuideTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = strings.databaseCoverageBadge(allBrands.size, MalaysiaCarSpecs.totalEntries),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                        }
                        Surface(
                            color = VerifiedTeal,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = strings.oemVerified,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = strings.oemVerified,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Search Bar across all 174 models & part numbers
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = strings.searchSpecsPlaceholder,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = strings.searchSpecsPlaceholder,
                                tint = DeepNavy.copy(alpha = 0.7f)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear search",
                                        tint = DeepNavy
                                    )
                                }
                            }
                        },
                        singleLine = true,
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
                            .fillMaxWidth()
                            .testTag("spec_search_input")
                    )

                    // Brand Filter Chips (All + 15 Brands)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            val isSelected = selectedBrand == "ALL"
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedBrand = "ALL" },
                                label = {
                                    Text(
                                        text = "${strings.allBrandsLabel} (${MalaysiaCarSpecs.totalEntries})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color.White.copy(alpha = 0.14f),
                                    labelColor = Color.White,
                                    selectedContainerColor = VerifiedTeal,
                                    selectedLabelColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = Color.White.copy(alpha = 0.25f),
                                    selectedBorderColor = VerifiedTeal
                                ),
                                modifier = Modifier.testTag("brand_chip_ALL")
                            )
                        }
                        items(allBrands, key = { it }) { brand ->
                            val isSelected = selectedBrand == brand
                            val count = brandCounts[brand] ?: 0
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedBrand = brand },
                                label = {
                                    Text(
                                        text = "$brand ($count)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color.White.copy(alpha = 0.14f),
                                    labelColor = Color.White,
                                    selectedContainerColor = VerifiedTeal,
                                    selectedLabelColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = Color.White.copy(alpha = 0.25f),
                                    selectedBorderColor = VerifiedTeal
                                ),
                                modifier = Modifier.testTag("brand_chip_$brand")
                            )
                        }
                    }

                    // Model Selector Dropdown (scoped by brand & search)
                    if (filteredModels.isEmpty()) {
                        Surface(
                            color = WarmAmberBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, WarmAmberBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.noMatchingModels,
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmAmberDark,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        ExposedDropdownMenuBox(
                            expanded = modelDropdownExpanded,
                            onExpandedChange = { modelDropdownExpanded = !modelDropdownExpanded }
                        ) {
                            OutlinedTextField(
                                value = car.name,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelDropdownExpanded)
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
                                    .testTag("spec_model_selector")
                            )
                            ExposedDropdownMenu(
                                expanded = modelDropdownExpanded,
                                onDismissRequest = { modelDropdownExpanded = false },
                                modifier = Modifier.heightIn(max = 360.dp)
                            ) {
                                filteredModels.forEach { model ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = "${model.make} ${model.shortName}",
                                                    fontSize = 13.sp,
                                                    fontWeight = if (model.id == car.id) FontWeight.ExtraBold else FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = buildString {
                                                        if (model.productionYears.isNotBlank()) {
                                                            append(model.productionYears).append(" • ")
                                                        }
                                                        append(model.engineCode)
                                                    },
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        },
                                        onClick = {
                                            onSelectSpecId(model.id)
                                            modelDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Engine: ${car.engineCode}",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.widthIn(min = 8.dp))
                        Text(
                            text = "Interval: ${Formatters.formatKm(car.serviceIntervalKm)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF5EEAD4)
                        )
                    }
                }
            }
        }

        // Interactive Workshop Quote vs Official Online Price Calculator
        if (selectedComp.onlineMaxRm > 0) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Calculate,
                                    contentDescription = strings.compareQuoteTitle,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = strings.compareQuoteTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = strings.compareQuoteSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ExposedDropdownMenuBox(
                                expanded = quoteCompExpanded,
                                onExpandedChange = { quoteCompExpanded = !quoteCompExpanded },
                                modifier = Modifier.weight(1.1f)
                            ) {
                                OutlinedTextField(
                                    value = selectedComp.shortLabel,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(strings.componentLabel, fontSize = 11.sp) },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = quoteCompExpanded)
                                    },
                                    singleLine = true,
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = quoteCompExpanded,
                                    onDismissRequest = { quoteCompExpanded = false }
                                ) {
                                    quoteCandidates.forEach { comp ->
                                        DropdownMenuItem(
                                            text = { Text(comp.shortLabel) },
                                            onClick = {
                                                quoteCompKey = comp.key
                                                quoteCompExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = workshopQuoteText,
                                onValueChange = { input ->
                                    workshopQuoteText = input.filter { it.isDigit() || it == '.' }
                                },
                                label = { Text(strings.quoteRmLabel, fontSize = 11.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .testTag("workshop_quote_input")
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = strings.officialStoreBenchmark,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "RM ${selectedComp.onlineMinRm}–${selectedComp.onlineMaxRm} (Avg RM $onlineAvg)",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = VerifiedTeal
                                    )
                                }

                                val isHighMarkup = diffRm > onlineAvg * 0.45
                                val isModerateMarkup = !isHighMarkup && diffRm > 25

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = strings.diffVsOnlineAvg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val diffLabel = if (diffRm >= 0) {
                                        "+${Formatters.formatRM(diffRm)}"
                                    } else {
                                        "-${Formatters.formatRM(abs(diffRm))}"
                                    }
                                    val pctLabel = if (markupPct > 0) "+$markupPct%" else "$markupPct%"
                                    Text(
                                        text = "$diffLabel ($pctLabel)",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = when {
                                            isHighMarkup -> AlertRed
                                            isModerateMarkup -> WarmAmber
                                            else -> VerifiedTeal
                                        }
                                    )
                                }

                                val alertBg = when {
                                    isHighMarkup -> AlertRedBg
                                    isModerateMarkup -> WarmAmberBg
                                    else -> VerifiedGreenBg
                                }
                                val alertBorder = when {
                                    isHighMarkup -> AlertRedBorder
                                    isModerateMarkup -> WarmAmberBorder
                                    else -> VerifiedGreenBorder
                                }
                                val alertTextColor = when {
                                    isHighMarkup -> AlertRedDark
                                    isModerateMarkup -> WarmAmberDark
                                    else -> VerifiedGreenDark
                                }

                                Surface(
                                    color = alertBg,
                                    border = BorderStroke(1.dp, alertBorder),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isHighMarkup || isModerateMarkup) {
                                                Icons.Default.Warning
                                            } else {
                                                Icons.Default.CheckCircle
                                            },
                                            contentDescription = null,
                                            tint = when {
                                                isHighMarkup -> AlertRed
                                                isModerateMarkup -> WarmAmber
                                                else -> VerifiedTeal
                                            },
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isHighMarkup) {
                                                strings.highMarkupAdvisory(Formatters.formatRM(max(0.0, diffRm - 30.0)))
                                            } else if (isModerateMarkup) {
                                                strings.moderateMarkupAdvisory
                                            } else {
                                                strings.fairPriceAdvisory
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = alertTextColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section Header
        item {
            Text(
                text = strings.oemSpecsSectionHeader,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Component Spec Cards
        items(car.components, key = { "${car.id}_${it.key}" }) { comp ->
            ComponentSpecCard(
                comp = comp,
                onOpenUrl = { url ->
                    openExternalUrl(context, url, strings.appLanguage == com.example.data.local.AppLanguage.MS, onOpenUrlMessage)
                }
            )
        }

        // Official Reference Sources (from JSON `source_urls`)
        if (car.sourceUrls.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.officialSourcesTitle,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        car.sourceUrls.forEach { url ->
                            val host = remember(url) {
                                runCatching { Uri.parse(url).host?.removePrefix("www.") ?: url }
                                    .getOrDefault(url)
                            }
                            Surface(
                                onClick = {
                                    openExternalUrl(context, url, strings.appLanguage == com.example.data.local.AppLanguage.MS, onOpenUrlMessage)
                                },
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = host,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = url,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = "Open source",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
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

@Composable
private fun ComponentSpecCard(
    comp: ComponentSpec,
    onOpenUrl: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val icon: ImageVector = when (comp.key) {
        "engineOil" -> Icons.Default.Opacity
        "oilFilter" -> Icons.Default.FilterAlt
        "airFilter" -> Icons.Default.Air
        "cabinFilter" -> Icons.Default.AcUnit
        "battery" -> Icons.Default.BatteryChargingFull
        "tyres" -> Icons.Default.TireRepair
        "sparkPlug" -> Icons.Default.ElectricBolt
        "frontBrakePad", "rearBrakePad" -> Icons.Default.DirectionsCar
        "transmissionFluid" -> Icons.Default.Settings
        "coolant" -> Icons.Default.Thermostat
        "fuelFilter" -> Icons.Default.LocalGasStation
        "brakeFluid", "wipers" -> Icons.Default.WaterDrop
        "timingSystem" -> Icons.Default.Schedule
        else -> Icons.Default.Build
    }
    val links = remember(comp.searchQuery) {
        MalaysiaCarSpecs.buildEcommerceLinks(comp.searchQuery)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = comp.label,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = comp.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = comp.value,
                            fontFamily = if (comp.key == "oilFilter" || comp.key.contains("Filter") || comp.key.contains("BrakePad")) {
                                JetBrainsMonoFamily
                            } else {
                                MaterialTheme.typography.titleSmall.fontFamily
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = comp.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (comp.onlineMaxRm > 0) {
                    Spacer(modifier = Modifier.widthIn(min = 8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = strings.estOnline,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "RM ${comp.onlineMinRm}–${comp.onlineMaxRm}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = VerifiedTeal
                        )
                    }
                }
            }

            if (comp.shoppable) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = VerifiedTeal.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = strings.verifiedOfficialStore,
                                tint = VerifiedTeal,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = strings.verifiedOfficialStore,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = VerifiedTeal
                            )
                        }
                    }
                    Text(
                        text = strings.buyAuthenticSpec,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OfficialStoreButton(
                        label = "Shopee Mall",
                        bgColor = ShopeeOrange.copy(alpha = 0.12f),
                        borderColor = ShopeeOrange.copy(alpha = 0.35f),
                        textColor = ShopeeOrangeDark,
                        onClick = { onOpenUrl(links.shopeeUrl) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shopee_${comp.key}")
                    )
                    OfficialStoreButton(
                        label = "LazMall",
                        bgColor = LazadaBlue.copy(alpha = 0.12f),
                        borderColor = LazadaBlue.copy(alpha = 0.3f),
                        textColor = MaterialTheme.colorScheme.primary,
                        onClick = { onOpenUrl(links.lazadaUrl) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lazmall_${comp.key}")
                    )
                    OfficialStoreButton(
                        label = "TikTok Shop",
                        bgColor = MaterialTheme.colorScheme.surfaceVariant,
                        borderColor = MaterialTheme.colorScheme.outline,
                        textColor = MaterialTheme.colorScheme.onSurface,
                        onClick = { onOpenUrl(links.tiktokUrl) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tiktok_${comp.key}")
                    )
                }
            }
        }
    }
}

@Composable
private fun OfficialStoreButton(
    label: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1
            )
            Spacer(modifier = Modifier.widthIn(min = 3.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open $label",
                tint = textColor,
                modifier = Modifier.size(11.dp)
            )
        }
    }
}

private fun openExternalUrl(
    context: Context,
    rawUrl: String,
    isMs: Boolean,
    onMessage: (String) -> Unit
) {
    val normalizedUrl = rawUrl.trim().let {
        if (it.startsWith("http://") || it.startsWith("https://")) it else "https://$it"
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalizedUrl)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(intent)
    }.onFailure {
        onMessage(
            if (isMs) {
                "Tiada pelayar atau aplikasi ditemui untuk membuka pautan ini."
            } else {
                "No browser or app found on this device to open the store link."
            }
        )
    }
}
