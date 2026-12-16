package com.example.unitedpoultry.rider_home.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import com.example.unitedpoultry.network.NetworkStates
import com.example.unitedpoultry.network.repo.Repository
import com.example.unitedpoultry.network.retrofit.BaseResponse
import com.example.unitedpoultry.rider_home.model.DailyPaymentStatsData
import com.example.unitedpoultry.rider_home.model.PhysicalCashData
import com.example.unitedpoultry.rider_home.model.PhysicalCashRequest
import kotlinx.coroutines.Dispatchers
import retrofit2.Response

class DailyPaymentStatsViewModel(private val repository: Repository) : ViewModel() {

    fun getDailyPaymentStats(): LiveData<NetworkStates<Response<BaseResponse<DailyPaymentStatsData>>>> =
        liveData(Dispatchers.IO) {
            emit(NetworkStates.loading(null))
            try {
                val response = repository.getDailyPaymentStats() // ✅ no token
                emit(NetworkStates.success(response))
            } catch (e: Exception) {
                emit(NetworkStates.error(null, e.message ?: "Something went wrong"))
            }
        }

    fun getPhysicalCash(): LiveData<NetworkStates<Response<BaseResponse<PhysicalCashData>>>> =
        liveData(Dispatchers.IO) {
            emit(NetworkStates.loading(null))
            try {
                emit(NetworkStates.success(repository.getPhysicalCash()))
            } catch (e: Exception) {
                emit(NetworkStates.error(null, e.message ?: "Something went wrong"))
            }
        }

    fun savePhysicalCash(request: PhysicalCashRequest): LiveData<NetworkStates<Response<BaseResponse<PhysicalCashData>>>> =
        liveData(Dispatchers.IO) {
            emit(NetworkStates.loading(null))
            try {
                emit(NetworkStates.success(repository.savePhysicalCash(request)))
            } catch (e: Exception) {
                emit(NetworkStates.error(null, e.message ?: "Something went wrong"))
            }
        }
}

