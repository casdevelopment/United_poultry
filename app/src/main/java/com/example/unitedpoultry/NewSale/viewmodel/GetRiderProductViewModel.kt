package com.example.unitedpoultry.NewSale.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import com.example.unitedpoultry.RiderDashBoard.EggReturnModel
import com.example.unitedpoultry.network.NetworkStates
import com.example.unitedpoultry.network.repo.Repository
import com.example.unitedpoultry.network.retrofit.BaseResponse
import com.example.unitedpoultry.rider_home.model.PickedToday
import com.example.unitedpoultry.AdminSettingModule.DataModel.RateData
import kotlinx.coroutines.Dispatchers
import retrofit2.Response

class GetRiderProductViewModel(private val repository: Repository) : ViewModel() {

    fun getRiderProducts(): LiveData<NetworkStates<Response<BaseResponse<PickedToday>>>> =
        liveData(Dispatchers.IO) {
            emit(NetworkStates.loading(null))
            try {
                val response = repository.getRiderProducts()
                emit(NetworkStates.success(response))
            } catch (e: Exception) {
                emit(NetworkStates.error(null, e.message ?: "Something went wrong"))
            }
        }

    /** Today's rates (seller/rates); the sale form uses its dozen_rate. */
    fun getTodayRates(): LiveData<NetworkStates<Response<BaseResponse<RateData>>>> =
        liveData(Dispatchers.IO) {
            emit(NetworkStates.loading(null))
            try {
                emit(NetworkStates.success(repository.getSellerRates()))
            } catch (e: Exception) {
                emit(NetworkStates.error(null, e.message ?: "Something went wrong"))
            }
        }

    fun returnEggApi(eggReturnModel:EggReturnModel): LiveData<NetworkStates<Response<BaseResponse<Any>>>> =
        liveData(Dispatchers.IO) {
            emit(NetworkStates.loading(null))
            try {
                val response = repository.returnEggApi(eggReturnModel)
                emit(NetworkStates.success(response))
            } catch (e: Exception) {
                emit(NetworkStates.error(null, e.message ?: "Something went wrong"))
            }
        }

}

