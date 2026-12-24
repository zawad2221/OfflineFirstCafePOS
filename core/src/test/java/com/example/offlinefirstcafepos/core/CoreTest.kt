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
            Product(
                "latte",
                "Latte",
                Category.BEVERAGE,
                41000,
                listOf(Size("R", "Regular", 0)),
                listOf("milk", "shot", "syrup")
            ),
            Product("croissant", "Croissant", Category.BAKERY, 15000),
            Product("brownie", "Brownie", Category.BAKERY, 12000),
        ),
        groups = listOf(
            ModifierGroup("milk", "Milk", options = listOf(opt("oat"), opt("almond")), max = 1),
            ModifierGroup("shot", "Shots", options = listOf(opt("extra")), max = 2),
            ModifierGroup(
                "syrup",
                "Syrup",
                options = listOf(opt("vanilla"), opt("caramel"), opt("hazelnut")),
                maxDistinct = 2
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
            coupons = listOf(Coupon("DEVS10", 10, 12000, at("2026-12-01T00:00:00+06:00"))),
            vatPercent = 5,
        ),
    )

    private fun ids(size: String?, vararg options: Pair<String, Int>) =
        validate(
            Selection("latte", size, mapOf(*options)),
            catalog.products[0],
            catalog
        ).map { it.id }

    @Test
    fun tc01to04() {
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
        assertEquals(
            listOf("syrup", "R2"),
            ids("R", "almond" to 1, "caramel" to 1, "hazelnut" to 1, "vanilla" to 1)
        )
    }

    @Test
    fun `validate detects rule requirement violation`() {
        val violations = ids("R", "hazelnut" to 1)
        assertTrue(violations.any { it == "R1" })
    }

    private fun price(time: String) = priceOrder(
        listOf(
            OrderLine(Selection("latte", "R"), 2),
            OrderLine(Selection("croissant"), 2),
            OrderLine(Selection("brownie"), 2),
        ),
        catalog, "DEVS10", at(time),
    )

    private fun check(time: String, subtotal: Long, off: Long, vat: Long, payable: Long) =
        price(time).let {
            assertEquals(
                listOf(subtotal, off, vat, payable),
                listOf(it.subtotal, it.discountAmount, it.vat, it.payable)
            )
        }

    @Test
    fun tc06() = check("2026-11-20T15:30:00+06:00", 115800, 11580, 5211, 109400)
    @Test
    fun tc07() = check("2026-11-20T17:00:00+06:00", 124000, 12000, 5600, 117600)
    @Test
    fun tc08() = check("2026-12-01T15:30:00+06:00", 115800, 8000, 5390, 113200)
    @Test
    fun savesOnlyAppliedCoupon() {
        assertEquals("DEVS10", price("2026-11-20T15:30:00+06:00").couponCode)
        assertEquals(null, price("2026-12-01T15:30:00+06:00").couponCode)
    }

    @Test
    fun `validate percentage round`() = assertEquals(4703L, percentOf(94050, 5))

    @Test
    fun `validate bdt round`() = assertEquals(94000L, roundBdtHalfUp(94040))
}