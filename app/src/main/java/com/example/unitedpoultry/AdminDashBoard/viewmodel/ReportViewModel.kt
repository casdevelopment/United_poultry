package com.example.unitedpoultry.AdminDashBoard.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import com.example.unitedpoultry.AdminDashBoard.model.ReportData
import com.example.unitedpoultry.AdminDashBoard.model.ReportResponseModel
import com.example.unitedpoultry.AdminRiderModule.model.RiderModel
import com.example.unitedpoultry.network.NetworkStates
import com.example.unitedpoultry.network.repo.Repository
import com.example.unitedpoultry.network.retrofit.BaseResponse
import com.example.unitedpoultry.rider_home.model.DailyPaymentStatsData
import kotlinx.coroutines.Dispatchers
import retrofit2.Response

class ReportViewModel (private val repository: Repository) : ViewModel(){

    fun getInventoryReport(fromDate: String,toDate: String, sellerId: Int? = null): LiveData<NetworkStates<Response<BaseResponse<ReportData>>>> =
        liveData(Dispatchers.IO) {
            emit(NetworkStates.loading(null))
            try {
                val response = repository.getInventoryReport(fromDate,toDate, sellerId)
                emit(NetworkStates.success(response))
            } catch (e: Exception) {
                emit(NetworkStates.error(null, e.message ?: "Something went wrong"))
            }
        }

    fun getSalesReport(fromDate: String,toDate: String, sellerId: Int? = null): LiveData<NetworkStates<Response<BaseResponse<ReportData>>>> =
        liveData(Dispatchers.IO) {
            emit(NetworkStates.loading(null))
            try {
                val response = repository.getSalesReport(fromDate,toDate, sellerId)
                emit(NetworkStates.success(response))
            } catch (e: Exception) {
                Log.v("SALE_REPORT", "getSalesReport Exception: "+e.message)
                emit(NetworkStates.error(null, e.message ?: "Something went wrong"))
            }
        }

    fun getShopWiseReport(fromDate: String,toDate: String, sellerId: Int? = null): LiveData<NetworkStates<Response<BaseResponse<ReportData>>>> =
        liveData(Dispatchers.IO) {
            emit(NetworkStates.loading(null))
            try {
                val response = repository.getShopWiseReport(fromDate,toDate, sellerId)
                emit(NetworkStates.success(response))
            } catch (e: Exception) {
                emit(NetworkStates.error(null, e.message ?: "Something went wrong"))
            }
        }

    /** A supplier's own report (seller/reports/{type}) as a PDF link. */
    fun getSellerReport(type: String, fromDate: String, toDate: String): LiveData<NetworkStates<Response<BaseResponse<ReportData>>>> =
        liveData(Dispatchers.IO) {
            emit(NetworkStates.loading(null))
            try {
                emit(NetworkStates.success(repository.getSellerReport(type, fromDate, toDate)))
            } catch (e: Exception) {
                emit(NetworkStates.error(null, e.message ?: "Something went wrong"))
            }
        }

    /** Every supplier, for the report filter. The supplier list API is paged, so this reads all pages. */
    fun getAllSuppliers(): LiveData<NetworkStates<List<RiderModel>>> =
        liveData(Dispatchers.IO) {
            emit(NetworkStates.loading(null))
            try {
                val suppliers = mutableListOf<RiderModel>()
                var page = 1
                do {
                    val response = repository.getRiders(page)
                    val data = response.body()?.data
                    if (!response.isSuccessful || data == null) {
                        emit(NetworkStates.error(null, response.body()?.message ?: "Could not load suppliers"))
                        return@liveData
                    }
                    suppliers += data.sellers.orEmpty()
                    val lastPage = data.pagination?.last_page ?: page
                    page++
                } while (page <= lastPage)
                emit(NetworkStates.success(suppliers.toList()))
            } catch (e: Exception) {
                emit(NetworkStates.error(null, e.message ?: "Something went wrong"))
            }
        }
}