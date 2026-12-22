package com.example.data

/**
 * Curated SLA/MSLA/DLP 3D printing resin catalog covering consumer, prosumer, engineering,
 * industrial, dental, and jewelry manufacturers with their resin types and color palettes.
 */
object ResinCatalog {

    val wavelengthsNm: List<Int> = listOf(405, 385, 365, 355)
    val bottleVolumesMl: List<Int> = listOf(250, 500, 1000, 2000, 5000, 10000)

    private fun c(name: String, hex: String) = FilamentColorOption(name, hex)

    private val commonStandard = listOf(
        c("Grey", "#80878F"),
        c("Black", "#1D2024"),
        c("White", "#EEF1F4"),
        c("Clear / Transparent", "#DCE8F2"),
        c("Beige / Skin", "#D9BBA0"),
        c("Red", "#C83E3B"),
        c("Blue", "#2E6AC6"),
        c("Green", "#2E9E62"),
        c("Yellow", "#E6BE36"),
    )

    private val commonClearAndMono = listOf(
        c("Grey", "#7D858D"),
        c("Dark Grey", "#4A5158"),
        c("Black", "#1B1E22"),
        c("White", "#EFF2F5"),
        c("Clear", "#DFECF5"),
    )

    private val coreCatalog: Map<String, Map<String, List<FilamentColorOption>>> = linkedMapOf(
        "Elegoo" to linkedMapOf(
            "Standard" to listOf(
                c("Grey", "#848B92"), c("Black", "#1D2024"), c("White", "#F0F2F5"),
                c("Translucent", "#E2ECF2"), c("Clear Blue", "#4A90D9"), c("Clear Red", "#C94848"),
                c("Clear Green", "#43A873"), c("Beige", "#DFC6A8"), c("Maroon", "#7A2E3A"),
                c("Ceramic Grey", "#AEB3B8"), c("Yellow", "#E5C13A"),
            ),
            "Standard 2.0" to listOf(
                c("Grey", "#80878E"), c("Black", "#1E2125"), c("White", "#F1F3F5"),
                c("Beige", "#DCC2A6"),
            ),
            "8K Standard" to listOf(
                c("Space Grey", "#6C7278"), c("Vanilla", "#ECE4D2"), c("White Smoke", "#D8DADB"),
                c("Red Clay", "#A8594C"), c("Medium Slate Blue", "#7B68EE"), c("Slate Blue", "#6A5ACD"),
                c("Orchid", "#B678B8"),
            ),
            "Rapid Standard" to listOf(
                c("Grey", "#7E858C"), c("Black", "#1C1F23"), c("White", "#EEF1F4"),
            ),
            "Water-Washable" to listOf(
                c("Ceramic Grey", "#A9AEB3"), c("Black", "#1F2226"), c("White", "#EFF1F3"),
                c("Beige", "#DEC5A7"), c("Clear Blue", "#4D94DB"), c("Clear Green", "#46A876"),
                c("Clear Red", "#CC4A4A"), c("Yellow", "#E6BE35"), c("Smoky Black", "#3A3F45"),
            ),
            "Water-Washable 2.0" to listOf(
                c("Grey", "#858C94"), c("Black", "#1F2226"), c("White", "#EFF2F4"),
                c("Clear Blue", "#4D94DB"), c("Red", "#C8423F"), c("Yellow", "#E4BD36"),
            ),
            "8K Water-Washable" to listOf(
                c("Space Grey", "#6E747B"), c("Vanilla", "#ECE4D2"), c("White Smoke", "#D9DBDC"),
            ),
            "Water-Washable ABS-Like" to listOf(
                c("Grey", "#818890"), c("Black", "#202328"), c("White", "#EEF1F4"),
            ),
            "ABS-Like V3.0" to listOf(
                c("Grey", "#7B828A"), c("Black", "#1C1F23"), c("White", "#EEF1F4"),
                c("Translucent", "#DDE8F0"), c("Beige", "#DBC0A4"), c("Mint Green", "#7AC9A7"),
            ),
            "ABS-Like 8K" to listOf(
                c("Space Grey", "#686F76"), c("Smoky Black", "#33383E"), c("White Smoke", "#D8DADB"),
            ),
            "Tough Resin V2.0" to listOf(
                c("Grey", "#767D85"), c("Black", "#1E2226"), c("Clear Green", "#439E72"),
            ),
            "Plant-Based" to listOf(
                c("Grey", "#888E94"), c("Black", "#212529"), c("White", "#F0F2F4"),
                c("Translucent Green", "#5AB37D"), c("Clear Blue", "#5399DA"),
            ),
            "Flexible / Castable" to listOf(
                c("Clear", "#E0ECF4"), c("Emerald Green", "#2B8A66"), c("Black", "#1E2124"),
            ),
        ),
        "Anycubic" to linkedMapOf(
            "Standard" to listOf(
                c("Grey", "#838A91"), c("Black", "#1D2024"), c("White", "#F1F3F5"),
                c("Clear", "#E2ECF2"), c("Skin", "#DFBCA0"), c("Aqua Blue", "#46A8CE"),
                c("Green", "#43A86E"), c("Red", "#C8423F"), c("Orange Red", "#E05A2B"),
                c("Yellow", "#E6C138"), c("Pink", "#E37DA2"), c("Purple", "#8B5FC7"),
            ),
            "Standard V2" to listOf(
                c("Grey", "#7E858C"), c("Black", "#1D2024"), c("White", "#EFF2F4"),
                c("Clear", "#E0EAF2"), c("Skin", "#DFC0A4"),
            ),
            "Standard+ / 16K Standard" to listOf(
                c("Grey", "#7B828A"), c("HD Grey", "#6C737B"), c("Black", "#1D2024"),
                c("White", "#EFF2F4"), c("Clear", "#E0EAF2"), c("Orange Red", "#E05A2B"),
            ),
            "High Speed 2.0" to listOf(
                c("Grey", "#828990"), c("Black", "#1E2125"), c("White", "#F0F2F4"),
            ),
            "Water-Washable 2.0" to listOf(
                c("Ceramic Grey", "#AEB3B8"), c("White", "#EFF2F5"), c("Black", "#1E2226"),
                c("Clear", "#E0EAF2"), c("Skin", "#DFC0A4"), c("Clear Blue", "#4A94D6"),
                c("Clear Green", "#43A873"),
            ),
            "Water-Wash ABS-Like 3.0" to listOf(
                c("Grey", "#7D848C"), c("White", "#EFF2F4"), c("Black", "#1E2125"),
                c("Clear", "#DCE8F0"),
            ),
            "ABS-Like Pro 2" to listOf(
                c("Grey", "#7A8189"), c("Black", "#1C1F23"), c("White", "#EEF1F4"),
                c("Beige", "#DCC1A4"), c("Clear", "#DFEAF2"), c("Smoky Black", "#383D43"),
            ),
            "ABS-Like V2 / 3.0" to listOf(
                c("Grey", "#7D848C"), c("Dark Grey", "#525860"), c("Black", "#1D2024"),
                c("White", "#EFF2F5"), c("Clear", "#DFEAF2"), c("Skin", "#DFBFA2"),
            ),
            "Tough 2.0 / Ultra" to listOf(
                c("Grey", "#737A82"), c("Black", "#1C2024"), c("White", "#ECEFF2"),
                c("Clear Blue", "#428BCA"), c("Clear Green", "#3FA370"),
            ),
            "Plant-Based / ECO 2.0" to listOf(
                c("Grey", "#868D94"), c("Black", "#202428"), c("White", "#F0F2F4"),
                c("Translucent Green", "#5AB37D"), c("Clear", "#E0ECF4"), c("Skin", "#E0C2A6"),
            ),
            "DLP Craftsman" to listOf(
                c("Grey", "#7E858C"), c("Beige", "#DDD2C0"), c("White", "#F0F2F4"),
                c("Peach Pink", "#E5B4A8"),
            ),
            "High Clear" to listOf(c("Ultra Clear", "#EAF3F8")),
            "BJD Wear-Resistant" to listOf(
                c("Skin", "#E2C0A4"), c("White", "#F1EFEA"), c("Fair Peach", "#EDD0BC"),
            ),
        ),
        "Siraya Tech" to linkedMapOf(
            "Fast (ABS-Like)" to listOf(
                c("Grey", "#828890"), c("Navy Grey", "#58626E"), c("Smoky Black", "#32373E"),
                c("White", "#EEF1F3"), c("Creamy", "#EDE4D1"), c("Mecha White", "#E6E8E9"),
                c("Jade Green", "#55A68E"),
            ),
            "Blu (Tough)" to listOf(
                c("Emerald Blue", "#2E929B"), c("Clear V2", "#DDECF2"), c("Obsidian Black", "#1A1D21"),
                c("Easy Grey", "#81878F"), c("Nylon Black", "#23262B"),
            ),
            "Tenacious (Flex / Additive)" to listOf(
                c("Clear", "#EAE2C6"), c("Obsidian Black", "#1B1E22"), c("Easy Grey", "#848A92"),
            ),
            "Build (Precision)" to listOf(
                c("Grey", "#7A8189"), c("Smoky Black", "#343940"), c("Sonic Grey", "#6C727A"),
            ),
            "Sculpt (High-Temp)" to listOf(
                c("Clear Amber", "#E6CCA0"), c("Ultra White", "#F1F3F4"), c("Grey", "#7B828A"),
            ),
            "Simple (Water-Washable)" to listOf(
                c("Clear", "#DCE9F2"), c("Grey", "#848B92"), c("Smoky Black", "#383D44"),
                c("White", "#EFF2F4"),
            ),
            "Easy (Plant-Based)" to listOf(
                c("Grey", "#858C92"), c("Clear", "#E0ECF2"), c("White", "#EEF1F3"),
            ),
            "Cast (Castable)" to listOf(
                c("True Blue", "#2B69B8"), c("Purple", "#7D4BA8"),
            ),
            "Defiant (Silicone-Safe)" to listOf(c("Clear", "#E2ECF2")),
            "Mecha (Scratch-Resistant)" to listOf(c("White", "#ECEEF0"), c("Grey", "#7F868E")),
        ),
        "Phrozen" to linkedMapOf(
            "Aqua 4K" to listOf(
                c("Aqua-Gray 4K", "#7A828A"), c("Aqua-Ivory 4K", "#EBE4D6"),
                c("Aqua-Blue", "#4A91B8"), c("Aqua-Green", "#499C82"),
            ),
            "Aqua 8K" to listOf(
                c("Gray 8K", "#6D747C"), c("Snow Gray", "#CFD4D9"),
                c("Vanilla", "#ECE4D2"), c("Red Clay", "#A8594C"),
            ),
            "Aqua Hyperfine" to listOf(
                c("Blue", "#4A7FA8"), c("Graphite", "#4C5158"), c("Green", "#4C8C72"),
                c("Red", "#9E4C4A"),
            ),
            "Speed / Speed Plus" to listOf(
                c("Gray", "#7F868D"), c("White", "#EFF2F4"),
            ),
            "Water-Washable" to listOf(
                c("Model Gray", "#828990"), c("Rapid Black", "#1D2024"),
                c("Tough Gray", "#727982"), c("Tough White", "#EEF1F4"), c("Blue", "#4689BA"),
            ),
            "ABS-Like" to listOf(
                c("Matte Gray", "#7D848B"), c("Creamy White", "#EDE8DD"),
            ),
            "TR250 / TR300 High-Temp" to listOf(
                c("TR250 Gray", "#6D737A"), c("TR300 Ultra-High Temp", "#5C636B"),
            ),
            "Nylon-Green Tough" to listOf(c("Nylon Green", "#4E996B")),
            "Rock-Black Stiff" to listOf(c("Rock Black", "#23262A")),
            "PC/GF-Like Rigid" to listOf(c("Rigid Gray", "#6B7279")),
            "Onyx Impact Plus" to listOf(c("Onyx Black", "#1C1F23")),
            "EL400 Elastomer" to listOf(c("Black", "#202328")),
            "Castable (W20 / W40 / Jewelry)" to listOf(
                c("W40 Orange", "#E07B32"), c("W20 Green", "#3B9C6E"), c("Jewelry Violet", "#7B4BA6"),
            ),
            "Neon & Macaroon Series" to listOf(
                c("Neon Green", "#5CE04A"), c("Neon Pink", "#F25CA2"),
                c("Macaroon Mint", "#9EE0C9"), c("Macaroon Lavender", "#C5B0E6"),
            ),
        ),
        "Sunlu" to linkedMapOf(
            "Standard" to listOf(
                c("Grey", "#828990"), c("Black", "#1D2024"), c("White", "#EFF2F4"),
                c("Clear", "#E0EAF2"), c("Skin", "#DFC0A4"), c("Red", "#C9443F"),
                c("Blue", "#3370C9"), c("Green", "#3BA66B"), c("Yellow", "#E6C038"),
                c("Orange", "#E67B30"), c("Cyan", "#35A3CF"), c("Magenta", "#D9468E"),
            ),
            "Standard Plus 8K" to listOf(
                c("Dark Grey", "#555B62"), c("Light Grey", "#A9B0B6"), c("White", "#EFF2F4"),
                c("Black", "#1D2024"),
            ),
            "ABS-Like" to listOf(
                c("Grey", "#7E858C"), c("Dark Grey", "#545A62"), c("Black", "#1D2024"),
                c("White", "#EEF1F4"), c("Clear", "#DFEAF2"), c("Skin", "#DEC0A4"),
            ),
            "Water-Washable" to listOf(
                c("Grey", "#848B92"), c("Black", "#1E2226"), c("White", "#EFF2F4"),
                c("Clear", "#DFEAF2"), c("Skin", "#DEC0A4"),
            ),
            "Plant-Based" to listOf(
                c("Grey", "#868D94"), c("Black", "#202428"), c("White", "#EEF1F4"),
                c("Clear", "#DFEAF2"),
            ),
            "14K High-Precision Matte" to listOf(
                c("Matte Grey", "#7C8288"), c("Matte Black", "#23262A"), c("Matte White", "#ECEEEF"),
            ),
            "Tough / Flexible" to listOf(
                c("Grey", "#747B83"), c("Black", "#1E2125"), c("Clear", "#DFEAF2"),
            ),
            "High Clear" to listOf(c("High Clear", "#EAF3F8")),
            "CMYK+W Color Set" to listOf(
                c("Cyan", "#00AEEF"), c("Magenta", "#EC008C"), c("Yellow", "#FFF200"),
                c("Key Black", "#1B1E22"), c("White", "#FFFFFF"),
            ),
        ),
        "Creality" to linkedMapOf(
            "Standard Rigid" to commonStandard,
            "Standard Plus" to commonClearAndMono + listOf(c("Skin", "#DFC0A4")),
            "Water-Washable" to listOf(
                c("Grey", "#828990"), c("Black", "#1E2125"), c("White", "#EFF2F4"),
                c("Clear Blue", "#4A90D6"), c("Clear Red", "#C84848"), c("Skin", "#DFC0A4"),
            ),
            "ABS-Like" to commonClearAndMono + listOf(c("Beige", "#DCC1A4")),
            "High Precision" to listOf(
                c("Grey", "#7B828A"), c("Ivory White", "#EFECE4"), c("Black", "#1D2024"),
            ),
            "Castable" to listOf(c("Green", "#359E6E"), c("Blue", "#2E6AC6")),
            "Flexible" to listOf(c("Clear", "#DFEAF2"), c("Black", "#1D2024")),
        ),
        "Formlabs" to linkedMapOf(
            "Standard" to listOf(
                c("Grey V5", "#7E858C"), c("Black V5", "#1C1F23"), c("White V5", "#F0F2F4"),
                c("Clear V5", "#E4EEF4"), c("Color Base", "#E8EDF0"),
            ),
            "Tough 1500" to listOf(c("Grey", "#6C737B")),
            "Tough 2000" to listOf(c("Dark Grey", "#4D535B")),
            "Durable" to listOf(c("Translucent White", "#E6EAEB")),
            "Rigid 4000" to listOf(c("White", "#ECEFF2")),
            "Rigid 10K" to listOf(c("Matte Grey", "#767D85")),
            "High Temp V2" to listOf(c("Translucent Amber", "#D9B886")),
            "Draft V2" to listOf(c("Grey", "#8C939A")),
            "Flexible 80A" to listOf(c("Translucent Black", "#2B3036")),
            "Elastic 50A" to listOf(c("Clear", "#E4EDF2")),
            "Castable Wax / Wax 40" to listOf(c("Purple", "#6E4C9A"), c("Teal Blue", "#2E8A8A")),
            "Dental Model / Surgical Guide / LT Clear" to listOf(
                c("Model Beige", "#D9BFA0"), c("Surgical Guide Amber", "#D49B54"),
                c("LT Clear", "#DFECF2"), c("Denture Base Light Pink", "#E5A8B5"),
            ),
        ),
        "Liqcreate" to linkedMapOf(
            "Premium Model / Black / White" to listOf(
                c("Premium Black", "#1C1F23"), c("Premium White", "#F0F2F4"),
                c("Model Cream", "#E8DAC2"), c("Tough Grey", "#767D84"),
            ),
            "Strong-X" to listOf(c("Dark Grey", "#4E545C")),
            "Tough-X" to listOf(c("Black", "#1D2024")),
            "Flexible-X" to listOf(c("Black", "#1B1E22")),
            "Composite-X" to listOf(c("Off-White", "#E5E7E6")),
            "Clear Impact / Deep Clear" to listOf(c("Clear", "#E6F0F6")),
            "Stone Beige" to listOf(c("Stone Beige", "#D5C5AC")),
            "Wax Castable" to listOf(c("Dark Green", "#2B7A54")),
            "Dental Model Pro" to listOf(c("Beige", "#DFC6A8"), c("Grey", "#8A9096")),
            "Gingiva Mask" to listOf(c("Gum Pink", "#E0909A")),
            "Bio-Med Clear / Flex" to listOf(c("Clear", "#E5EEF4")),
        ),
        "eSUN" to linkedMapOf(
            "Standard (S200)" to commonStandard,
            "Hard-Tough" to listOf(
                c("Grey", "#787F87"), c("Black", "#1D2024"), c("White", "#EEF1F4"),
                c("Blue", "#2E6AC6"), c("Clear", "#DFEAF2"),
            ),
            "ABS-Like" to commonClearAndMono + listOf(c("Beige", "#DCC2A6")),
            "Water-Washable" to commonClearAndMono + listOf(
                c("Clear Blue", "#4A90D6"), c("Beige", "#DCC2A6"),
            ),
            "Bio-Based / Plant-Based" to listOf(
                c("Grey", "#848B92"), c("White", "#EFF2F4"), c("Black", "#1E2226"),
                c("Green", "#43A873"), c("Clear", "#E0ECF2"),
            ),
            "High Speed (HS100)" to listOf(c("Grey", "#7F868D"), c("Black", "#1D2024")),
            "Nylon-Like (PA100)" to listOf(c("Grey", "#707780"), c("Black", "#1D2024")),
            "PMMA-Like (PM200)" to listOf(c("Clear", "#E4EEF5")),
            "Dental SG100 / Model" to listOf(
                c("Surgical Amber", "#D6A15C"), c("Dental Peach", "#E0BFA4"), c("Grey", "#868C92"),
            ),
            "Castable" to listOf(c("Green", "#2E8A62"), c("Blue", "#2E6AC6")),
        ),
        "Resione" to linkedMapOf(
            "M58 Gray Tough" to listOf(c("Grey", "#7A8189")),
            "M68 Tough" to listOf(c("White", "#EFF2F4")),
            "K / K+ ABS-Like" to listOf(c("Black", "#1B1E22"), c("Grey", "#757C84")),
            "EC51 Fast ABS-Like" to listOf(c("Grey", "#7D848C")),
            "TH72 / TH50 Nylon-Like" to listOf(
                c("Grey", "#7C838B"), c("Black", "#1D2024"), c("Skin", "#DEC0A4"),
            ),
            "F69 / F39 / F80 Elastic / FX60" to listOf(
                c("F69 Black", "#1C1F23"), c("F39 Translucent", "#E0ECF2"),
                c("F80 Gum Pink", "#DF909A"), c("FX60 White", "#EDEFF2"),
            ),
            "CL-TH Colored Tough" to listOf(
                c("Red", "#C8423F"), c("Blue", "#2F6EC6"), c("Green", "#369E68"),
                c("Yellow", "#E6BE35"), c("Purple", "#8254B8"),
            ),
            "TH-WW / WW123 Water Fairy" to listOf(
                c("Grey", "#828990"), c("White", "#EFF2F4"), c("Blue", "#4A90D6"),
            ),
            "HT100 Heat-Resistant" to listOf(c("Amber", "#D49B54"), c("Dark Grey", "#555C64")),
            "Anti-Impact" to listOf(c("Grey", "#767D85"), c("Black", "#1C1F23")),
            "Dental / Castable" to listOf(
                c("Dental Beige", "#D8C0A2"), c("Castable Green", "#2E9464"),
            ),
        ),
        "Conjure" to linkedMapOf(
            "Standard 8K" to listOf(
                c("Grey", "#7E858C"), c("Black", "#1D2024"), c("White", "#EFF2F4"),
            ),
            "Sculpt" to listOf(c("Grey", "#757C84"), c("Beige", "#DFC6A8")),
            "Rigid" to listOf(c("Grey", "#6C737B"), c("Black", "#1D2024")),
            "Rigid Clear" to listOf(c("Clear", "#E4EEF4")),
            "Tough" to listOf(c("Grey", "#787F87"), c("Black", "#1C1F23")),
            "ABS-Like" to commonClearAndMono,
            "Water-Washable" to commonClearAndMono,
        ),
        "Chitu Systems" to linkedMapOf(
            "Conjure Sculpt / Rigid / Tough" to listOf(
                c("Grey", "#7B828A"), c("Black", "#1D2024"), c("Beige", "#DCC2A6"),
                c("Clear", "#E0ECF2"),
            ),
            "Standard" to commonClearAndMono,
        ),
    )

    private val combinedCatalog: Map<String, Map<String, List<FilamentColorOption>>> =
        coreCatalog + ResinCatalogSpecialty.brands

    private val defaultTypeList: List<String> = listOf(
        "Standard",
        "ABS-Like",
        "Water-Washable",
        "Tough",
        "High-Temp",
        "Flexible",
        "Plant-Based",
        "High Clear",
        "Castable",
        "Dental",
    )

    fun allResinBrands(extra: Iterable<String> = emptyList()): List<String> {
        return (combinedCatalog.keys + extra)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
    }

    fun resinTypesForBrand(brand: String): List<String> {
        val match = combinedCatalog.entries.firstOrNull { it.key.equals(brand.trim(), ignoreCase = true) }
        return match?.value?.keys?.toList() ?: defaultTypeList
    }

    fun colorsForBrandAndType(brand: String, resinType: String): List<FilamentColorOption> {
        val brandEntry = combinedCatalog.entries.firstOrNull { it.key.equals(brand.trim(), ignoreCase = true) }
        if (brandEntry != null) {
            val typeMatch = brandEntry.value.entries.firstOrNull {
                it.key.equals(resinType.trim(), ignoreCase = true)
            }
            if (typeMatch != null) return typeMatch.value
            val allBrandColors = brandEntry.value.values.flatten().distinctBy { it.name.lowercase() }
            if (allBrandColors.isNotEmpty()) return allBrandColors
        }
        return commonStandard
    }

    fun defaultWavelengthForBrand(brand: String, resinType: String): Int {
        val b = brand.lowercase()
        val t = resinType.lowercase()
        return when {
            b.contains("asiga") || b.contains("dreve") || t.contains("385") -> 385
            b.contains("loctite") && t.contains("385") -> 385
            else -> 405
        }
    }
}
