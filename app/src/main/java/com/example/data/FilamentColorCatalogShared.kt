package com.example.data

/**
 * Curated per-material color palettes for the remaining 31 filament brands
 * in WorkshopCatalog so every brand/material pair offers a swatch dropdown.
 */
object FilamentColorCatalogShared {

    private val standardColors = listOf(
        FilamentColorOption("Black", "#121212"),
        FilamentColorOption("White", "#FFFFFF"),
        FilamentColorOption("Grey", "#808080"),
        FilamentColorOption("Dark Grey", "#4D5054"),
        FilamentColorOption("Light Grey", "#C5C8CA"),
        FilamentColorOption("Silver", "#B5B9BD"),
        FilamentColorOption("Red", "#C62828"),
        FilamentColorOption("Orange", "#FF6A13"),
        FilamentColorOption("Yellow", "#FFD400"),
        FilamentColorOption("Green", "#2E9E47"),
        FilamentColorOption("Blue", "#0057B8"),
        FilamentColorOption("Light Blue", "#56B7E6"),
        FilamentColorOption("Cyan", "#00AEEF"),
        FilamentColorOption("Purple", "#6A3E99"),
        FilamentColorOption("Pink", "#F28BA8"),
        FilamentColorOption("Brown", "#6F4E37"),
        FilamentColorOption("Beige", "#EBD9C1"),
        FilamentColorOption("Gold", "#D4AF37"),
    )

    private val matteColors = listOf(
        FilamentColorOption("Matte Black", "#1C1C1E"),
        FilamentColorOption("Matte White", "#F4F2EC"),
        FilamentColorOption("Matte Grey", "#8A8C94"),
        FilamentColorOption("Matte Dark Grey", "#525558"),
        FilamentColorOption("Matte Red", "#C94750"),
        FilamentColorOption("Terracotta", "#B15533"),
        FilamentColorOption("Matte Orange", "#E98A54"),
        FilamentColorOption("Matte Yellow", "#F0D16B"),
        FilamentColorOption("Olive Green", "#6B7440"),
        FilamentColorOption("Mint Green", "#98DBC6"),
        FilamentColorOption("Ice Blue", "#A3D8E1"),
        FilamentColorOption("Navy Blue", "#1D3557"),
        FilamentColorOption("Lavender", "#B5A6CE"),
        FilamentColorOption("Sakura Pink", "#E8AFCF"),
        FilamentColorOption("Beige / Khaki", "#D8C6A8"),
        FilamentColorOption("Earth Brown", "#6F5034"),
    )

    private val silkColors = listOf(
        FilamentColorOption("Silk White", "#F7F7F7"),
        FilamentColorOption("Silk Black", "#181818"),
        FilamentColorOption("Silk Silver", "#C9CED4"),
        FilamentColorOption("Silk Gold", "#E0B646"),
        FilamentColorOption("Silk Rose Gold", "#C9968E"),
        FilamentColorOption("Silk Copper", "#B86B43"),
        FilamentColorOption("Silk Bronze", "#9C7A4C"),
        FilamentColorOption("Silk Red", "#C92A2A"),
        FilamentColorOption("Silk Green", "#2B9E5B"),
        FilamentColorOption("Silk Blue", "#1D70B8"),
        FilamentColorOption("Silk Cyan", "#2CB5C9"),
        FilamentColorOption("Silk Purple", "#7A52AA"),
        FilamentColorOption("Silk Pink", "#EB8BA8"),
        FilamentColorOption("Silk Rainbow", "#D975A6"),
    )

    private val dualSilkColors = listOf(
        FilamentColorOption("Red-Blue", "#7A3B8E"),
        FilamentColorOption("Gold-Silver", "#CFC090"),
        FilamentColorOption("Blue-Green", "#2A9D8F"),
        FilamentColorOption("Pink-Purple", "#C570B8"),
        FilamentColorOption("Gold-Green-Purple", "#8C9A48"),
        FilamentColorOption("Black-Red-Gold", "#7A3F2B"),
        FilamentColorOption("Silk Rainbow", "#D975A6"),
    )

    private val petgColors = listOf(
        FilamentColorOption("Black", "#121212"),
        FilamentColorOption("White", "#FFFFFF"),
        FilamentColorOption("Grey", "#808080"),
        FilamentColorOption("Transparent / Clear", "#EFEFEF"),
        FilamentColorOption("Red", "#C62828"),
        FilamentColorOption("Orange", "#FF6A13"),
        FilamentColorOption("Yellow", "#FFD400"),
        FilamentColorOption("Green", "#2E9E47"),
        FilamentColorOption("Blue", "#0057B8"),
        FilamentColorOption("Purple", "#6A3E99"),
        FilamentColorOption("Translucent Blue", "#4A90E2"),
        FilamentColorOption("Translucent Green", "#4CAF50"),
        FilamentColorOption("Translucent Red", "#E53935"),
    )

    private val engineeringColors = listOf(
        FilamentColorOption("Black", "#141414"),
        FilamentColorOption("White", "#FFFFFF"),
        FilamentColorOption("Grey", "#808080"),
        FilamentColorOption("Dark Grey", "#4D5054"),
        FilamentColorOption("Red", "#C62828"),
        FilamentColorOption("Blue", "#0057B8"),
        FilamentColorOption("Orange", "#FF6A13"),
        FilamentColorOption("Yellow", "#FFD400"),
        FilamentColorOption("Green", "#2E9E47"),
        FilamentColorOption("Natural", "#ECE6D4"),
    )

    private val tpuColors = listOf(
        FilamentColorOption("Black", "#141414"),
        FilamentColorOption("White", "#FFFFFF"),
        FilamentColorOption("Grey", "#808080"),
        FilamentColorOption("Transparent / Clear", "#EFEFEF"),
        FilamentColorOption("Red", "#C62828"),
        FilamentColorOption("Orange", "#FF6A13"),
        FilamentColorOption("Yellow", "#FFD400"),
        FilamentColorOption("Green", "#2E9E47"),
        FilamentColorOption("Blue", "#0057B8"),
    )

    private val glowColors = listOf(
        FilamentColorOption("Glow Green", "#A1FFAC"),
        FilamentColorOption("Glow Blue", "#7AC0E9"),
        FilamentColorOption("Glow Yellow", "#F8FF80"),
        FilamentColorOption("Glow Pink", "#F17B8F"),
        FilamentColorOption("Glow Orange", "#FF9D5B"),
    )

    private val woodColors = listOf(
        FilamentColorOption("Natural Wood", "#C89B6B"),
        FilamentColorOption("Birch / Light Wood", "#DFC6A2"),
        FilamentColorOption("Oak", "#C49A6C"),
        FilamentColorOption("Walnut / Dark Wood", "#5C4033"),
        FilamentColorOption("Bamboo", "#D9C398"),
    )

    private val marbleStoneColors = listOf(
        FilamentColorOption("White Marble", "#EAE6DF"),
        FilamentColorOption("Limestone", "#D5CEC0"),
        FilamentColorOption("Grey Marble", "#909497"),
        FilamentColorOption("Granite", "#7D7B75"),
        FilamentColorOption("Terracotta Stone", "#B86E54"),
    )

    private val glitterGalaxyColors = listOf(
        FilamentColorOption("Galaxy Black", "#2C2E30"),
        FilamentColorOption("Galaxy Silver", "#A6A9AA"),
        FilamentColorOption("Galaxy Gold", "#CEA629"),
        FilamentColorOption("Galaxy Blue", "#23395D"),
        FilamentColorOption("Galaxy Green", "#2F4F3E"),
        FilamentColorOption("Galaxy Purple", "#4D3668"),
        FilamentColorOption("Galaxy Red", "#7A2836"),
    )

    private val metalColors = listOf(
        FilamentColorOption("Bronze", "#9C7A4C"),
        FilamentColorOption("Copper", "#B86B43"),
        FilamentColorOption("Brass", "#C5A059"),
        FilamentColorOption("Steel", "#7D8287"),
        FilamentColorOption("Iron", "#4F5255"),
    )

    private val carbonFiberColors = listOf(
        FilamentColorOption("Black", "#1A1A1A"),
        FilamentColorOption("Dark Grey", "#3F4347"),
    )

    private val clearBlackWhite = listOf(
        FilamentColorOption("Transparent / Clear", "#F2F2F2"),
        FilamentColorOption("Black", "#141414"),
        FilamentColorOption("White", "#FFFFFF"),
    )

    private val naturalAndBlack = listOf(
        FilamentColorOption("Natural", "#EAE5D8"),
        FilamentColorOption("Black", "#1A1A1A"),
    )

    private val supportColors = listOf(
        FilamentColorOption("Natural / Clear", "#E8E2CF"),
        FilamentColorOption("White", "#F5F5F5"),
    )

    private val brandOverrides: Map<String, Map<String, List<FilamentColorOption>>> = linkedMapOf(
        "ColorFabb" to linkedMapOf(
            "BronzeFill" to listOf(FilamentColorOption("Bronze", "#9C7A4C")),
            "CopperFill" to listOf(FilamentColorOption("Copper", "#B86B43")),
            "BrassFill" to listOf(FilamentColorOption("Brass", "#C5A059")),
            "SteelFill" to listOf(FilamentColorOption("Steel", "#7D8287")),
            "WoodFill" to woodColors,
            "CorkFill" to listOf(FilamentColorOption("Natural Cork", "#A67C52")),
            "XT-CF20" to carbonFiberColors,
            "PA-CF Low Warp" to carbonFiberColors,
        ),
        "Eryone" to linkedMapOf(
            "Burnt Titanium" to listOf(
                FilamentColorOption("Burnt Titanium", "#5B4F7A"),
                FilamentColorOption("Titanium Silver", "#949BA3"),
            ),
            "Silk Rainbow" to listOf(
                FilamentColorOption("Rainbow", "#D975A6"),
                FilamentColorOption("Summer Rainbow", "#F5A623"),
                FilamentColorOption("Aurora Rainbow", "#5AC8FA"),
            ),
        ),
        "Proto-pasta" to linkedMapOf(
            "Composite Metal-Fill HTPLA" to metalColors,
            "Conductive PLA" to listOf(FilamentColorOption("Conductive Black", "#1C1C1C")),
            "Magnetic Iron PLA" to listOf(FilamentColorOption("Magnetic Iron", "#4A4D50")),
            "Glitter Flake HTPLA" to glitterGalaxyColors,
            "Matte Fiber HTPLA" to matteColors,
        ),
        "FormFutura" to linkedMapOf(
            "EasyWood" to woodColors,
            "EasyCork" to listOf(FilamentColorOption("Cork", "#A67C52")),
            "StoneFil" to marbleStoneColors,
            "AquaSolve PVA" to supportColors,
            "CarbonFil PETG-CF" to carbonFiberColors,
            "Styx PA6-CF" to carbonFiberColors,
        ),
        "UltiMaker" to linkedMapOf(
            "Breakaway" to listOf(FilamentColorOption("White", "#F2F2F2")),
            "PVA" to supportColors,
            "PET CF" to listOf(FilamentColorOption("Black", "#1A1A1A"), FilamentColorOption("Grey", "#6E7073"), FilamentColorOption("Blue", "#2E5B9A")),
        ),
        "Amolen" to linkedMapOf(
            "PLA Temp Color Change" to listOf(
                FilamentColorOption("Red-Yellow", "#E05A47"),
                FilamentColorOption("Blue-White", "#5B9BD5"),
                FilamentColorOption("Purple-Pink", "#8E44AD"),
                FilamentColorOption("Green-Yellow", "#4CAF50"),
            ),
        ),
    )

    fun colorsFor(brand: String, material: String): List<FilamentColorOption> {
        val exact = brandOverrides.entries.firstOrNull {
            it.key.equals(brand.trim(), ignoreCase = true)
        }?.value?.entries?.firstOrNull {
            it.key.equals(material.trim(), ignoreCase = true)
        }?.value
        if (!exact.isNullOrEmpty()) return exact

        return inferColorsForMaterial(material)
    }

    private fun inferColorsForMaterial(material: String): List<FilamentColorOption> {
        val m = material.trim().lowercase()
        return when {
            m.contains("cf") || m.contains("carbon") || m.contains("peek") || m.contains("pps") || m.contains("ppa") -> carbonFiberColors
            m.contains("gf") || m.contains("gk") -> listOf(
                FilamentColorOption("Black", "#1A1A1A"),
                FilamentColorOption("Grey", "#787C80"),
                FilamentColorOption("Natural", "#ECE6D4"),
            )
            m.contains("pva") || m.contains("bvoh") || m.contains("breakaway") || m.contains("support") -> supportColors
            m.contains("wood") || m.contains("cork") -> woodColors
            m.contains("bronze") || m.contains("copper") || m.contains("brass") || m.contains("steel") || m.contains("metal") || m.contains("iron") -> metalColors
            m.contains("glow") || m.contains("luminous") -> glowColors
            m.contains("marble") || m.contains("stone") || m.contains("mineral") -> marbleStoneColors
            m.contains("galaxy") || m.contains("glitter") || m.contains("sparkle") || m.contains("star") || m.contains("stellar") -> glitterGalaxyColors
            m.contains("dual") || m.contains("tri-color") || m.contains("rainbow") || m.contains("magic") -> dualSilkColors
            m.contains("silk") || m.contains("fibersilk") -> silkColors
            m.contains("matte") || m.contains("matt") || m.contains("pastel") -> matteColors
            m.contains("transparent") || m.contains("clear") || m.contains("hdglass") || m.contains("pvb") -> clearBlackWhite
            m.contains("tpu") || m.contains("tpe") || m.contains("flex") -> tpuColors
            m.contains("petg") || m.contains("pet-g") || m.contains("pctg") || m.contains("cpe") -> petgColors
            m.contains("pa") || m.contains("nylon") || m.contains("pp") -> naturalAndBlack
            m.contains("pc") -> clearBlackWhite
            m.contains("lw-") || m.contains("air") -> naturalAndBlack
            m.contains("abs") || m.contains("asa") || m.contains("hips") -> engineeringColors
            else -> standardColors
        }
    }
}
