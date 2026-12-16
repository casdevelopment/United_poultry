package com.example.unitedpoultry.rider_home.model



data class PickedToday(
    val date: String,
    val total_picked: Map<String, Double>,
    val remaining: Map<String, Double>,
    val categories: PickedTodayCategories,
    val products: List<PickedTodayProduct>
)


data class PickedTodayCategories(
    val sabut: Map<String, Double>,
    val mela: Map<String, Double>,
    val toota: Map<String, Double>,
    val liquid: PickedTodayLiquid
    //val liquid: Map<String, Int>,
)

data class PickedTodayLiquid(
    val kg: Double,
    )

data class PickedTodayProduct(
    val id: Int,
    val name: String,
    val latest_price: Double,
    var picked_quantity: Double,
    var picked_qty: Double,
    var total_eggs_picked: Double,
    var eggs_count: Int,

)