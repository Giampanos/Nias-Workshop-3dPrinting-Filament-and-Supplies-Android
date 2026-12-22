package com.example.data

/**
 * Curated catalog of 3D printing filament brands -> product lines/materials
 * and 3D printer brands -> nozzle/hotend model systems.
 */
object WorkshopCatalog {

    val filamentCatalogByBrand: Map<String, List<String>> = linkedMapOf(
        "3DJake" to listOf("ecoPLA", "ecoPLA Matt", "ecoPLA Silk", "ecoPLA Tough", "ecoPLA Glitter", "PETG", "ABS", "ASA", "TPU A95", "MagicPLA", "rPLA"),
        "3DXTech" to listOf("PLA", "PLA-CF", "PETG", "EZPC (PC)", "CarbonX PA6+CF", "CarbonX PA12+CF", "CarbonX PETG+CF", "CarbonX PEEK+CF", "ASA", "ABS", "TPU"),
        "Amolen" to listOf("PLA Silk", "PLA Dual/Tri-Color Silk", "PLA Glow in the Dark", "PLA Wood", "PLA Marble", "PLA Glitter", "PLA Temp Color Change", "PETG"),
        "Anycubic" to listOf("PLA", "PLA+", "High-Speed PLA", "Matte PLA", "Silk PLA", "PETG", "High-Speed PETG", "ABS", "ASA", "TPU 95A"),
        "AzureFilm" to listOf("PLA", "PLA Strongman", "PLA Matte", "PLA Silk", "PLA Glitter", "PETG", "ABS", "ASA", "TPU 95A", "TPU 85A", "PA", "PC"),
        "Bambu Lab" to listOf(
            "PLA Basic",
            "PLA Matte",
            "PLA Silk+",
            "PLA Sparkle",
            "PLA Galaxy",
            "PLA Marble",
            "PLA Wood",
            "PLA Glow",
            "PLA Tough",
            "PLA-CF",
            "PETG Basic",
            "PETG HF",
            "PETG Translucent",
            "PETG-CF",
            "ABS",
            "ABS-GF",
            "ASA",
            "ASA-CF",
            "PC",
            "PA6-CF",
            "PA6-GF",
            "PAHT-CF",
            "PET-CF",
            "PPA-CF",
            "PPS-CF",
            "TPU 95A",
            "TPU 95A HF",
            "TPU for AMS",
            "PVA",
            "Support for PLA",
            "Support for PLA/PETG",
            "Support for PA/PET",
        ),
        "ColorFabb" to listOf("PLA/PHA", "PLA Economy", "PLA High Speed Pro", "LW-PLA", "LW-PLA HT", "colorFabb_XT", "XT-CF20", "CPE", "CPE HG100", "BronzeFill", "CopperFill", "BrassFill", "SteelFill", "WoodFill", "CorkFill", "ASA", "PA-CF Low Warp"),
        "Creality" to listOf("Hyper PLA", "Hyper PLA-CF", "Hyper PETG", "Hyper ABS", "CR-PLA", "CR-PLA Matte", "CR-Silk", "CR-PETG", "CR-ABS", "ASA", "TPU", "PC", "PA6", "PPA"),
        "Devil Design" to listOf("PLA", "PLA Galaxy", "PLA Pastel", "PLA Silk", "PET-G", "PET-G Matt", "PET-G Transparent", "ABS+", "ASA", "TPU", "HIPS"),
        "Duramic 3D" to listOf("PLA+", "PLA Matte", "PETG", "TPU 95A", "ABS", "ASA"),
        "Elegoo" to listOf("PLA", "PLA+", "Rapid PLA+", "PLA Matte", "PLA Silk", "PLA-CF", "PETG", "Rapid PETG", "PETG Pro", "ABS", "ASA", "TPU 95A"),
        "Eryone" to listOf("PLA", "PLA+", "PLA-Lite", "High-Speed PLA", "Matte PLA", "High-Speed Matte PLA", "Silk PLA", "Silk Dual/Tri-Color", "Silk Rainbow", "Galaxy Series", "Marble PLA", "Wood PLA", "Burnt Titanium", "Glow in the Dark", "PLA-CF", "PETG", "High-Speed PETG", "ABS", "ASA", "TPU", "PP", "PPA-CF"),
        "eSUN" to listOf("PLA Basic", "PLA+", "PLA+HS", "ePLA-Matte", "ePLA-ST", "ePLA-LW", "ePLA-Silk", "ePLA-Magic", "ePLA-Gloss", "ePLA-CF", "PETG", "PETG+HS", "ABS", "ABS+", "ABS+HS", "ASA", "eTPU-95A", "TPU-HS", "eTPE-83A", "PA (Nylon)", "ePA-CF", "PA6-CF", "PA12", "PC", "PVA", "PVB"),
        "Extrudr" to listOf("PLA NX2", "BioFused", "HT-PLA", "GreenTEC", "GreenTEC Pro", "GreenTEC Pro Carbon", "PETG", "PETG Matte", "DuraPro ABS", "ASA Pro", "TPU Medium", "TPU Hard", "PA12", "PC/PBT"),
        "Fiberlogy" to listOf("Easy PLA", "PLA Mineral", "FiberSilk", "FiberWood", "Matte PET-G", "Easy PET-G", "PCTG", "ABS", "Easy ABS", "ASA", "FiberFlex 30D", "FiberFlex 40D", "PP", "PA12", "PA12+CF", "PA6", "BVOH", "HIPS"),
        "Filacube" to listOf("PLA 2", "Engineering PLA", "PLA HT", "PETG", "ABS", "TPU"),
        "Filament PM" to listOf("PLA", "PLA+", "PETG", "ABS", "ABS-T", "ASA", "TPU / TPE", "PAJet", "PC/ABS", "HIPS"),
        "Fillamentum" to listOf("PLA Extrafill", "PLA Vertigo", "PLA Crystal Clear", "Timberfill", "ABS Extrafill", "ASA Extrafill", "CPE HG100", "Flexfill TPU 92A", "Flexfill TPU 98A", "NonOilen", "Portcurno PA6"),
        "Flashforge" to listOf("PLA", "PLA Pro", "PLA Matte", "Silk PLA", "Burned Titanium PLA", "High-Speed PLA", "PETG", "PETG Pro", "PETG-CF", "ABS", "ASA", "PAHT-CF", "TPU 95A"),
        "FormFutura" to listOf("EasyFil PLA", "Premium PLA", "ReForm PLA", "Galaxy PLA", "EasyWood", "EasyCork", "StoneFil", "EasyFil ePETG", "HDglass", "TitanX ABS", "ApolloX ASA", "CarbonFil PETG-CF", "AthenaX PCTG", "Styx PA6-CF", "Kratos PC", "AquaSolve PVA"),
        "Geeetech" to listOf("PLA", "PLA+", "Matte PLA", "Silk PLA", "PETG", "ABS", "TPU 95A"),
        "Giantarm" to listOf("PLA", "Matte PLA", "Silk PLA", "Metallic PLA", "Wood PLA", "PETG", "TPU"),
        "Hatchbox" to listOf("PLA", "PLA Pro", "PLA Max", "Matte PLA", "Silk PLA", "Marble PLA", "Glow in the Dark", "PETG", "Rapid PETG", "ABS", "PLA-CF", "PETG-CF", "Wood PLA", "Metal-Filled PLA"),
        "IIID MAX" to listOf("PLA+", "Matte PLA", "PETG", "ABS", "ASA", "TPU"),
        "Inland" to listOf("PLA", "PLA+", "PLA Pro", "Matte PLA", "Silk PLA", "High-Speed PLA+", "PETG", "PETG+", "ABS", "ASA", "TPU", "Nylon PA", "PC", "PLA-CF"),
        "Jayo" to listOf("PLA", "PLA+", "PLA+ 2.0", "PLA Matte", "PLA Meta", "Silk PLA", "High-Speed PLA", "PETG", "ABS", "TPU 95A"),
        "Kingroon" to listOf("PLA", "PLA+", "Matte PLA", "Silk PLA", "High-Speed PLA", "PETG", "ABS", "TPU 95A"),
        "KVP" to listOf("PLA", "Stellar PLA", "PETG", "ABS", "ASA", "TPU"),
        "MatterHackers" to listOf("Build Series PLA", "PRO Series PLA", "Build Series PETG", "PRO Series PETG", "Build Series ABS", "PRO Series ABS", "PRO Series ASA", "PRO Series Nylon", "NylonX", "NylonG", "Build Series TPU", "PRO Series Ryno"),
        "Overture" to listOf("PLA", "Easy PLA", "PLA Pro", "Super PLA+", "Matte PLA", "Silk PLA", "Marble PLA", "Wood PLA", "Glow in the Dark", "PLA Air (LW)", "PETG", "High-Speed PETG", "ABS", "ASA", "TPU 95A", "Easy Nylon (PA)", "PC Professional"),
        "Panchroma" to listOf("Matte PLA", "Silk PLA", "Marble PLA", "Dual/Gradient Silk", "Luminous PLA", "Neon PLA", "Starlight PLA", "Galaxy PLA", "Celestial PLA", "Metallic PLA", "Satin PLA", "Translucent PLA"),
        "Polymaker" to listOf(
            "PolyLite PLA",
            "PolyLite PLA Pro",
            "PolyLite PLA-CF",
            "PolyLite LW-PLA",
            "PolyLite CosPLA",
            "PolyLite PETG",
            "PolyLite ABS",
            "PolyLite ASA",
            "PolyLite PC",
            "PolyMax PLA",
            "PolyMax PETG",
            "PolyMax PC",
            "PolyMax PC-FR",
            "PolyMax PC-ABS",
            "PolyTerra / Panchroma Matte PLA",
            "PolyFlex TPU90",
            "PolyFlex TPU95",
            "PolyFlex TPU95-HF",
            "PolyMide CoPA",
            "PolyMide PA6-CF",
            "PolyMide PA6-GF",
            "PolyMide PA12-CF",
            "Fiberon PA6-CF20",
            "Fiberon PA6-GF25",
            "Fiberon PA612-CF15",
            "Fiberon PET-CF17",
            "Fiberon PET-GF15",
            "Fiberon ASA-CF08",
            "Fiberon PPS-CF10",
            "Fiberon PPS-GF20",
            "PolySmooth (PVB)",
            "PolyCast",
            "PolyDissolve S1 (PVA)",
        ),
        "Proto-pasta" to listOf("HTPLA", "Composite Metal-Fill HTPLA", "Carbon Fiber HTPLA", "Conductive PLA", "Magnetic Iron PLA", "Glitter Flake HTPLA", "Matte Fiber HTPLA"),
        "Prusament" to listOf("PLA", "PLA Recycled (rPLA)", "PLA High Speed", "PETG", "PETG Recycled", "PETG Carbon Fiber", "PETG Ultraglow", "PETG V0", "PETG Tungsten", "PETG Magnetite", "ASA", "PC Blend", "PC Blend Carbon Fiber", "PC Space Grade", "PA11", "PA11 Carbon Fiber", "PP Carbon Fiber", "PP Glass Fiber", "PVB", "TPU 95A", "Woodfill"),
        "Qidi" to listOf("PLA Rapido", "PLA Rapido Matte", "PLA Silk", "PETG Tough", "PETG-CF", "ABS Rapido", "ASA", "PA12-CF", "PET-CF", "PPA-CF", "PPS-CF", "PC/ABS-FR", "TPU 95A"),
        "Raise3D" to listOf("Premium PLA", "Hyperspeed PLA", "Premium PETG", "Premium ABS", "Hyperspeed ABS", "ASA", "PC", "PA12 CF", "PPA CF", "TPU 95A", "PVA"),
        "R3D" to listOf("PLA", "PLA+", "Matte PLA", "Silk PLA", "PETG", "ABS", "ASA", "TPU 95A"),
        "Siraya Tech" to listOf("Fibreheart PLA", "Fibreheart PETG", "Fibreheart PAHT-CF", "Fibreheart PPA-CF", "Fibreheart PET-CF", "Flex TPU 85A", "Flex TPU 95A"),
        "Smartfil" to listOf("PLA", "PLA Recycled", "PETG", "ABS", "ASA", "Flex (TPU)", "PP", "EP (Easy Print)", "Support"),
        "Spectrum" to listOf("PLA Premium", "PLA Tough", "PLA Pro", "PLA Matt", "PLA Silk", "PLA Glitter", "PLA Glow", "PLA Carbon", "PLA Stone Age", "PLA Thermoactive", "PET-G Premium", "PET-G Matt", "PET-G Glitter", "PET-G Carbon", "rPETG", "PCTG", "PET-G HT100", "Smart ABS", "ABS GP450", "ASA 275", "HIPS-X", "S-Flex 85A", "S-Flex 90A", "S-Flex 98A", "PA6 Low Warp", "PA6 CF15", "PA6 GK10", "PET CF15", "PP", "PC/PTFE"),
        "Sunlu" to listOf("PLA", "PLA+", "PLA+ 2.0", "PLA Classic", "PLA Lite", "PLA Meta", "High-Speed PLA", "High-Speed PLA+ 2.0", "Matte PLA", "High-Speed Matte PLA", "Silk PLA+", "Silk PLA+ 2.0", "Silk Dual/Tri-Color", "Rainbow PLA", "Marble PLA", "Wood PLA", "Glow in the Dark", "LW-PLA", "PETG", "PETG 2.0", "High-Speed Matte PETG", "ABS", "ABS 2.0", "High-Speed ABS", "ABS-FR", "ABS-GF10", "ASA", "PP", "PP 2.0", "PC", "PC-ABS", "PEEK", "TPU 90A", "TPU 95A", "Silk TPU", "Easy PA", "PA6-CF20", "PA6-GF25", "PA12-CF20", "PVA", "PVB"),
        "Tinmorry" to listOf("PLA", "PLA+", "Matte PLA", "Silk PLA", "PETG", "PETG-CF", "PETG-Eco", "ABS", "ASA", "TPU"),
        "UltiMaker" to listOf("PLA", "Tough PLA", "PETG", "PET CF", "ABS", "CPE", "CPE+", "PC", "Nylon", "PP", "TPU 95A", "PVA", "Breakaway"),
        "Zyltech" to listOf("PLA", "PLA+", "Silk PLA", "PETG", "ABS", "ASA", "TPU"),
    )

    val nozzleModelsByPrinterBrand: Map<String, List<String>> = linkedMapOf(
        "Anycubic" to listOf("Kobra 3 / Kobra S1 High-Flow", "Kobra 2 Series (Long-Shank)", "Kobra / Kobra Neo (V6/MK8)", "Vyper / Chiron (Volcano)", "Mega / Predator (V5/V6)"),
        "Artillery" to listOf("Sidewinder X3 / X4 Series", "Sidewinder X1 / X2 (Volcano)", "Genius / Genius Pro (Volcano)", "Hornet"),
        "Bambu Lab" to listOf(
            "X1 / X1-Carbon (X1C) Complete Hotend",
            "X1E Complete Hotend",
            "P1P / P1S Hotend Assembly",
            "P2S Quick-Swap (Standard Flow)",
            "P2S Quick-Swap (High-Flow)",
            "P3C SwapTek PrintTool (1.75mm)",
            "P3C SwapTek PrintTool (2.85mm TPU)",
            "X2D Dual-Nozzle (Standard Flow)",
            "X2D Dual-Nozzle (High-Flow)",
            "A1 Quick-Swap",
            "A1 mini Quick-Swap",
            "A2L Quick-Swap",
            "H2S (Standard Flow)",
            "H2S (High-Flow)",
            "H2D Dual-Extrusion (Standard Flow)",
            "H2D Dual-Extrusion (High-Flow)",
            "H2D Pro High-Flow (Tungsten Carbide)",
            "H2C Left (H2 Family Hotend)",
            "H2C Right (Vortek Induction Hotend)",
            "H3C SwapTek PrintTool",
            "Bambu Lab X1/P1 (E3D ObXidian)",
            "Bambu Lab X1/P1 (E3D DiamondBack)",
        ),
        "Creality" to listOf("K1 / K1 Max / K1C Unicorn", "K2 Plus Quick-Swap", "Ender-3 V3 CoreXY", "Ender-3 V3 SE / KE", "Ender-3 S1 / S1 Pro (Sprite)", "Ender-3 / Pro / V2 (MK8)", "Spider High-Flow", "CR-10 Series (MK8)"),
        "E3D" to listOf(
            "E3D V6 (M6)",
            "E3D V6 NozzleX",
            "E3D V6 ObXidian",
            "E3D Volcano (M6)",
            "E3D Volcano NozzleX",
            "E3D Volcano ObXidian",
            "E3D SuperVolcano (M6)",
            "E3D Revo Standard (Brass)",
            "E3D Revo High Flow (HF)",
            "E3D Revo ObXidian",
            "E3D Revo ObXidian High Flow (HF)",
            "E3D Revo HT-A / 500",
            "E3D Revo Belt / Non-Planar",
            "E3D Revo DiamondBack",
            "E3D Prusa Nextruder Brass",
            "E3D Prusa Nextruder High Flow Brass",
            "E3D Prusa Nextruder High Flow ObXidian",
            "E3D Prusa Nextruder DiamondBack",
            "E3D Prusa Nextruder V6 Adapter",
            "E3D Bambu Lab X1/P1 ObXidian",
            "E3D Bambu Lab X1/P1 DiamondBack",
            "E3D Creality K2 Plus Unicorn ObXidian",
            "E3D Creality K2 Plus Unicorn DiamondBack",
        ),
        "Elegoo" to listOf("Centauri Carbon Hotend", "Neptune 4 Plus / Max (High-Flow)", "Neptune 4 / 4 Pro", "Neptune 3 Series (V6)", "Neptune 2 (MK8)"),
        "FLSun" to listOf("S1 / S1 Pro High-Flow", "T1 / T1 Pro / T1 Max High-Flow", "V400 (Volcano)", "SR / Super Racer (Volcano)", "Q5 / QQ-S Pro (V6)"),
        "Flashforge" to listOf("Adventurer 5M / 5M Pro Quick-Release", "Adventurer 5X", "Adventurer 4 Assembly", "Adventurer 3 Cartridge", "Creator Pro (MK10)"),
        "Formlabs" to listOf("Fuse / SLS Optical (N/A)"),
        "Kingroon" to listOf("KLP1 High-Flow", "KP3S Pro V2", "KP3S / KP5 (MK8 / V6)"),
        "LulzBot" to listOf("SE / SL / M175 (E3D V6)", "HE / HS+ (Volcano / Hardened)"),
        "Phrozen" to listOf("Arco High-Flow"),
        "Prusa Research" to listOf("Nextruder (MK4 / MK4S / XL / CORE One)", "Nextruder ObXidian High-Flow", "E3D V6 (MK3S+ / MK2.5S / Mini+)"),
        "Qidi Tech" to listOf("Plus 4 Ceramic High-Flow", "Q1 Pro High-Flow", "X-Max 3 / X-Plus 3 / X-Smart 3", "X-CF Pro / I-Fast (Bimetal)"),
        "Raise3D" to listOf("V3 Nozzle (Pro2 / Pro3 / E2)", "V3 SiC / Hardened Steel", "V2H Nozzle (N-Series)"),
        "Rat Rig" to listOf("V-Core 4 (Rapido / Volcano / V6)", "V-Core 3 (V6 / Volcano / CHT)"),
        "Sovol" to listOf("SV08 High-Flow", "SV08 Micro Swiss FlowTech", "SV06 Plus / SV07 (Volcano)", "SV06 (MK8)"),
        "Tronxy" to listOf("X5SA Series (MK8 / V6)", "Crux / Moore"),
        "TwoTrees" to listOf("Sapphire / Bluer (V6 / Volcano)", "SK1 High-Flow"),
        "UltiMaker" to listOf("Print Core AA (0.25 / 0.4 / 0.8)", "Print Core BB (Support)", "Print Core CC (Abrasive / Ruby)", "UltiMaker 2+ (Olsson Block)"),
        "Voron Design" to listOf("StealthBurner / Dragon (V6)", "Rapido / UHF (Volcano)", "Revo Voron (Quick-Swap)", "Goliath / CHT High-Flow"),
        "Voxelab" to listOf("Aquila Series (MK8)", "Aries"),
        "Wanhao" to listOf("Duplicator i3 / D12 (MK8 / MK10)"),
        "Zortrax" to listOf("M200 / M300 Plus Nozzle", "M200 / Inventure"),
    )

    val universalNozzleModels: List<String> = listOf(
        "MK8 (M6)",
        "E3D V6 (M6)",
        "Volcano (M6)",
        "E3D SuperVolcano (M6)",
        "E3D Revo",
        "Micro Swiss FlowTech",
        "CHT High-Flow (M6)",
        "Bambu Style",
        "MK10 (M7)",
    )

    val nozzleDiameters: List<Double> = listOf(0.2, 0.25, 0.4, 0.6, 0.8, 1.0, 1.2)

    val nozzleMaterials: List<String> = listOf(
        "Brass",
        "Hardened Steel",
        "Stainless Steel",
        "Plated Copper",
        "CHT Brass",
        "Bimetallic (Copper + Steel)",
        "ObXidian",
        "NozzleX",
        "HT-A / 500 (CrN Coated)",
        "Ruby Tip",
        "Silicon Carbide (SiC)",
        "Tungsten Carbide",
        "DiamondBack",
    )

    val defaultFilamentMaterials: List<String> = listOf(
        "PLA",
        "PLA+",
        "PLA Matte",
        "PLA Silk",
        "PLA-CF",
        "PETG",
        "PETG HF",
        "PETG-CF",
        "ABS",
        "ASA",
        "TPU 95A",
        "TPU 90A",
        "PA / Nylon",
        "PA6-CF",
        "PA12-CF",
        "PC",
        "PCTG",
        "PP",
        "PVA",
        "PVB",
        "HIPS",
        "Wood",
    )

    fun materialsForBrand(brand: String, extraSaved: List<String> = emptyList()): List<String> {
        val exact = filamentCatalogByBrand.entries.firstOrNull {
            it.key.equals(brand.trim(), ignoreCase = true)
        }?.value
        val base = exact ?: defaultFilamentMaterials
        return (base + extraSaved).map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
    }

    fun nozzleModelsForBrand(printerBrand: String, extraSaved: List<String> = emptyList()): List<String> {
        val exact = nozzleModelsByPrinterBrand.entries.firstOrNull {
            it.key.equals(printerBrand.trim(), ignoreCase = true)
        }?.value.orEmpty()
        return (exact + universalNozzleModels + extraSaved)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
    }

    fun colorsForBrandAndMaterial(brand: String, material: String): List<FilamentColorOption> =
        FilamentColorCatalog.colorsFor(brand, material)

    fun allFilamentBrands(extraSaved: List<String> = emptyList()): List<String> =
        (filamentCatalogByBrand.keys + extraSaved)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }

    fun allPrinterBrands(extraSaved: List<String> = emptyList()): List<String> =
        (nozzleModelsByPrinterBrand.keys + extraSaved)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
}
