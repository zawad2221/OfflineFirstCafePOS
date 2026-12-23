package com.example.offlinefirstcafepos.core

fun validate(selection: Selection, product: Product, catalog: Catalog): List<Violation> =
    buildList {
        if (product.sizes.isNotEmpty() && product.sizes.none { it.id == selection.sizeId }) {
            add(Violation("size", "A size is required"))
        }
        val allowedGroups = catalog.groups.filter { it.id in product.modifierGroupIds }
        val optionToGroup = allowedGroups.flatMap { g -> g.options.map { it.id to g } }.toMap()

        selection.modifierOptions.filterValues { it > 0 }.forEach { (id, qty) ->
            if (id !in optionToGroup) add(Violation(id, "Option $id is not available for ${product.name}"))
        }

        for (g in allowedGroups) {
            val picked = g.options.mapNotNull { o -> selection.modifierOptions[o.id]?.let { o to it } }
            g.max?.let { if (picked.sumOf { p -> p.second } > it) add(Violation(g.id, "${g.name}: max $it")) }
            g.maxDistinct?.let { if (picked.size > it) add(Violation(g.id, "${g.name}: at most $it different")) }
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
                add(Violation(r.id, "${name(r.optionId)} requires at least one of [${r.targets.joinToString(",") { name(it) }}]"))
            }
            if (r.type == RuleType.EXCLUDES && present.isNotEmpty()) {
                add(Violation(r.id, "${name(r.optionId)} excludes [${present.joinToString(",") { name(it) }}]"))
            }
        }

    }
