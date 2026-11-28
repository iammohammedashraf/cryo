// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.data

/**
 * Personal edition: the owner's category set (names, icons, colors, sub-categories), copied by hand from the
 * categories of his own tracker. No transactions or other data. English-only. See docs/PERSONAL_EDITION.md.
 */
object CashewCategories {
    class S(val name: String, val income: Boolean, val icon: String, private val rgb: Long, val parent: String?) {
        val color: Int get() = (0xFF000000L or rgb).toInt()
    }

    private const val I = true
    private const val E = false

    val specs: List<S> = listOf(
        S("Income", I, "wallet", 0x00611A, null),
        S("Salary", I, "money", 0x155724, "Income"),
        S("Commission", I, "money", 0x155724, "Income"),
        S("Bonus", I, "money", 0x155724, "Income"),
        S("Refunds", I, "undo", 0x00611A, "Income"),
        S("Gifts", I, "gift", 0x00611A, "Income"),
        S("Received Money", I, "receipt", 0x00611A, "Income"),
        S("Sale of Items", I, "sell", 0x155724, "Income"),
        S("Family Home", E, "home", 0x0F3B5F, null),
        S("Household Groceries", E, "cart", 0x0F3B5F, "Family Home"),
        S("Household Supplies", E, "home", 0x0F3B5F, "Family Home"),
        S("Maintenance & Repairs", E, "build", 0x0F3B5F, "Family Home"),
        S("Family Support", E, "heart", 0x0F3B5F, "Family Home"),
        S("Food & Drinks", E, "restaurant", 0x1E5E3A, null),
        S("Grocery & Supermarkets", E, "cart", 0x1E5E3A, "Food & Drinks"),
        S("Restaurants & Food", E, "restaurant", 0x1E5E3A, "Food & Drinks"),
        S("Cafés & Drinks", E, "coffee", 0x1E5E3A, "Food & Drinks"),
        S("Fast Food", E, "pizza", 0x1E5E3A, "Food & Drinks"),
        S("Bills & Utilities", E, "receipt", 0x4A154B, null),
        S("Utilities", E, "bolt", 0x4A154B, "Bills & Utilities"),
        S("Internet, Landline & Telecom", E, "wifi", 0x4A154B, "Bills & Utilities"),
        S("Mobile & Phone Recharge", E, "phone", 0x4A154B, "Bills & Utilities"),
        S("Subscriptions", E, "money", 0x4A154B, "Bills & Utilities"),
        S("Personal Lifestyle", E, "heart", 0x4B0082, null),
        S("Self-Care", E, "bolt", 0x4B0082, "Personal Lifestyle"),
        S("Dating & Outings", E, "heart", 0x4B0082, "Personal Lifestyle"),
        S("Transportation", E, "car", 0x008B8B, null),
        S("Public Transportation", E, "car", 0x008B8B, "Transportation"),
        S("Work Transportation", E, "car", 0x008B8B, "Transportation"),
        S("Vehicle: Benelli TNT 150", E, "motorbike", 0x9B0100, null),
        S("Vehicle Fuel", E, "gas", 0x9B0100, "Vehicle: Benelli TNT 150"),
        S("Vehicle Maintenance", E, "build", 0x9B0100, "Vehicle: Benelli TNT 150"),
        S("Licensing & Fees", E, "receipt", 0x9B0100, "Vehicle: Benelli TNT 150"),
        S("Healthcare", E, "health", 0x0D2B45, null),
        S("Fitness", E, "fitness", 0x0D2B45, "Healthcare"),
        S("Hospitals & Clinics", E, "health", 0x0D2B45, "Healthcare"),
        S("Pharmacy & Medications", E, "health", 0x0D2B45, "Healthcare"),
        S("Medical Tests", E, "health", 0x0D2B45, "Healthcare"),
        S("Supplements & Nutrition", E, "bolt", 0x0D2B45, "Healthcare"),
        S("Shopping", E, "cart", 0xA0522D, null),
        S("Clothing & Shoes", E, "tshirt", 0xA0522D, "Shopping"),
        S("Electronics & Tech", E, "laptop", 0xA0522D, "Shopping"),
        S("Online Shopping", E, "gift", 0xA0522D, "Shopping"),
        S("Financial Obligations", E, "receipt", 0xB8860B, null),
        S("Loans, Debts & Repayments", E, "debt", 0xB8860B, "Financial Obligations"),
        S("Gam3ya", E, "receipt", 0xB8860B, "Financial Obligations"),
        S("Taqseet", E, "repeat", 0xB8860B, "Financial Obligations"),
        S("General Expenses", E, "money", 0x0B3C26, null),
        S("Government Services", E, "receipt", 0x0B3C26, "General Expenses"),
        S("Taxes, Fees & Fines", E, "money", 0x0B3C26, "General Expenses"),
        S("Zakat & charity", E, "volunteer", 0x0B3C26, "General Expenses"),
        S("Misc Expenses", E, "receipt", 0x0B3C26, "General Expenses"),
        S("Gifts", E, "gift", 0x4B0082, null),
    )
}
