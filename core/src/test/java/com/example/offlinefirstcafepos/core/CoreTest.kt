package com.example.offlinefirstcafepos.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime
import java.time.OffsetDateTime

class CoreTest {

    private fun at(s: String) = OffsetDateTime.parse(s).toInstant()
    private fun opt(id: String) = ModifierOption(id, id, 0)

    private val catalog = Catalog(
        products = listOf(
            Product("latte", "Latte", Category.BEVERAGE, 41000, listOf(Size("R", "Regular", 0)), listOf("milk", "shot", "syrup")),
            Product("croissant", "Croissant", Category.BAKERY, 15000),
            Product("brownie", "Brownie", Category.BAKERY, 12000),
        ),
        groups = listOf(
            ModifierGroup("milk", "Milk", options = listOf(opt("oat"), opt("almond")), max = 1),
            ModifierGroup("shot", "Shots", options = listOf(opt("extra")), max = 2),
            ModifierGroup("syrup", "Syrup", options = listOf(opt("vanilla"), opt("caramel"), opt("hazelnut")), maxDistinct = 2),
        ),
        rules = listOf(
            Rule("R1", RuleType.REQUIRES, "hazelnut", setOf("oat", "almond")),
            Rule("R2", RuleType.EXCLUDES, "almond", setOf("caramel")),
        ),
        promotions = Promotions(
            bakeryGroupSize = 3,
            happyHour = HappyHour(10, LocalTime.of(15, 0), LocalTime.of(17, 0)),
            amountOff = AmountOff(100000, 8000),
            coupons = listOf(Coupon("DEVS10", 10, 12000, at("2026-12-01T00:00:00+06:00"))),
            vatPercent = 5,
        ),
    )

    private fun ids(size: String?, vararg options: Pair<String, Int>) =
        validate(Selection("latte", size, mapOf(*options)), catalog.products[0], catalog).map { it.id }

    @Test fun tc01to04() {
        `validate returns violation when required size is missing`()
        `validate returns violations for group limit`()
        `validate detects rule requirement violation`()
        `validate detects rule exclusion violation`()
    }

    @Test
    fun `validate returns violation when required size is missing`() {
        assertEquals(listOf("size"), ids(null))
    }

    @Test
    fun `validate returns violations for group limit`() {
        assertEquals(listOf("shot"), ids("R", "extra" to 3))
    }

    @Test
    fun `validate detects rule exclusion violation`() {
        assertEquals(listOf("syrup", "R2"), ids("R", "almond" to 1, "caramel" to 1, "hazelnut" to 1, "vanilla" to 1))
    }

    @Test
    fun `validate detects rule requirement violation`() {
        val violations = ids("R", "hazelnut" to 1)
        assertTrue(violations.any { it == "R1" })
    }
}