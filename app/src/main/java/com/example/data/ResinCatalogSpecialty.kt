package com.example.data

/**
 * Extended SLA/MSLA/DLP 3D printing resin catalog covering engineering, industrial,
 * specialty, dental, and jewelry manufacturers.
 */
object ResinCatalogSpecialty {

    private fun c(name: String, hex: String) = FilamentColorOption(name, hex)

    private val standard = listOf(
        c("Grey", "#80878F"),
        c("Black", "#1D2024"),
        c("White", "#EEF1F4"),
        c("Clear", "#DCE8F2"),
        c("Skin / Beige", "#D9BBA0"),
        c("Red", "#C83E3B"),
        c("Blue", "#2E6AC6"),
        c("Green", "#2E9E62"),
        c("Yellow", "#E6BE36"),
    )

    private val mono = listOf(
        c("Grey", "#7D858D"),
        c("Black", "#1B1E22"),
        c("White", "#EFF2F5"),
        c("Clear", "#DFECF5"),
    )

    val brands: Map<String, Map<String, List<FilamentColorOption>>> = linkedMapOf(
        "3DJake" to linkedMapOf(
            "ecoResin" to standard,
            "Color Mix" to listOf(
                c("White", "#EFF2F4"), c("Grey", "#848B92"), c("Black", "#1D2024"),
                c("Cyan", "#28A3D6"), c("Magenta", "#D6428A"), c("Yellow", "#E6C038"),
            ),
            "Water-Washable" to mono + listOf(c("Beige", "#DCC1A4")),
        ),
        "3DMaterials" to linkedMapOf(
            "SuperFast (405 nm)" to listOf(
                c("Grey", "#7D848C"), c("Black", "#1D2024"), c("White", "#EFF2F4"),
                c("Clear", "#E0ECF2"),
            ),
            "SuperPP (Tough / Durable)" to listOf(
                c("White", "#EFF2F4"), c("Black", "#1C1F23"), c("Grey", "#7C838B"),
                c("Clear", "#DFECF2"),
            ),
            "SuperElastic" to listOf(c("Black", "#1B1E22"), c("Clear", "#E0ECF2")),
            "SuperHDT (High-Temp)" to listOf(c("Clear Amber", "#DFC294")),
            "SuperRigid" to listOf(c("Grey", "#6C737B")),
        ),
        "AmeraLabs" to linkedMapOf(
            "TGM-7 (Miniatures)" to listOf(
                c("Grey", "#7F868E"), c("Light Grey", "#A9B0B6"), c("Black", "#1D2024"),
            ),
            "DMD-21 (Detailed Models)" to listOf(c("Grey", "#767D85")),
            "AMD-3 (LED / High-Speed)" to listOf(
                c("Light Grey", "#AEB4BA"), c("Black", "#1D2024"), c("White", "#F0F2F4"),
            ),
            "XVN-50 (Tough / Engineering)" to listOf(c("Dark Grey", "#555C64")),
        ),
        "ApplyLabWork" to linkedMapOf(
            "Prototype / Concept" to listOf(
                c("Grey", "#7F868E"), c("White", "#EFF2F4"), c("Black", "#1D2024"),
                c("Cyan", "#359CC9"), c("Beige", "#DAC3A8"),
            ),
            "Flexible / Flex BT" to listOf(c("Translucent", "#E0ECF2"), c("Black", "#1D2024")),
            "Castable / Castable Plus" to listOf(c("Cyan", "#2E91BA"), c("Emerald", "#2E966C")),
            "Engineering / High-Temp" to listOf(c("Amber", "#D8A564"), c("Grey", "#6E757D")),
            "DLP SG Clear (Surgical Guide)" to listOf(c("Clear", "#E4EEF4")),
        ),
        "Asiga" to linkedMapOf(
            "DentaMODEL" to listOf(c("Almond", "#DEC6AA"), c("Grey", "#868D94")),
            "DentaSTUDY" to listOf(c("Vibrant White", "#F2F4F6")),
            "DentaGUIDE" to listOf(c("Clear", "#E4EEF4")),
            "Jewelry Casting" to listOf(c("Red", "#B83A3A"), c("Blue", "#2E6AC6")),
        ),
        "B9Creations" to linkedMapOf(
            "B9 Dental" to listOf(c("Grey", "#7E858C"), c("Beige", "#DAC1A4"), c("White", "#EFF2F4")),
            "B9 Castable (Emerald / Yellow / Cherry)" to listOf(
                c("Emerald Green", "#2B8A66"), c("Yellow", "#E0BE38"), c("Cherry Red", "#B83A3E"),
            ),
            "B9 Resilient / Engineering" to listOf(c("Black", "#1C1F23"), c("Grey", "#707780")),
        ),
        "BASF Forward AM / Ultracur3D" to linkedMapOf(
            "RG 35 (Rigid)" to listOf(c("Clear", "#E0ECF2"), c("Grey", "#7D848C")),
            "RG 50 (Rigid)" to listOf(c("Clear", "#E0ECF2")),
            "RG 1100 (High-Temp Rigid)" to listOf(c("Black", "#1C1F23"), c("Translucent", "#DCE6EE")),
            "ST 45 (Tough)" to listOf(c("Clear", "#DFEBF2"), c("Black", "#1E2226")),
            "ST 80 (Tough)" to listOf(c("White", "#EFF2F4"), c("Black", "#1D2024")),
            "EL 60 / EL 150 (Elastic)" to listOf(c("Clear", "#E0ECF2"), c("Black", "#1D2024")),
            "HT 300 (High-Temp)" to listOf(c("Clear Amber", "#DFC294")),
        ),
        "BlueCast" to linkedMapOf(
            "X-One" to listOf(c("Deep Blue", "#244C8F")),
            "X-Wax" to listOf(c("Natural Wax", "#D9D2B8")),
            "X5 Castable" to listOf(c("Deep Blue", "#224B8A")),
            "Blue Dental Cast" to listOf(c("Dental Blue", "#275A9E")),
        ),
        "Dreve (FotoDent)" to linkedMapOf(
            "FotoDent Model / Biobased" to listOf(
                c("Beige", "#DCC3A6"), c("Grey", "#888E94"), c("White", "#F0F2F4"),
            ),
            "FotoDent Splint / Tray" to listOf(c("Clear", "#E4EEF4")),
            "FotoDent Cast" to listOf(c("Red", "#B84040"), c("Green", "#369468")),
        ),
        "Epax" to linkedMapOf(
            "Hard & Tough" to listOf(c("Grey", "#7B828A"), c("Black", "#1D2024"), c("White", "#EFF2F4")),
            "Standard" to mono + listOf(c("Clear Blue", "#4A90D6"), c("Beige", "#DCC1A4")),
            "Water-Washable" to mono,
            "Rapid" to listOf(c("Grey", "#80878E"), c("Black", "#1D2024")),
        ),
        "Eryone" to linkedMapOf(
            "Standard UV" to standard,
            "Water-Washable" to mono + listOf(c("Beige", "#DCC2A6"), c("Blue", "#3E7CC4")),
            "Tough / Nylon-Like" to listOf(c("Grey", "#777E86"), c("Black", "#1D2024")),
        ),
        "Flashforge" to linkedMapOf(
            "Standard" to mono + listOf(c("Red", "#C8423F"), c("Blue", "#3472C9"), c("Skin", "#DFC0A4")),
            "Water-Washable" to mono + listOf(c("Skin", "#DFC0A4")),
            "ABS-Like" to mono,
            "Flexible" to listOf(c("Black", "#1D2024"), c("Clear", "#DFEBF2")),
            "High-Temp" to listOf(c("Amber", "#D49B54"), c("Grey", "#707780")),
        ),
        "FunToDo" to linkedMapOf(
            "Standard / Snow White" to listOf(
                c("Snow White", "#F2F4F6"), c("Grey", "#80878F"), c("Black", "#1D2024"),
                c("Deep Red", "#B83535"), c("Deep Blue", "#2B5CAD"),
            ),
            "Nano Clear" to listOf(c("Clear", "#E6F0F6")),
            "Industrial Blend" to listOf(c("Black", "#1C1F23"), c("Grey", "#6C737B")),
            "Castable Blend" to listOf(c("Red", "#C23B3B"), c("Green", "#309166")),
            "Dentifix (Dental)" to listOf(c("Beige", "#DCC3A6"), c("Orange", "#DC8438")),
        ),
        "Geeetech" to linkedMapOf(
            "Standard" to standard,
            "Water-Washable" to mono,
            "ABS-Like" to mono,
        ),
        "Harz Labs" to linkedMapOf(
            "Basic / Model" to listOf(
                c("Grey", "#7E858C"), c("Black", "#1D2024"), c("White", "#EFF2F4"),
                c("Clear", "#DFECF2"), c("Peach", "#DFBFA2"),
            ),
            "Industrial ABS / Tough" to listOf(c("Black", "#1C1F23"), c("Grey", "#707780")),
            "Castable" to listOf(c("Cherry", "#A83548"), c("Violet", "#744AA0")),
            "Dental Model / Clear" to listOf(
                c("Dental Peach", "#DFC0A4"), c("Clear", "#E4EEF4"), c("Orange Guide", "#DC853A"),
            ),
            "High-Temp" to listOf(c("Grey", "#666C74"), c("Clear Amber", "#DCBE8C")),
        ),
        "Jamg He" to linkedMapOf(
            "Standard" to standard,
            "ABS-Like" to mono + listOf(c("Beige", "#DCC2A6")),
            "Water-Washable" to mono + listOf(c("Blue", "#3F86C9"), c("Green", "#3FA370")),
            "Flexible" to listOf(c("Clear", "#DFECF2"), c("Black", "#1D2024")),
            "High-Temp" to listOf(c("Clear Amber", "#DCBE8E"), c("Grey", "#6D747C")),
            "Castable" to listOf(c("Green", "#2E9464"), c("Blue", "#2E6AC6"), c("Purple", "#7B4CA8")),
        ),
        "Jayo" to linkedMapOf(
            "Standard" to standard,
            "ABS-Like" to mono + listOf(c("Dark Grey", "#555B62"), c("Skin", "#DFC0A4")),
            "Water-Washable" to mono + listOf(c("Skin", "#DFC0A4")),
        ),
        "Keystone (KeyPrint)" to linkedMapOf(
            "KeySplint Hard / Soft" to listOf(c("Clear", "#E5EEF4")),
            "KeyDenture Base / Try-In" to listOf(
                c("Light Pink", "#E5A8B5"), c("Dark Pink", "#CC7F90"), c("Opaque Pink", "#D99AA8"),
            ),
            "KeyGuard" to listOf(c("Clear", "#E5EEF4")),
            "KeyModel / KeyGuide" to listOf(
                c("Light Beige", "#DEC6AA"), c("Grey", "#888E94"), c("Translucent Orange", "#DC8A42"),
            ),
        ),
        "Kingroon" to linkedMapOf(
            "Standard UV" to standard,
            "ABS-Pro" to mono + listOf(c("Blue", "#326EC6"), c("Red", "#C8423F")),
        ),
        "Loctite (Henkel)" to linkedMapOf(
            "IND405 (Clear Tough)" to listOf(c("Clear", "#E4EEF4")),
            "IND406 (High-Temp)" to listOf(c("Black", "#1D2024")),
            "IND475 (Elastomer)" to listOf(c("Black", "#1B1E22")),
            "PRO476 (Tough)" to listOf(c("Black", "#1D2024"), c("White", "#EFF2F4")),
            "IND147 (High-Temp Rigid)" to listOf(c("Black", "#1C1F23")),
            "MED412 (Medical Tough)" to listOf(c("Clear", "#E4EEF4")),
        ),
        "Monocure 3D" to linkedMapOf(
            "Rapid" to listOf(
                c("Grey", "#80878E"), c("Black", "#1D2024"), c("White", "#EFF2F4"),
                c("Clear", "#E0ECF2"), c("Gunmetal", "#555C64"),
            ),
            "Tough" to listOf(c("Grey", "#787F87"), c("Black", "#1D2024")),
            "Flex100 (Additive)" to listOf(c("Clear", "#E2ECF2")),
            "CMYK Pigments" to listOf(
                c("Cyan", "#00AEEF"), c("Magenta", "#EC008C"), c("Yellow", "#FFF200"),
                c("Black", "#1B1E22"),
            ),
        ),
        "NextDent" to linkedMapOf(
            "C&B MFH (Crowns & Bridges)" to listOf(
                c("BL (Bleach)", "#F0EEE9"), c("N1", "#E6D8C3"), c("N1.5", "#DECBB1"),
                c("N2", "#D5BFA0"), c("N2.5", "#CCB391"), c("N3", "#C2A682"),
            ),
            "Denture 3D+" to listOf(
                c("Dark Pink", "#C77A8B"), c("Light Pink", "#E4AAB7"),
                c("Opaque Pink", "#D694A3"), c("Translucent Pink", "#E6BAC4"),
            ),
            "Crowntec" to listOf(
                c("SW (Bleach)", "#F1EFEA"), c("B1", "#E6DEC9"), c("A1", "#E1D3B9"),
                c("A2", "#D7C4A4"), c("A3", "#CBAF89"),
            ),
            "SG (Surgical Guide) / Model" to listOf(
                c("Translucent Orange", "#DC883D"), c("Sand", "#D8C4A8"), c("Grey", "#868D94"),
            ),
        ),
        "Nova3D" to linkedMapOf(
            "Standard" to mono + listOf(c("Red", "#C8423F"), c("Blue", "#3472C9"), c("Skin", "#DFC0A4")),
            "High Tough" to listOf(c("Grey", "#787F87"), c("Black", "#1D2024"), c("White", "#EFF2F4")),
            "Water-Washable" to mono,
            "High Clear" to listOf(c("Ultra Clear", "#EAF3F8")),
            "Flexible" to listOf(c("Black", "#1D2024"), c("Clear", "#DFECF2")),
        ),
        "Peopoly" to linkedMapOf(
            "Moai Standard" to listOf(
                c("Grey", "#80878E"), c("White", "#EFF2F4"), c("Black", "#1D2024"),
                c("Clear", "#E0ECF2"), c("Green", "#3BA66B"),
            ),
            "Tough" to listOf(c("Grey", "#737A82"), c("Black", "#1D2024")),
            "High Temp" to listOf(c("Amber", "#D49B54")),
            "Deft" to listOf(c("White", "#F0F2F4"), c("Grey", "#7B828A")),
        ),
        "PrimaCreator" to linkedMapOf(
            "VALUE Standard" to standard,
            "Water-Washable" to mono + listOf(c("Beige", "#DCC1A4")),
            "Flexible" to listOf(c("Clear", "#DFECF2"), c("Black", "#1D2024")),
            "High Detail" to listOf(c("Grey", "#7A8189"), c("White", "#EFF2F4")),
            "Dental Castable" to listOf(c("Green", "#2E9464"), c("Blue", "#2E6AC6")),
        ),
        "Prusament Resin" to linkedMapOf(
            "Tough" to listOf(
                c("Prusa Orange", "#FA6831"), c("Anthracite Grey", "#555A60"),
                c("Rich Black", "#1C1F23"), c("Signal White", "#F0F2F4"),
                c("Clear", "#E0ECF2"), c("Azure Blue", "#2E7AC6"),
            ),
            "Flex" to listOf(c("Clear", "#DFECF2"), c("Black", "#1D2024")),
            "BioBased60" to listOf(
                c("Natural", "#DFD9CA"), c("Black", "#1E2226"), c("Grey", "#7E858C"),
            ),
            "Model" to listOf(
                c("Warm Grey", "#8E8B84"), c("Alabaster White", "#EDEBE4"),
            ),
        ),
        "SainSmart" to linkedMapOf(
            "Standard Rapid" to mono + listOf(c("Clear Blue", "#4A90D6"), c("Red", "#C8423F")),
            "Water-Washable" to mono,
        ),
        "SprintRay" to linkedMapOf(
            "OnX Tough 2 / OnX Array" to listOf(
                c("Bleach", "#F0EEE9"), c("A1", "#E2D4BA"), c("A2", "#D8C5A5"),
            ),
            "Midas Restore" to listOf(
                c("Bleach", "#F1EFEA"), c("B1", "#E6DEC9"), c("A1", "#E1D3B9"), c("A2", "#D7C4A4"),
            ),
            "Retainer / Apex / SportsGuard" to listOf(c("Clear", "#E5EEF4")),
            "Precision Guide / Model" to listOf(
                c("Translucent", "#E0ECF2"), c("Blue", "#4A86B8"), c("Almond", "#DEC6AA"),
                c("Grey", "#868D94"),
            ),
        ),
        "Uniformation" to linkedMapOf(
            "High-Precision 8K / 16K" to listOf(
                c("Grey", "#7A8189"), c("Dark Grey", "#525860"), c("White", "#EFF2F4"),
                c("Black", "#1D2024"),
            ),
            "ABS-Like" to mono,
            "Water-Washable" to mono,
        ),
    )
}
