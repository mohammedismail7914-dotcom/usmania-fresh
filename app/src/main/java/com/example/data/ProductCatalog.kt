package com.example.data

data class Product(
    val id: String,
    val name: String,
    val category: String, // e.g. "Fruits & Veggies", "Organic", "Dairy & Eggs", "Bakery", "Fresh Meats"
    val price: Double,
    val unit: String,
    val isOrganic: Boolean,
    val description: String,
    val rating: Double,
    val colorHex: String, // Light pastel hue matching the card visual background
    val nutrition: String = "Rich in Vitamins, Organic, Zero Chemicals",
    val discountPercent: Int = 0
) {
    val finalPrice: Double
        get() = if (discountPercent > 0) {
            Math.round(price * (1.0 - (discountPercent / 100.0)) * 100.0) / 100.0
        } else {
            price
        }
}

object ProductCatalog {
    val items = listOf(
        Product(
            id = "p1",
            name = "Organic Honeycrisp Apple",
            category = "Organic",
            price = 4.99,
            unit = "1 kg",
            isOrganic = true,
            rating = 4.9,
            colorHex = "#FFF1F2", // soft pinky-red
            description = "Exceptionally crisp, sweet and juicy premium Honeycrisp apples grown organically.",
            nutrition = "High Fiber, Vitamin C, Antioxidants"
        ),
        Product(
            id = "p2",
            name = "Fresh Organic Baby Spinach",
            category = "Organic",
            price = 2.49,
            unit = "250g Pack",
            isOrganic = true,
            rating = 4.8,
            colorHex = "#F0FDF4", // soft mint green
            description = "Pre-washed fresh baby spinach leaves harvested at peak tenderness from local soil.",
            nutrition = "Iron, Calcium, Vitamin A & C"
        ),
        Product(
            id = "p3",
            name = "Local Grass-Fed Whole Milk",
            category = "Dairy & Eggs",
            price = 3.29,
            unit = "1 Liter",
            isOrganic = false,
            rating = 4.7,
            colorHex = "#F0F9FF", // soft sky blue
            description = "Creamy, nutrient-rich whole-fat pasteurized milk sourced from ethical pasture farms.",
            nutrition = "Protein, Calcium, Vitamin D"
        ),
        Product(
            id = "p4",
            name = "Artisanal Crusty Sourdough",
            category = "Bakery",
            price = 4.49,
            unit = "500g Loaf",
            isOrganic = false,
            rating = 4.9,
            colorHex = "#FEF3C7", // soft golden orange
            description = "Hand-stretched, slow-fermented bakery fresh loaf with an ultra-satisfying bubbly crisp crust.",
            nutrition = "Low Glycemic Index, Prebiotics"
        ),
        Product(
            id = "p5",
            name = "Selected Plump Strawberries",
            category = "Fruits & Veggies",
            price = 5.20,
            unit = "400g Box",
            isOrganic = true,
            rating = 4.8,
            colorHex = "#FFF1F2", // soft soft rose
            description = "Sustainably cultivated sweet field strawberries handpicked specifically for Usmania Fresh quality.",
            nutrition = "Vitamin C, Folate, Manganese",
            discountPercent = 15
        ),
        Product(
            id = "p6",
            name = "Organic Grass-Fed Ribeye",
            category = "Fresh Meats",
            price = 19.99,
            unit = "500g Cut",
            isOrganic = true,
            rating = 4.9,
            colorHex = "#FEF2F2", // soft red
            description = "Highly-marbled, rich premium grass-fed steak cut manually by Usmania master butchers.",
            nutrition = "Iron, B12, High-Quality Proteins"
        ),
        Product(
            id = "p7",
            name = "Pasteur-Raised Brown Eggs",
            category = "Dairy & Eggs",
            price = 3.99,
            unit = "12 Pack",
            isOrganic = true,
            rating = 4.8,
            colorHex = "#FAF8F5", // soft brown cream
            description = "Nutritious golden yolk pasture eggs produced by chickens freely-foraging on local grasslands.",
            nutrition = "Healthy Fats, High Protein, Choline"
        ),
        Product(
            id = "p8",
            name = "Smooth Hass Avocados",
            category = "Fruits & Veggies",
            price = 2.49,
            unit = "2 Units",
            isOrganic = false,
            rating = 4.6,
            colorHex = "#F7FEE7", // soft light lime
            description = "Creamy, rich Hass avocados ready to slice. Perfect as healthy spreads or snacks.",
            nutrition = "Heart-Healthy Monounsaturated Fats"
        )
    )
}
