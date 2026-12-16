package com.example.unitedpoultry.AdminSettingModule.DataModel

import com.example.unitedpoultry.AdminRiderModule.model.Pagination
import com.example.unitedpoultry.AdminRiderModule.model.RiderModel

data class RateData(
    val history:  List<HistoryData>?,
    val pagination:  PaginationData?=null,
    val date:  String ?=null,
    val rates:  List<TodayRateItem>?,
    val dozen_rate: Double? = null,
)
data class HistoryData(
    val date: String?,
    val rates: List<RatesData>?,
    val dozen_rate: Double? = null
)

data class RatesData(
    val id: Int?,                  // Changed from String to Int?
    val product_id: Int?,           // Changed from String to Int?
    val product_name: String?,      // Made Nullable
    val packing: String?,           // Made Nullable
    val eggs_count: Int?,           // Changed from String to Int?
    val price: String?,             // String (or Double)
    val date: String? = null
)

data class PaginationData(
    val last_page: Int,
    val current_page: Int,
    val total_matching_record: Int
)


data class TodayRateItem(
    var product_id:  Int=0,
    var product_name:  String ?=null,
    var packing:  String ?=null,
    var eggs_count:  Int=0,
    var price:  Double=0.0,

    )

data class UpdateRateModel(
    var date:  String,
    var rates:   List<UpdateRateItem>? ?=null,
    // Left out of the request when null (Gson skips nulls), so the server keeps the current dozen rate
    var dozen_rate: Double? = null,
    ){
    // Optional secondary constructor for empty initialization
    constructor() : this("", null)
}
data class UpdateRateItem(
    var product_id:  Int=0,
    var price:  Double=0.0,

    )
