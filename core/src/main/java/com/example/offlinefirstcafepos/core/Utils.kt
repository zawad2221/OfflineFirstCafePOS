package com.example.offlinefirstcafepos.core

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant

fun validate(selection: Selection, product: Product, catalog: Catalog): List<Violation> =
    buildList {
        if (product.sizes.isNotEmpty() && product.sizes.none { it.id == selection.sizeId }) {
            add(Violation("size", "A size is required"))
        }
        val allowedGroups = catalog.groups.filter { it.id in product.modifierGroupIds }
        val optionToGroup = allowedGroups.flatMap { g -> g.options.map { it.id to g } }.toMap()

        selection.modifierOptions.filterValues { it > 0 }.forEach { (id, qty) ->
            if (id !in optionToGroup) add(
                Violation(
                    id,
                    "Option $id is not available for ${product.name}"
                )
            )
        }

        for (g in allowedGroups) {
            val picked =
                g.options.mapNotNull { o -> selection.modifierOptions[o.id]?.let { o to it } }
            g.max?.let {
                if (picked.sumOf { p -> p.second } > it) add(
                    Violation(
                        g.id,
                        "${g.name}: max $it"
                    )
                )
            }
            g.maxDistinct?.let {
                if (picked.size > it) add(
                    Violation(
                        g.id,
                        "${g.name}: at most $it different"
                    )
                )
            }
            g.maxPerOption?.let { limit ->
                picked.filter { it.second > limit }
                    .forEach { add(Violation(g.id, "${it.first.name}: max $limit")) }
            }
        }

        val names = catalog.groups.flatMap { it.options }.associate { it.id to it.name }
        fun name(id: String) = names[id] ?: id

        for (r in catalog.rules.filter { it.optionId in selection.modifierOptions }) {
            val present = r.targets.filter { it in selection.modifierOptions }
            if (r.type == RuleType.REQUIRES && present.isEmpty()) {
                add(
                    Violation(
                        r.id,
                        "${name(r.optionId)} requires at least one of [${
                            r.targets.joinToString(",") {
                                name(it)
                            }
                        }]"
                    )
                )
            }
            if (r.type == RuleType.EXCLUDES && present.isNotEmpty()) {
                add(
                    Violation(
                        r.id,
                        "${name(r.optionId)} excludes [${present.joinToString(",") { name(it) }}]"
                    )
                )
            }
        }

    }

internal fun percentOf(amountInPoisha: Long, percent: Int): Long =
    BigDecimal.valueOf(amountInPoisha)
        .multiply(BigDecimal.valueOf(percent.toLong()))
        .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
        .longValueExact()

internal fun roundBdtHalfUp(amountPoisha: Long): Long {
    val bdt = BigDecimal.valueOf(amountPoisha)
        .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
        .longValueExact()
    return bdt * 100L
}

fun priceOrder(
    lines: List<OrderLine>,
    catalog: Catalog,
    coupon: String?,
    serverTime: Instant
): PriceBreakdown {
    val promo = catalog.promotions
    val products = lines.map { line ->
        val p = catalog.products.first { it.id == line.selection.productId }
        p
    }
    val optionPrices = catalog.groups.flatMap { it.options }.associate { it.id to it.priceInPoisha }

    val bakeryUnits = mutableListOf<Long>()

    val unitsPrice = lines.mapIndexed { i, line ->
        val p = products[i]
        val size = p.sizes.firstOrNull { it.id == line.selection.sizeId }?.priceInPoisha ?: 0
        val modifierOptionPrice =
            line.selection.modifierOptions.entries.sumOf { optionPrices.getValue(it.key) * it.value }
        val unitPrice = p.basePrice + size + modifierOptionPrice
        if (p.category == Category.BAKERY) {
            repeat(line.quantity) { bakeryUnits.add(unitPrice) }
        }
        unitPrice
    }

    val p1 = promo.bakeryGroupSize?.let {
        val freeBakeryCount = bakeryUnits.size / 3
        bakeryUnits.sorted().take(freeBakeryCount).sum()
    } ?: 0

    val localTime = serverTime.atZone(DHAKA).toLocalTime()
    val isHappyHour =
        promo.happyHour?.takeIf { localTime >= it.start && localTime < it.end } != null

    val linePrice = lines.mapIndexed { i, line ->
        val p = products[i]
        val total = unitsPrice[i] * line.quantity
        PricedLine(
            line = line, name = products[i].name, unitPrice = unitsPrice[i],
            total = total,
            category = p.category,
            quantity = line.quantity
        )
    }

    val p2 = if (isHappyHour) {
        linePrice.filter { it.category == Category.BEVERAGE }
            .sumOf { percentOf(it.total, promo.happyHour.percent) }
    } else 0L

    val subtotal = linePrice.sumOf { it.total } - p1 - p2

    val amountOff = promo.amountOff?.takeIf { subtotal >= it.threshold }?.off ?: 0L
    val enteredCoupon = coupon?.trim()?.takeIf { it.isNotEmpty() }
    val matchedCoupon =
        promo.coupons.firstOrNull { it.code.equals(enteredCoupon, ignoreCase = true) }
    val validCoupon = matchedCoupon?.takeIf { serverTime < it.expiresAt }
    val couponOff = validCoupon?.let { minOf(percentOf(subtotal, it.percent), it.cap) } ?: 0L

    val discount = when {
        couponOff > amountOff -> Discount.COUPON
        amountOff > 0 -> Discount.AMOUNT_OFF
        else -> Discount.NONE
    }

    val off = minOf(subtotal, maxOf(amountOff, couponOff))
    val status = when {
        enteredCoupon == null -> CouponStatus.NOT_ENTERED
        matchedCoupon == null -> CouponStatus.UNKNOWN
        validCoupon == null -> CouponStatus.EXPIRED
        discount == Discount.COUPON -> CouponStatus.APPLIED
        else -> CouponStatus.NOT_BEST
    }
    val discountedSubtotal = (subtotal - off).coerceAtLeast(0L)

    val vat = percentOf(subtotal - off, promo.vatPercent)
    val payable = roundBdtHalfUp(discountedSubtotal + vat)
    return PriceBreakdown(
        lines = linePrice,
        bakeryDiscount = p1,
        happyHourDiscount = p2,
        subtotal = subtotal,
        discount = discount,
        discountAmount = off,
        couponStatus = status,
        couponCode = matchedCoupon?.code?.takeIf { discount == Discount.COUPON },
        vat = vat,
        payable = payable
    )
}
