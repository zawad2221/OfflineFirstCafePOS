package com.example.offlinefirstcafepos.core.fakeData

import com.example.offlinefirstcafepos.core.AmountOff
import com.example.offlinefirstcafepos.core.Catalog
import com.example.offlinefirstcafepos.core.Category
import com.example.offlinefirstcafepos.core.Coupon
import com.example.offlinefirstcafepos.core.HappyHour
import com.example.offlinefirstcafepos.core.ModifierGroup
import com.example.offlinefirstcafepos.core.ModifierOption
import com.example.offlinefirstcafepos.core.Product
import com.example.offlinefirstcafepos.core.Promotions
import com.example.offlinefirstcafepos.core.Rule
import com.example.offlinefirstcafepos.core.RuleType
import com.example.offlinefirstcafepos.core.Size
import java.time.LocalTime
import java.time.OffsetDateTime

fun fakeCatalog(version: Int = 1): Catalog {
    fun drink(id: String, name: String, base: Long, large: Long, vararg groups: String) =
        Product(
            id,
            name,
            Category.BEVERAGE,
            base,
            listOf(Size("R", "Regular", 0), Size("L", "Large", large)),
            groups.toList()
        )
    return Catalog(
        products = listOf(
            drink("americano", "Americano", 18000, 4000, "milk", "shots", "syrup"),
            drink(
                "latte",
                "Latte",
                if (version >= 2) 24000 else 22000,
                5000,
                "milk",
                "shots",
                "syrup"
            ),
            drink("iced_tea", "Iced Tea", 12000, 3000, "syrup"),
            Product("sandwich", "Chicken Sandwich", Category.FOOD, 32000),
            Product("veg_wrap", "Veg Wrap", Category.FOOD, 26000),
            Product("croissant", "Croissant", Category.BAKERY, 15000),
            Product("brownie", "Brownie", Category.BAKERY, 12000),
        ),
        groups = listOf(
            ModifierGroup(
                id = "milk",
                name = "Milk",
                options = listOf(
                    ModifierOption("oat", "Oat", 6000),
                    ModifierOption("almond", "Almond", 7000)
                ),
                max = 1
            ),
            ModifierGroup(
                id = "shots",
                name = "Shots",
                options = listOf(ModifierOption("extra_shot", "Extra shot", 5000)),
                max = 2
            ),
            ModifierGroup(
                id = "syrup", name = "Syrup",
                options = listOf(
                    ModifierOption("vanilla", "Vanilla", 3000),
                    ModifierOption("caramel", "Caramel", 3000),
                    ModifierOption("hazelnut", "Hazelnut", 3500)
                ),
                maxDistinct = 2, maxPerOption = 1,
            ),
        ),
        rules = listOf(
            Rule("R1", RuleType.REQUIRES, "hazelnut", setOf("oat", "almond")),
            Rule("R2", RuleType.EXCLUDES, "almond", setOf("caramel")),
        ),
        promotions = Promotions(
            bakeryGroupSize = 3,
            happyHour = HappyHour(10, LocalTime.of(15, 0), LocalTime.of(17, 0)),
            amountOff = AmountOff(100000, 8000),
            coupons = listOf(
                Coupon(
                    "DEVS10",
                    10,
                    12000,
                    OffsetDateTime.parse("2026-12-01T00:00:00+06:00").toInstant()
                )
            ),
            vatPercent = 5,
        ),
    )
}

