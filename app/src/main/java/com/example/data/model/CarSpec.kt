package com.example.data.model

import android.content.Context
import android.net.Uri
import java.io.InputStream
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

data class ComponentSpec(
    val key: String,
    val label: String,
    val shortLabel: String,
    val value: String,
    val note: String,
    val onlineMinRm: Int,
    val onlineMaxRm: Int,
    val searchQuery: String,
    val shoppable: Boolean = true
)

data class CarSpec(
    val id: String,
    val make: String,
    val name: String,
    val shortName: String,
    val productionYears: String,
    val engineCode: String,
    val serviceIntervalKm: Int,
    val components: List<ComponentSpec>,
    val sourceUrls: List<String> = emptyList(),
    val isEv: Boolean = false
) {
    fun componentByKey(key: String): ComponentSpec =
        components.firstOrNull { it.key == key }
            ?: components.firstOrNull { it.shoppable }
            ?: components.first()

    val shoppableComponents: List<ComponentSpec>
        get() = components.filter { it.shoppable }
}

data class EcommerceLinks(
    val shopeeUrl: String,
    val lazadaUrl: String,
    val tiktokUrl: String
)

object MalaysiaCarSpecs {
    const val ASSET_FILE_NAME = "tuluscar_malaysia_car_parts_oil_specs_9cf36ec9.json"

    @Volatile
    private var loadedFromJson: List<CarSpec>? = null

    @Volatile
    private var lastUpdatedDate: String = "2026-12-11"

    val all: List<CarSpec>
        get() = loadedFromJson ?: fallbackSpecs

    val brands: List<String>
        get() = all.map { it.make }.distinct()

    val brandCounts: Map<String, Int>
        get() = all.groupingBy { it.make }.eachCount()

    val totalEntries: Int
        get() = all.size

    val lastUpdated: String
        get() = lastUpdatedDate

    @Synchronized
    fun initialize(context: Context) {
        if (loadedFromJson != null) return
        runCatching {
            context.assets.open(ASSET_FILE_NAME).use { stream ->
                loadFromStream(stream)
            }
        }
    }

    @Synchronized
    fun loadFromStream(inputStream: InputStream): List<CarSpec> {
        val rawJson = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val parsed = parseDatabaseJson(rawJson)
        if (parsed.isNotEmpty()) {
            loadedFromJson = parsed
        }
        return all
    }

    fun forBrand(brand: String?): List<CarSpec> {
        if (brand.isNullOrBlank() || brand == "ALL") return all
        return all.filter { it.make.equals(brand, ignoreCase = true) }
    }

    fun search(query: String, brand: String? = null): List<CarSpec> {
        val scoped = forBrand(brand)
        val trimmed = query.trim()
        if (trimmed.isBlank()) return scoped
        val terms = trimmed.lowercase(Locale.ROOT).split(Regex("\\s+")).filter { it.isNotBlank() }
        return scoped.filter { spec ->
            val searchable = buildString {
                append(spec.make).append(' ')
                append(spec.name).append(' ')
                append(spec.shortName).append(' ')
                append(spec.productionYears).append(' ')
                append(spec.engineCode).append(' ')
                spec.components.forEach { c ->
                    append(c.value).append(' ')
                    append(c.note).append(' ')
                }
            }.lowercase(Locale.ROOT)
            terms.all { term -> searchable.contains(term) }
        }
    }

    fun findById(id: String): CarSpec {
        val list = all
        list.firstOrNull { it.id == id }?.let { return it }
        val alias = legacyIdAliases[id]
        if (alias != null) {
            list.firstOrNull { it.id == alias }?.let { return it }
        }
        return list.firstOrNull { it.id == "myvi-g3" } ?: list.first()
    }

    fun sanitizeSearchQuery(raw: String): String {
        val cleaned = raw
            .replace("•", " ")
            .replace(Regex("""[()\[\]{}/~,]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
        return cleaned.take(64).ifBlank { "Perodua OEM Parts" }
    }

    fun buildEcommerceLinks(query: String): EcommerceLinks {
        val cleanQuery = sanitizeSearchQuery(query)
        val encoded = URLEncoder.encode(cleanQuery, StandardCharsets.UTF_8.name())
            .replace("+", "%20")
        return EcommerceLinks(
            shopeeUrl = "https://shopee.com.my/search?keyword=$encoded",
            lazadaUrl = "https://www.lazada.com.my/catalog/?q=$encoded",
            tiktokUrl = "https://www.tiktok.com/search?q=$encoded"
        )
    }

    private fun parseDatabaseJson(rawJson: String): List<CarSpec> {
        val root = SimpleJsonParser(rawJson).parse() as? Map<*, *> ?: return emptyList()
        val metadata = root["metadata"] as? Map<*, *>
        if (metadata != null) {
            val updated = metadata.str("last_updated")
            if (!updated.isNullOrBlank()) lastUpdatedDate = updated
        }
        val brandsObj = root["brands"] as? Map<*, *> ?: return emptyList()
        val result = mutableListOf<CarSpec>()
        val usedIds = mutableSetOf<String>()

        for ((brandKeyAny, listAny) in brandsObj) {
            val brandKey = brandKeyAny?.toString() ?: continue
            val entries = listAny as? List<*> ?: continue
            for (item in entries) {
                val obj = item as? Map<*, *> ?: continue
                result.add(parseVehicleEntry(brandKey, obj, usedIds))
            }
        }
        return result
    }

    private fun parseVehicleEntry(
        brandKey: String,
        obj: Map<*, *>,
        usedIds: MutableSet<String>
    ): CarSpec {
        val brand = obj.str("brand") ?: brandKey
        val model = obj.str("model") ?: "Model"
        val generation = obj.str("generation")
        val variant = obj.str("variant")
        val productionYears = obj.str("production_years") ?: ""
        val engineCode = obj.str("engine_code") ?: "Standard"

        val baseModelTitle = buildCleanModelTitle(brand, model, generation, variant)
        val displayName = buildString {
            append(brand).append(' ').append(baseModelTitle)
            if (productionYears.isNotBlank()) {
                append(" (").append(productionYears).append(')')
            }
        }
        val shortName = baseModelTitle

        val id = resolveVehicleId(
            brand = brand,
            model = model,
            generation = generation,
            variant = variant,
            years = productionYears,
            usedIds = usedIds
        )

        val cleanModelKeyword = baseModelTitle
            .substringBefore("•")
            .substringBefore("(")
            .replace("/", " ")
            .replace(Regex("""\s+"""), " ")
            .trim()

        val engineOilObj = obj["engine_oil"] as? Map<*, *>
        val viscosity = engineOilObj?.str("viscosity") ?: "5W-30"
        val grade = engineOilObj?.str("grade") ?: "API SN / SP"
        val capacityRaw = engineOilObj?.flexStr("capacity_with_filter_liters")
        val serviceIntervalText = engineOilObj?.str("service_interval") ?: "10,000 km / 6 months"
        val oemOilCode = engineOilObj?.str("oem_oil_code")
        val intervalKm = extractServiceIntervalKm(serviceIntervalText)
        val isEv = viscosity.contains("N/A", ignoreCase = true) ||
            viscosity.contains("(EV)", ignoreCase = true) ||
            engineCode.contains("BEV", ignoreCase = true) ||
            engineCode.contains("Electric Motor", ignoreCase = true)

        val tier = brandTierFor(brand)
        val partsObj = (obj["oem_parts"] as? Map<*, *>) ?: emptyMap<String, Any?>()
        val components = mutableListOf<ComponentSpec>()

        // 1. Engine Oil
        if (isEv) {
            components.add(
                ComponentSpec(
                    key = "engineOil",
                    label = "Powertrain & Service Interval",
                    shortLabel = "EV Powertrain",
                    value = "Electric Motor (No Engine Oil Required)",
                    note = "Interval: $serviceIntervalText",
                    onlineMinRm = 0,
                    onlineMaxRm = 0,
                    searchQuery = "$brand $cleanModelKeyword EV maintenance",
                    shoppable = false
                )
            )
        } else {
            val capSuffix = formatOilCapacity(capacityRaw)
            val oilValue = if (capSuffix.isNotBlank()) "$viscosity — $capSuffix" else viscosity
            val oilNote = buildString {
                append("Grade: ").append(grade)
                append(" • ").append(serviceIntervalText)
                if (!oemOilCode.isNullOrBlank()) {
                    append(" • OEM: ").append(oemOilCode)
                }
            }
            val (oilMin, oilMax) = priceRangeFor("engineOil", tier)
            val primaryViscosity = viscosity.substringBefore("/").substringBefore("(").trim()
            components.add(
                ComponentSpec(
                    key = "engineOil",
                    label = "Engine Oil Viscosity & Capacity",
                    shortLabel = "Engine Oil",
                    value = oilValue,
                    note = oilNote,
                    onlineMinRm = oilMin,
                    onlineMaxRm = oilMax,
                    searchQuery = "$brand Engine Oil $primaryViscosity"
                )
            )
        }

        // 2. Oil Filter
        partsObj.str("oil_filter")?.let { oilFilter ->
            if (!oilFilter.isNotApplicable()) {
                val (min, max) = priceRangeFor("oilFilter", tier)
                components.add(
                    ComponentSpec(
                        key = "oilFilter",
                        label = "Oil Filter Part Code",
                        shortLabel = "Oil Filter",
                        value = oilFilter,
                        note = "Engine: $engineCode. Verify seal & thread before install.",
                        onlineMinRm = min,
                        onlineMaxRm = max,
                        searchQuery = "$brand Oil Filter ${extractPrimaryPartCode(oilFilter)}"
                    )
                )
            }
        }

        // 3. Battery 12V
        partsObj.str("battery_12v")?.let { battery ->
            if (!battery.isNotApplicable()) {
                val (min, max) = priceRangeFor("battery", tier)
                components.add(
                    ComponentSpec(
                        key = "battery",
                        label = "12V Battery Specification",
                        shortLabel = "Battery",
                        value = battery,
                        note = "Verify terminal polarity & EFB/AGM spec if equipped with start-stop.",
                        onlineMinRm = min,
                        onlineMaxRm = max,
                        searchQuery = "$brand $cleanModelKeyword Battery ${extractPrimaryPartCode(battery)}"
                    )
                )
            }
        }

        // 4. Air Filter
        partsObj.str("air_filter")?.let { airFilter ->
            if (!airFilter.isNotApplicable()) {
                val (min, max) = priceRangeFor("airFilter", tier)
                components.add(
                    ComponentSpec(
                        key = "airFilter",
                        label = "Engine Air Filter",
                        shortLabel = "Air Filter",
                        value = airFilter,
                        note = "Inspect every 10,000 km; replace every 20,000–40,000 km.",
                        onlineMinRm = min,
                        onlineMaxRm = max,
                        searchQuery = "$brand Air Filter ${extractPrimaryPartCode(airFilter)} Original"
                    )
                )
            }
        }

        // 5. Cabin Filter
        partsObj.str("cabin_filter")?.let { cabinFilter ->
            val isNoFactory = cabinFilter.startsWith("N/A", ignoreCase = true)
            val (min, max) = priceRangeFor("cabinFilter", tier)
            components.add(
                ComponentSpec(
                    key = "cabinFilter",
                    label = "Aircond Cabin Filter",
                    shortLabel = "Cabin Filter",
                    value = cabinFilter,
                    note = if (isNoFactory) {
                        "No standard factory cabin filter unless retrofitted."
                    } else {
                        "Recommended replacement every 10,000–15,000 km for tropical Malaysia."
                    },
                    onlineMinRm = if (isNoFactory) 0 else min,
                    onlineMaxRm = if (isNoFactory) 0 else max,
                    searchQuery = "$brand Cabin Filter ${extractPrimaryPartCode(cabinFilter)}",
                    shoppable = !isNoFactory
                )
            )
        }

        // 6. Spark Plug / Glow Plug
        val plugRaw = partsObj.str("spark_plug") ?: partsObj.str("glow_plug")
        val isGlowPlug = partsObj.str("spark_plug") == null && partsObj.str("glow_plug") != null
        if (plugRaw != null && !plugRaw.isNotApplicable()) {
            val (min, max) = priceRangeFor(if (isGlowPlug) "glowPlug" else "sparkPlug", tier)
            components.add(
                ComponentSpec(
                    key = "sparkPlug",
                    label = if (isGlowPlug) "Diesel Glow Plug Spec" else "Spark Plug OEM Spec",
                    shortLabel = if (isGlowPlug) "Glow Plug" else "Spark Plug",
                    value = plugRaw,
                    note = if (isGlowPlug) {
                        "Common-rail diesel glow plug. Replace as matched set if hard starting."
                    } else {
                        "Copper plugs ~20,000 km; Iridium/Platinum ~60,000–100,000 km."
                    },
                    onlineMinRm = min,
                    onlineMaxRm = max,
                    searchQuery = "$brand ${if (isGlowPlug) "Glow Plug" else "Spark Plug"} ${extractPrimaryPartCode(plugRaw)} Original"
                )
            )
        }

        // 7. Front & Rear Brake Pads + Sensors
        val sensorObj = partsObj["brake_pad_sensor"] as? Map<*, *>
        val frontSensor = sensorObj?.str("front")
        val rearSensor = sensorObj?.str("rear")

        partsObj.str("front_brake_pad")?.let { frontPad ->
            if (!frontPad.isNotApplicable()) {
                val (min, max) = priceRangeFor("frontBrakePad", tier)
                val note = if (!frontSensor.isNullOrBlank()) {
                    "Front wear sensor: $frontSensor. Confirm chassis/VIN for sport brake trim."
                } else {
                    "Front axle set. Inspect thickness every 10,000 km."
                }
                components.add(
                    ComponentSpec(
                        key = "frontBrakePad",
                        label = "Front Brake Pad OEM",
                        shortLabel = "Front Brakes",
                        value = frontPad,
                        note = note,
                        onlineMinRm = min,
                        onlineMaxRm = max,
                        searchQuery = "$brand Front Brake Pad ${extractPrimaryPartCode(frontPad)} Original"
                    )
                )
            }
        }

        val rearBrake = partsObj.str("rear_brake_pad_or_shoe")
            ?: partsObj.str("brake_pads_or_shoes_rear")
        if (rearBrake != null && !rearBrake.isNotApplicable()) {
            val (min, max) = priceRangeFor("rearBrakePad", tier)
            val note = if (!rearSensor.isNullOrBlank()) {
                "Rear wear sensor: $rearSensor. Confirm rear disc/drum variant."
            } else {
                "Rear axle brake pad / drum shoe specification."
            }
            components.add(
                ComponentSpec(
                    key = "rearBrakePad",
                    label = "Rear Brake Pad / Shoe",
                    shortLabel = "Rear Brakes",
                    value = rearBrake,
                    note = note,
                    onlineMinRm = min,
                    onlineMaxRm = max,
                    searchQuery = "$brand Rear Brake ${extractPrimaryPartCode(rearBrake)}"
                )
            )
        }

        // 8. Transmission Fluid (polymorphic: String or Map)
        formatPolymorphicFluid(partsObj["transmission_fluid"])?.let { (mainVal, noteVal) ->
            val (min, max) = priceRangeFor("transmissionFluid", tier)
            components.add(
                ComponentSpec(
                    key = "transmissionFluid",
                    label = "Transmission / Gearbox Fluid",
                    shortLabel = "Gearbox Oil",
                    value = mainVal,
                    note = noteVal.ifBlank { "Use exact OEM ATF/CVTF/DCT specification only." },
                    onlineMinRm = min,
                    onlineMaxRm = max,
                    searchQuery = "$brand Transmission Fluid ${extractPrimaryPartCode(mainVal)} Original"
                )
            )
        }

        // 9. Coolant (polymorphic: String or Map)
        formatPolymorphicFluid(partsObj["coolant"])?.let { (mainVal, noteVal) ->
            val (min, max) = priceRangeFor("coolant", tier)
            components.add(
                ComponentSpec(
                    key = "coolant",
                    label = "Radiator / Inverter Coolant",
                    shortLabel = "Coolant",
                    value = mainVal,
                    note = noteVal.ifBlank { "Do not mix coolant chemistries; flush as scheduled." },
                    onlineMinRm = min,
                    onlineMaxRm = max,
                    searchQuery = "$brand Genuine Coolant ${extractPrimaryPartCode(mainVal)}"
                )
            )
        }

        // 10. Wipers (polymorphic: String, Map, or null)
        formatWiperSpec(partsObj["wiper_size_inches"])?.let { (wiperVal, wiperNote) ->
            val (min, max) = priceRangeFor("wipers", tier)
            components.add(
                ComponentSpec(
                    key = "wipers",
                    label = "Wiper Blade Sizes",
                    shortLabel = "Wipers",
                    value = wiperVal,
                    note = wiperNote,
                    onlineMinRm = min,
                    onlineMaxRm = max,
                    searchQuery = "Bosch Wiper $brand $cleanModelKeyword"
                )
            )
        }

        // 11. Fuel Filter (if specified)
        partsObj.str("fuel_filter")?.let { fuelFilter ->
            if (!fuelFilter.isNotApplicable()) {
                val inTank = fuelFilter.contains("dalam tangki", ignoreCase = true) ||
                    fuelFilter.contains("in-tank", ignoreCase = true)
                val (min, max) = priceRangeFor("fuelFilter", tier)
                components.add(
                    ComponentSpec(
                        key = "fuelFilter",
                        label = "Fuel Filter",
                        shortLabel = "Fuel Filter",
                        value = fuelFilter,
                        note = if (inTank) "Lifetime / in-tank assembly unless fuel pressure drops." else "Replace periodically to protect injectors/pump.",
                        onlineMinRm = if (inTank) 0 else min,
                        onlineMaxRm = if (inTank) 0 else max,
                        searchQuery = "$brand Fuel Filter ${extractPrimaryPartCode(fuelFilter)}",
                        shoppable = !inTank
                    )
                )
            }
        }

        // 12. Brake Fluid (if specified)
        partsObj.str("brake_fluid")?.let { brakeFluid ->
            if (!brakeFluid.isNotApplicable()) {
                val (min, max) = priceRangeFor("brakeFluid", tier)
                components.add(
                    ComponentSpec(
                        key = "brakeFluid",
                        label = "Brake Fluid",
                        shortLabel = "Brake Fluid",
                        value = brakeFluid,
                        note = "Bleed/flush every 2 years or 40,000 km.",
                        onlineMinRm = min,
                        onlineMaxRm = max,
                        searchQuery = "$brand Brake Fluid ${extractPrimaryPartCode(brakeFluid)}"
                    )
                )
            }
        }

        // 13. Timing System
        partsObj.str("timing_system")?.let { timing ->
            if (!timing.isNotApplicable()) {
                val isBelt = timing.contains("belt", ignoreCase = true) || timing.contains("sawat", ignoreCase = true)
                val (min, max) = priceRangeFor("timingSystem", tier)
                components.add(
                    ComponentSpec(
                        key = "timingSystem",
                        label = "Timing System",
                        shortLabel = "Timing",
                        value = timing,
                        note = if (isBelt) "Replace belt kit + water pump/tensioner strictly on schedule." else "Timing chain lasts engine life with timely oil changes.",
                        onlineMinRm = if (isBelt) min else 0,
                        onlineMaxRm = if (isBelt) max else 0,
                        searchQuery = "$brand $cleanModelKeyword Timing Belt Kit",
                        shoppable = isBelt
                    )
                )
            }
        }

        val sourceUrls = (obj["source_urls"] as? List<*>)
            ?.mapNotNull { it?.toString()?.trim()?.takeIf { url -> url.startsWith("http") } }
            ?: emptyList()

        return CarSpec(
            id = id,
            make = brand,
            name = displayName,
            shortName = shortName,
            productionYears = productionYears,
            engineCode = engineCode,
            serviceIntervalKm = intervalKm,
            components = components,
            sourceUrls = sourceUrls,
            isEv = isEv
        )
    }

    private fun buildCleanModelTitle(
        brand: String,
        model: String,
        generation: String?,
        variant: String?
    ): String {
        val strippedModel = if (model.startsWith("$brand ", ignoreCase = true)) {
            model.substring(brand.length).trim()
        } else {
            model.trim()
        }
        return buildString {
            append(strippedModel)
            if (!generation.isNullOrBlank()) {
                append(' ').append(generation.trim())
            }
            if (!variant.isNullOrBlank()) {
                append(" • ").append(variant.trim())
            }
        }
    }

    private fun resolveVehicleId(
        brand: String,
        model: String,
        generation: String?,
        variant: String?,
        years: String,
        usedIds: MutableSet<String>
    ): String {
        val legacyPreferred = when {
            brand == "Perodua" && model.contains("Myvi Gen 3", ignoreCase = true) -> "myvi-g3"
            brand == "Perodua" && model.contains("Myvi Gen 2", ignoreCase = true) -> "myvi-g2"
            brand == "Perodua" && model.contains("Axia Gen 2", ignoreCase = true) -> "axia-2023"
            brand == "Perodua" && model.contains("Bezza", ignoreCase = true) -> "bezza-2025"
            brand == "Proton" && model.contains("Saga VVT", ignoreCase = true) -> "saga-mc2"
            brand == "Proton" && model.contains("Exora", ignoreCase = true) -> "exora-turbo"
            brand == "Toyota" && model.equals("Vios", ignoreCase = true) &&
                generation?.contains("NCP93", ignoreCase = true) == true -> "vios-ncp93"
            else -> null
        }
        if (legacyPreferred != null && usedIds.add(legacyPreferred)) {
            return legacyPreferred
        }
        val slugBase = listOfNotNull(brand, model, generation, variant, years)
            .joinToString("-")
            .lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .take(64)
            .ifBlank { "car" }
        var candidate = slugBase
        var counter = 2
        while (!usedIds.add(candidate)) {
            candidate = "$slugBase-$counter"
            counter++
        }
        return candidate
    }

    private fun formatOilCapacity(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val trimmed = raw.trim()
        return if (trimmed.all { it.isDigit() || it == '.' }) {
            "$trimmed Litres"
        } else if (trimmed.endsWith("L", ignoreCase = true)) {
            trimmed
        } else {
            "$trimmed L"
        }
    }

    private fun extractServiceIntervalKm(intervalText: String): Int {
        val regex = Regex("""(\d{1,3}(?:,\d{3})+|\d{4,5})\s*km""", RegexOption.IGNORE_CASE)
        val matches = regex.findAll(intervalText).mapNotNull {
            it.groupValues[1].replace(",", "").toIntOrNull()
        }.toList()
        return matches.firstOrNull { it in 3000..30000 } ?: 10000
    }

    private fun formatPolymorphicFluid(raw: Any?): Pair<String, String>? {
        return when (raw) {
            is Map<*, *> -> {
                val jenis = raw.str("jenis") ?: return null
                val cap = raw.flexStr("kapasiti_liter")
                val interval = raw.str("selang_tukar")
                val note = buildString {
                    if (!cap.isNullOrBlank()) append("Capacity: ").append(cap).append(" L")
                    if (!interval.isNullOrBlank()) {
                        if (isNotEmpty()) append(" • ")
                        append("Interval: ").append(interval)
                    }
                }
                jenis to note
            }
            is String -> {
                val trimmed = raw.trim()
                if (trimmed.isBlank() || trimmed == "null" || trimmed.isNotApplicable()) null
                else trimmed to ""
            }
            else -> null
        }
    }

    private fun formatWiperSpec(raw: Any?): Pair<String, String>? {
        return when (raw) {
            is Map<*, *> -> {
                val driver = raw.flexStr("driver")
                val passenger = raw.flexStr("passenger")
                val rear = raw.flexStr("rear")
                val noteExtra = raw.str("note")
                if (driver != null || passenger != null) {
                    val main = buildString {
                        if (!driver.isNullOrBlank()) append(formatInch(driver)).append(" (Driver)")
                        if (!passenger.isNullOrBlank()) {
                            if (isNotEmpty()) append(" + ")
                            append(formatInch(passenger)).append(" (Passenger)")
                        }
                    }
                    val note = buildString {
                        if (!rear.isNullOrBlank()) append("Rear wiper: ${formatInch(rear)}.")
                        if (!noteExtra.isNullOrBlank()) {
                            if (isNotEmpty()) append(' ')
                            append(noteExtra)
                        }
                        if (isEmpty()) append("Check U-hook vs push-button/pinch-tab adapter.")
                    }
                    main to note
                } else {
                    val pairs = mutableListOf<String>()
                    for ((kAny, _) in raw) {
                        val k = kAny?.toString() ?: continue
                        if (k == "note") continue
                        raw.flexStr(k)?.let { v -> pairs.add("$k: $v") }
                    }
                    if (pairs.isEmpty()) null
                    else pairs.joinToString(" | ") to (noteExtra ?: "Verify generation wiper hook type.")
                }
            }
            is String -> {
                val trimmed = raw.trim()
                if (trimmed.isBlank() || trimmed == "null" || trimmed.isNotApplicable()) null
                else trimmed to "Verify hook/connector type before purchasing."
            }
            else -> null
        }
    }

    private fun formatInch(raw: String): String {
        val trimmed = raw.trim()
        return if (trimmed.all { it.isDigit() }) "$trimmed\"" else trimmed
    }

    private fun extractPrimaryPartCode(raw: String): String {
        val codeRegex = Regex("""[A-Z0-9]{4,}(?:-[A-Z0-9]+)+|\b[A-Z]{2,5}\d{2,}[A-Z0-9]*\b|\b\d{5,}\b""")
        val found = codeRegex.find(raw)?.value
        return found ?: raw.substringBefore("(").substringBefore("/").trim().take(32)
    }

    private enum class BrandTier { NATIONAL, MAINSTREAM_IMPORT, CONTINENTAL }

    private fun brandTierFor(brand: String): BrandTier = when (brand) {
        "Perodua", "Proton" -> BrandTier.NATIONAL
        "BMW", "Mercedes-Benz", "Volkswagen" -> BrandTier.CONTINENTAL
        else -> BrandTier.MAINSTREAM_IMPORT
    }

    private fun priceRangeFor(key: String, tier: BrandTier): Pair<Int, Int> = when (key) {
        "engineOil" -> when (tier) {
            BrandTier.NATIONAL -> 88 to 145
            BrandTier.MAINSTREAM_IMPORT -> 115 to 195
            BrandTier.CONTINENTAL -> 220 to 360
        }
        "oilFilter" -> when (tier) {
            BrandTier.NATIONAL -> 10 to 22
            BrandTier.MAINSTREAM_IMPORT -> 16 to 38
            BrandTier.CONTINENTAL -> 38 to 85
        }
        "battery" -> when (tier) {
            BrandTier.NATIONAL -> 185 to 325
            BrandTier.MAINSTREAM_IMPORT -> 230 to 410
            BrandTier.CONTINENTAL -> 480 to 890
        }
        "airFilter" -> when (tier) {
            BrandTier.NATIONAL -> 22 to 45
            BrandTier.MAINSTREAM_IMPORT -> 35 to 78
            BrandTier.CONTINENTAL -> 75 to 165
        }
        "cabinFilter" -> when (tier) {
            BrandTier.NATIONAL -> 18 to 40
            BrandTier.MAINSTREAM_IMPORT -> 28 to 68
            BrandTier.CONTINENTAL -> 75 to 175
        }
        "sparkPlug" -> when (tier) {
            BrandTier.NATIONAL -> 48 to 140
            BrandTier.MAINSTREAM_IMPORT -> 95 to 220
            BrandTier.CONTINENTAL -> 180 to 360
        }
        "glowPlug" -> 160 to 340
        "frontBrakePad" -> when (tier) {
            BrandTier.NATIONAL -> 65 to 135
            BrandTier.MAINSTREAM_IMPORT -> 110 to 230
            BrandTier.CONTINENTAL -> 240 to 520
        }
        "rearBrakePad" -> when (tier) {
            BrandTier.NATIONAL -> 55 to 115
            BrandTier.MAINSTREAM_IMPORT -> 95 to 195
            BrandTier.CONTINENTAL -> 210 to 440
        }
        "transmissionFluid" -> when (tier) {
            BrandTier.NATIONAL -> 95 to 175
            BrandTier.MAINSTREAM_IMPORT -> 145 to 285
            BrandTier.CONTINENTAL -> 320 to 650
        }
        "coolant" -> when (tier) {
            BrandTier.NATIONAL -> 28 to 55
            BrandTier.MAINSTREAM_IMPORT -> 45 to 90
            BrandTier.CONTINENTAL -> 75 to 150
        }
        "wipers" -> when (tier) {
            BrandTier.NATIONAL -> 26 to 62
            BrandTier.MAINSTREAM_IMPORT -> 35 to 85
            BrandTier.CONTINENTAL -> 75 to 145
        }
        "fuelFilter" -> when (tier) {
            BrandTier.NATIONAL -> 32 to 75
            BrandTier.MAINSTREAM_IMPORT -> 55 to 140
            BrandTier.CONTINENTAL -> 110 to 240
        }
        "brakeFluid" -> 22 to 58
        "timingSystem" -> when (tier) {
            BrandTier.NATIONAL -> 165 to 320
            BrandTier.MAINSTREAM_IMPORT -> 280 to 550
            BrandTier.CONTINENTAL -> 450 to 950
        }
        else -> 40 to 120
    }

    private fun String.isNotApplicable(): Boolean =
        equals("N/A (EV)", ignoreCase = true) ||
            equals("N/A", ignoreCase = true) ||
            equals("Tiada", ignoreCase = true)

    private fun Map<*, *>.str(key: String): String? {
        val s = (this[key] as? String)?.trim() ?: return null
        return if (s.isBlank() || s == "null") null else s
    }

    private fun Map<*, *>.flexStr(key: String): String? {
        val v = this[key] ?: return null
        val s = when (v) {
            is Number -> {
                val d = v.toDouble()
                if (d % 1.0 == 0.0) d.toLong().toString() else d.toString()
            }
            else -> v.toString().trim()
        }
        return if (s.isBlank() || s == "null") null else s
    }

    private val legacyIdAliases = mapOf(
        "myvi-g3" to "myvi-g3",
        "myvi-g2" to "myvi-g2",
        "axia-2023" to "axia-2023",
        "bezza-2025" to "bezza-2025",
        "saga-mc2" to "saga-mc2",
        "exora-turbo" to "exora-turbo",
        "vios-ncp93" to "vios-ncp93"
    )

    private val fallbackSpecs: List<CarSpec> = listOf(
        CarSpec(
            id = "myvi-g3",
            make = "Perodua",
            name = "Perodua Myvi Gen 3 (D20N) (2017-2026)",
            shortName = "Myvi Gen 3 (D20N)",
            productionYears = "2017-2026",
            engineCode = "1NR-VE (1.3L) / 2NR-VE (1.5L)",
            serviceIntervalKm = 10000,
            components = listOf(
                ComponentSpec(
                    key = "engineOil",
                    label = "Engine Oil Viscosity & Capacity",
                    shortLabel = "Engine Oil",
                    value = "0W-20 Fully Synthetic — 3.5 Litres",
                    note = "API SN/SP. Interval: 10,000 km.",
                    onlineMinRm = 88,
                    onlineMaxRm = 145,
                    searchQuery = "Perodua 0W-20 Engine Oil 4L Original"
                ),
                ComponentSpec(
                    key = "oilFilter",
                    label = "Oil Filter Part Code",
                    shortLabel = "Oil Filter",
                    value = "15601-P2A12 / 15601-00R02",
                    note = "Genuine Perodua Dual VVT-i oil filter.",
                    onlineMinRm = 10,
                    onlineMaxRm = 22,
                    searchQuery = "Perodua Oil Filter 15601-P2A12 Original"
                ),
                ComponentSpec(
                    key = "battery",
                    label = "12V Battery Specification",
                    shortLabel = "Battery",
                    value = "M42L EFB (Eco Idle) / NS40ZL",
                    note = "Advance / H variants with Eco Idle require EFB.",
                    onlineMinRm = 185,
                    onlineMaxRm = 325,
                    searchQuery = "Perodua Myvi Battery M42L EFB"
                )
            )
        )
    )
}

/**
 * Lightweight RFC-8259 compliant pure-Kotlin JSON parser so JSON asset parsing works identically
 * on Android devices and JVM JUnit tests without stubbed org.json dependencies.
 */
private class SimpleJsonParser(private val input: String) {
    private var pos = 0

    fun parse(): Any? {
        skipWhitespace()
        return if (pos < input.length) parseValue() else null
    }

    private fun parseValue(): Any? {
        skipWhitespace()
        if (pos >= input.length) error("Unexpected end of JSON")
        return when (val ch = input[pos]) {
            '{' -> parseObject()
            '[' -> parseArray()
            '"' -> parseString()
            't' -> parseLiteral("true", true)
            'f' -> parseLiteral("false", false)
            'n' -> parseLiteral("null", null)
            '-', in '0'..'9' -> parseNumber()
            else -> error("Unexpected char '$ch' at $pos")
        }
    }

    private fun parseObject(): Map<String, Any?> {
        pos++ // '{'
        val map = LinkedHashMap<String, Any?>()
        skipWhitespace()
        if (pos < input.length && input[pos] == '}') {
            pos++
            return map
        }
        while (pos < input.length) {
            skipWhitespace()
            val key = parseString()
            skipWhitespace()
            if (pos >= input.length || input[pos] != ':') error("Expected ':' at $pos")
            pos++
            val value = parseValue()
            map[key] = value
            skipWhitespace()
            if (pos < input.length && input[pos] == ',') {
                pos++
            } else if (pos < input.length && input[pos] == '}') {
                pos++
                return map
            } else {
                error("Expected ',' or '}' at $pos")
            }
        }
        return map
    }

    private fun parseArray(): List<Any?> {
        pos++ // '['
        val list = ArrayList<Any?>()
        skipWhitespace()
        if (pos < input.length && input[pos] == ']') {
            pos++
            return list
        }
        while (pos < input.length) {
            list.add(parseValue())
            skipWhitespace()
            if (pos < input.length && input[pos] == ',') {
                pos++
            } else if (pos < input.length && input[pos] == ']') {
                pos++
                return list
            } else {
                error("Expected ',' or ']' at $pos")
            }
        }
        return list
    }

    private fun parseString(): String {
        if (input[pos] != '"') error("Expected '\"' at $pos")
        pos++
        val sb = StringBuilder()
        while (pos < input.length) {
            val ch = input[pos++]
            when (ch) {
                '"' -> return sb.toString()
                '\\' -> {
                    if (pos >= input.length) break
                    when (val esc = input[pos++]) {
                        '"', '\\', '/' -> sb.append(esc)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            val hex = input.substring(pos, (pos + 4).coerceAtMost(input.length))
                            sb.append(hex.toInt(16).toChar())
                            pos += 4
                        }
                        else -> sb.append(esc)
                    }
                }
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun parseNumber(): Number {
        val start = pos
        while (pos < input.length && input[pos] in "0123456789+-.eE") {
            pos++
        }
        val raw = input.substring(start, pos)
        return if (raw.contains('.') || raw.contains('e') || raw.contains('E')) {
            raw.toDouble()
        } else {
            raw.toLongOrNull() ?: raw.toDouble()
        }
    }

    private fun parseLiteral(literal: String, result: Any?): Any? {
        if (input.startsWith(literal, pos)) {
            pos += literal.length
            return result
        }
        error("Expected $literal at $pos")
    }

    private fun skipWhitespace() {
        while (pos < input.length && input[pos].isWhitespace()) {
            pos++
        }
    }
}
