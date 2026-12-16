package com.example.unitedpoultry.rider_home.model

data class PickedItem(
    val product_id: Int,
    val quantity: Number
)

data class EggPickupRequest(
    val date: String,
    val items: List<PickedItem>
)

data class PickedItemResponse(
    val product_name: String,
    val quantity: Double,
    val eggs_count: Int,
    val total_eggs: Double,
    val price: String
)

data class EggPickupData(
    val date: String,
    val total_picked: Double,
    val total_sold: Double,
    val total_returned: Double,
    val total_waste: Double,
    val picked_items: List<PickedItemResponse>
)

data class DailyPaymentStatsData(

    val total_shops: Int,
    val today_total_visited_shops: Int,
    val today_total_cash_received: String,
    val today_total_eggs_picked: Double,
    val today_total_eggs_sold: Double,
    val today_total_eggs_returned: Double,
    val today_total_eggs_waste: Double,
    // New fields; null until the updated server is deployed
    val today_remaining_eggs: Double? = null,
    val today_total_cash: Double? = null,
    val today_physical_cash: Double? = null,
    val today_cash_difference: Double? = null,
)

