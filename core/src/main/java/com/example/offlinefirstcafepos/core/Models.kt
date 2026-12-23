package com.example.offlinefirstcafepos.core

import java.time.LocalTime
import java.time.Instant

enum class Category { BEVERAGE, FOOD, BAKERY }
enum class RuleType { REQUIRES, EXCLUDES }

data class Size(val id: String, val name: String, val priceInPoisha: Long)
data class ModifierOption(val id: String, val name: String, val priceInPoisha: Long)

data class ModifierGroup(
    val id: String,
    val name: String,
    val max: Int? = null,
    val maxDistinct: Int? = null,
    val maxPerOption: Int? = null,
    val options: List<ModifierOption>
)

data class Rule(val id: String, val type: RuleType, val optionId: String, val targets: Set<String>)

data class Promotions(
    val bakeryGroupSize: Int?,
    val happyHour: HappyHour?,
    val amountOff: AmountOff?,
    val coupons: List<Coupon>,
    val vatPercent: Int,
)

data class HappyHour(val percent: Int, val start: LocalTime, val end: LocalTime)
data class AmountOff(val threshold: Long, val off: Long)
data class Coupon(val code: String, val percent: Int, val cap: Long, val expiresAt: Instant)

data class Selection(
    val productId: String,
    val sizeId: String? = null,
    val modifierOptions: Map<String, Int> = emptyMap(),
)

data class OrderLine(val selection: Selection, val quantity: Int)

data class Catalog(
    val products: List<Product>,
    val groups: List<ModifierGroup>,
    val rules: List<Rule>,
    val promotions: Promotions,
)

data class Product(
    val id: String,
    val name: String,
    val category: Category,
    val basePrice: Long,
    val sizes: List<Size> = emptyList(),
    val modifierGroupIds: List<String> = emptyList(),
)

data class Violation(val id: String, val message: String)