package com.example.unitedpoultry.AdminRiderModule

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.bumptech.glide.Glide
import com.example.unitedpoultry.AdminRiderModule.model.RiderModel
import com.example.unitedpoultry.AdminRiderModule.viewmodel.RiderDailyStatsViewModel
import com.example.unitedpoultry.AdminRiderModule.viewmodel.RiderDetailsViewModel
import com.example.unitedpoultry.BaseActivity
import com.example.unitedpoultry.R
import com.example.unitedpoultry.databinding.ActivityAdminRiderDetailsBinding
import com.example.unitedpoultry.network.Status
import com.example.unitedpoultry.network.retrofit.BaseResponse
import com.example.unitedpoultry.rider_home.model.EggPickupData
import com.example.unitedpoultry.rider_home.viewmodel.DailyPaymentStatsViewModel
import com.example.unitedpoultry.rider_home.viewmodel.DailyStatsViewModel
import com.example.unitedpoultry.util.AppConstants
import com.example.unitedpoultry.util.AppUtil
import com.google.gson.Gson
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.text.SimpleDateFormat
import java.util.Locale
import com.example.unitedpoultry.util.formatQty


class AdminRiderDetailsActivity : BaseActivity() {

    private lateinit var binding: ActivityAdminRiderDetailsBinding
    private val viewModel: RiderDetailsViewModel by viewModel()
    private val filterOptions = arrayOf("Today", "Weekly", "Monthly", "Yearly")


    private var RiderDetails: RiderModel? = null
    private var riderId: Int = 0

    private val ViewModel1: RiderDailyStatsViewModel by viewModel()

    private val editLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->

            if (result.resultCode == Activity.RESULT_OK) {

                when (result.data?.getStringExtra("ACTION")) {

                    "UPDATED" -> {
                        // Just refresh (onResume will handle it)
                    }

                    "DELETED" -> {
                        // Tell List to refresh & close Details
                        val intent = Intent()
                        intent.putExtra("ACTION", "DELETED")
                        setResult(Activity.RESULT_OK, intent)
                        finish()
                    }
                }
            }
        }





    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminRiderDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configureStatusBar(false, R.color.primary)

        riderId = intent.getIntExtra("ID", 0)

        if (riderId == 0) {
            Toast.makeText(this, "Invalid rider id", Toast.LENGTH_SHORT).show()
            finish()
            return
        }



        binding.backArrow.setOnClickListener { finish() }

        binding.editShop.setOnClickListener {

            val rider = RiderDetails
            if (rider == null) {
                Toast.makeText(this, "rider data not loaded yet", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, AdminEditRiderActivity::class.java)
            intent.putExtra("ID", rider.id)
            intent.putExtra("NAME", rider.name)
            intent.putExtra("CNIC", rider.cnic)
            intent.putExtra("EMAIL", rider.email)
            intent.putExtra("PHONE", rider.phone_number)
            intent.putExtra("ADDRESS", rider.address)
            intent.putExtra("USERNAME", rider.username)
            intent.putExtra("PASSWORD", rider.password)
            intent.putExtra("AREA_Status", rider.is_active)
            intent.putExtra("IMAGE", rider.image)



            editLauncher.launch(intent)

        }

        binding.filterCapsule.setOnClickListener {
            val popup = PopupMenu(this, binding.filterCapsule)

            filterOptions.forEach { option ->
                popup.menu.add(option)
            }

            popup.setOnMenuItemClickListener { item ->
                binding.tvFilter.text = item.title
                true
            }

            popup.show()
        }






    }

    override fun onResume() {
        super.onResume()
        fetchShopDetails(riderId)
        loadDailyStats()
    }

    private fun fetchShopDetails(riderId: Int) {

        viewModel.getRiderDetails(riderId).observe(this) { apiResponse ->

            when (apiResponse.status) {

                com.example.unitedpoultry.network.Status.LOADING -> {
                    AppUtil.startLoader(this)
                }

                com.example.unitedpoultry.network.Status.SUCCESS -> {
                    AppUtil.stopLoader()

                    val retrofitResponse = apiResponse.data

                    if (retrofitResponse != null && retrofitResponse.isSuccessful) {

                        val baseResponse = retrofitResponse.body()
                      //  Toast.makeText(this, baseResponse?.message, Toast.LENGTH_SHORT).show()

                        if (baseResponse?.result == "success") {
                            if (baseResponse?.result == "success") {

                                baseResponse.data?.let {
                                    RiderDetails = it      // ✅ save data
                                    bindData(it)
                                }
                            }
                        }

                    } else {
                        showError(retrofitResponse)
                    }
                }

                com.example.unitedpoultry.network.Status.ERROR -> {
                    AppUtil.stopLoader()
                    Toast.makeText(this, apiResponse.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun bindData(rider: RiderModel) {

        val initials = getInitials(rider.name)
       // binding.tvInitials.text = initials
        binding.tvRiderName.text= rider.name
        binding.tvAddress.text = rider.address
        binding.tvPhoneNumber.text = rider.phone_number
        binding.tvEmail.text = rider.email
        binding.tvCnic.text = rider.cnic
        binding.tvAddress.text = rider.address

        binding.toggleStatus.isChecked = rider.is_active

// Optional: show text
        binding.toggleStatus.text = if (rider.is_active) "Active" else "Inactive"

// Optional: read-only
        binding.toggleStatus.isEnabled = false


        binding.tvPerformance.text= "${rider.name} Today Progress"

        binding.tvJoinedDate.text = formatDateOnly(rider.created_at)


        val imageUrl = rider.image
        if (!imageUrl.isNullOrEmpty()) {
            binding.imgShop.visibility = View.VISIBLE
            //  binding.imgCamera.visibility = View.GONE

            // Use full URL to show existing image
            val fullImageUrl = AppConstants.ImageURL + imageUrl
            Glide.with(this)
                .load(fullImageUrl)
                .centerCrop()
                .placeholder(binding.imgShop.drawable)
                .into(binding.imgShop)
        }

    }

    private fun showError(response: retrofit2.Response<*>?) {
        val message = try {
            val errorBody = response?.errorBody()?.string()
            if (!errorBody.isNullOrEmpty()) {
                Gson().fromJson(
                    errorBody,
                    com.example.unitedpoultry.network.retrofit.BaseResponse::class.java
                ).message
            } else "Something went wrong"
        } catch (e: Exception) {
            "Something went wrong"
        }

        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    fun getInitials(name: String?): String {
        if (name.isNullOrBlank()) return ""

        return name
            .trim()
            .split("\\s+".toRegex())
            .take(2) // first two words only
            .joinToString("") { it.first().uppercaseChar().toString() }
    }

    private fun loadDailyStats() {

        ViewModel1.getRiderDailyStats(riderId).observe(this) { response -> // use 'this' for Activity
            when (response.status) {
                Status.LOADING -> AppUtil.startLoader(this)

                Status.SUCCESS -> {
                    AppUtil.stopLoader()
                    val res = response.data
                    if (res != null && res.isSuccessful) {
                        val baseResponse = res.body() as BaseResponse<EggPickupData>?
                        baseResponse?.data?.let { data ->
                            // Update your TextViews with formatted values if needed
                            binding.tvTotalPicked.text = data.total_picked.formatQty()
                            binding.tvSold.text = data.total_sold.formatQty()
                            binding.tvReturned.text = data.total_returned.formatQty()

                            val totalPicked = data.total_picked
                            val totalSold = data.total_sold

                            val percentage = if (totalPicked > 0) {
                                ((totalSold * 100) / totalPicked).toInt()
                            } else {
                                0
                            }

                            binding.progressTodayTarget.progress = percentage

                            binding.tvProgressPercentage.text = "$percentage%"

                        }
                    }
                }

                Status.ERROR -> {
                    AppUtil.stopLoader()
                    Toast.makeText(
                        this,
                        response.message ?: "Network error",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }


    fun formatDateOnly(apiDate: String?): String {
        if (apiDate.isNullOrEmpty()) return "-"  // fallback if null or empty

        return try {
            // Parse the API string
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())
            val date = parser.parse(apiDate)

            // Format as "20 Jan 2026"
            val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            formatter.format(date!!)
        } catch (e: Exception) {
            "-"  // fallback if parsing fails
        }
    }





}
