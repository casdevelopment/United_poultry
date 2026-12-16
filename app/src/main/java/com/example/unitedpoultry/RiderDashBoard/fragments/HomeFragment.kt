package com.example.unitedpoultry.RiderDashBoard.fragments

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.InputFilter
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.unitedpoultry.AdminRiderModule.model.RiderModel
import com.example.unitedpoultry.AdminRiderModule.viewmodel.RiderDetailsViewModel
import com.example.unitedpoultry.Authentications.login.model.LoginResponseModel
import com.example.unitedpoultry.NewSale.viewmodel.GetRiderProductViewModel
import com.example.unitedpoultry.R
import com.example.unitedpoultry.RiderDashBoard.EggReturnModel
import com.example.unitedpoultry.RiderDashBoard.EggType
import com.example.unitedpoultry.SessionManager
import com.example.unitedpoultry.databinding.FragmentHomeBinding
import com.example.unitedpoultry.network.Status
import com.example.unitedpoultry.network.retrofit.BaseResponse
import com.example.unitedpoultry.rider_expense.AddExpenseActivity
import com.example.unitedpoultry.rider_home.EggPickupActivity
import com.example.unitedpoultry.rider_home.adapter.RiderHomeStatsAdapter
import com.example.unitedpoultry.rider_home.model.PickedToday
import com.example.unitedpoultry.rider_home.model.PickedTodayProduct
import com.example.unitedpoultry.status_check.UserStatusChecker
import com.example.unitedpoultry.status_check.viewmodel.UserStatusViewModel
import com.example.unitedpoultry.util.AppConstants
import com.example.unitedpoultry.util.AppConstants.userData
import com.example.unitedpoultry.util.AppUtil
import com.example.unitedpoultry.util.showToast
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.gson.Gson
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.unitedpoultry.util.convertTraysToPettiAndTrays
import com.example.unitedpoultry.util.formatQty
import com.example.unitedpoultry.util.asRupees
import com.example.unitedpoultry.rider_home.viewmodel.DailyPaymentStatsViewModel


class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private val ViewModel3: GetRiderProductViewModel by viewModel()
    private val ViewModel4: UserStatusViewModel by viewModel()

    private val riderViewModel: RiderDetailsViewModel by viewModel()
    private val statsViewModel: DailyPaymentStatsViewModel by viewModel()
    private val sessionManager: SessionManager by inject()


    private lateinit var totalPickedAdapter: RiderHomeStatsAdapter
    private lateinit var remainingAdapter: RiderHomeStatsAdapter

    private lateinit var sabutAdapter: RiderHomeStatsAdapter
    private lateinit var melaAdapter: RiderHomeStatsAdapter
    private lateinit var tootaAdapter: RiderHomeStatsAdapter
    private lateinit var products: List<PickedTodayProduct>


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        activity?.window?.statusBarColor = ContextCompat.getColor(requireContext(), R.color.primary)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            activity?.window?.decorView?.systemUiVisibility = 0
        }

        showData()
        onclick()
        setupRecyclerViews()
        limitReturnTrayFields()


    }

    // 1 peti = 12 trays, so a tray field can hold at most 11; anything more is entered as peti.
    private fun limitReturnTrayFields() {
        val maxTrayFilter = InputFilter { source, start, end, dest, dstart, dend ->
            val newText = dest.substring(0, dstart) + source.subSequence(start, end) + dest.substring(dend)
            if (newText.isEmpty() || (newText.toIntOrNull() ?: Int.MAX_VALUE) <= MAX_TRAYS) null else ""
        }
        listOf(binding.etSabutTrayQuantity, binding.etMelaTrayQuantity, binding.etTootaTrayQuantity).forEach {
            it.filters = it.filters + maxTrayFilter
        }
    }

    private fun totalTrays(petiText: String, trayText: String): Int =
        (petiText.toIntOrNull() ?: 0) * TRAYS_PER_PETI + (trayText.toIntOrNull() ?: 0)

    private companion object {
        const val TRAYS_PER_PETI = 12
        const val MAX_TRAYS = TRAYS_PER_PETI - 1
    }


    private fun showData(){

        binding.tvTitle.text = "Hello, ${userData?.name ?: "User Name"}"


        binding.tvDescription.text = "${getTodayDay()}, ${getTodayDate()}"

    }

    private fun refreshUserSession() {

        val riderId = userData?.id ?: return

        riderViewModel.getRiderDetails(riderId).observe(viewLifecycleOwner) { apiResponse ->

            when (apiResponse.status) {

                Status.LOADING -> AppUtil.startLoader(requireContext())

                Status.SUCCESS -> {
                    AppUtil.stopLoader()

                    val response = apiResponse.data
                    if (response != null && response.isSuccessful) {

                        response.body()?.data?.let { riderModel ->

                            val updatedUser = mapRiderToLoginResponse(riderModel)


                            AppConstants.userData = updatedUser


                            sessionManager.userInfo(Gson().toJson(updatedUser))

                            showData()
                        }
                    }
                }

                Status.ERROR -> {
                    AppUtil.stopLoader()
                   // Toast.makeText(requireContext(),"Failed to refresh profile", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun mapRiderToLoginResponse(rider: RiderModel): LoginResponseModel {
        return LoginResponseModel(
            id = rider.id,
            name = rider.name,
            email = rider.email ?: "",
            email_verified_at = rider.email_verified_at,
            phone_number = rider.phone_number ?: "",
            username = rider.username ?: "",
            address = rider.address ?: "",
            cnic = rider.cnic,
            image = rider.image,
            is_active = rider.is_active,
            role_id = rider.role_id,
            created_at = rider.created_at ?: "",
            updated_at = rider.updated_at ?: ""
        )
    }


    private fun onclick(){

        binding.btnPhysicalCash.setOnClickListener {
            PhysicalCashDialog(this, statsViewModel) { loadCashStats() }.show()
        }

        binding.addEggsLayout.setOnClickListener {

            UserStatusChecker.check(
                lifecycleOwner = viewLifecycleOwner,
                viewModel = ViewModel4,

                onActive = {
                    val intent = Intent(requireContext(), EggPickupActivity::class.java)
                    intent.putExtra("products", Gson().toJson(products))
                    startActivity(intent)
                },

                onInactive = {
                    Toast.makeText(requireContext(), "Your account is inactive. Contact admin.", Toast.LENGTH_LONG).show()
                },

                onError = { message ->
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                }
            )
        }


        binding.addExpenseLayout.setOnClickListener{

            val intent = Intent(requireContext(), AddExpenseActivity::class.java)
            startActivity(intent)
        }

//        binding.notifications.setOnClickListener {
//            val intent = Intent(requireContext(), NotificationActivity::class.java)
//            startActivity(intent)
//        }

//        binding.openReturnDialog.setOnClickListener {
//
//
//            UserStatusChecker.check(
//                lifecycleOwner = viewLifecycleOwner,
//                viewModel = ViewModel4,
//
//                onActive = {
//
//                    showReturnWasteDialog()
//                },
//
//                onInactive = {
//                    Toast.makeText(requireContext(), "Your account is inactive. Contact admin.", Toast.LENGTH_LONG).show()
//                },
//
//                onError = { message ->
//                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
//                }
//            )
//
//
//        }

        binding.newSaleLayout.setOnClickListener {
            val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottomNavigation)
            bottomNav.selectedItemId = R.id.nav_address
        }

     /*   binding.btSaveSabut.setOnClickListener {
                val eggReturnModel=EggReturnModel()

            val trayText = binding.etSabutTrayQuantity.text.toString()
            val petiText = binding.etSabutPetiQuantity.text.toString()


            if (trayText.isEmpty() && petiText.isEmpty()) {
                showToast("Please enter quantity")
            }else{
                if (eggReturnModel.sabut == null) {
                    eggReturnModel.sabut = EggType()
                }

                if (trayText.isNotEmpty()) {
                    eggReturnModel.sabut?.tray = trayText
                }
                if (petiText.isNotEmpty()) {
                    eggReturnModel.sabut?.peti = petiText
                }
                returnEggApi(eggReturnModel)
            }
        }

        binding.btSaveMela.setOnClickListener {
            val eggReturnModel=EggReturnModel()

            val trayText = binding.etMelaTrayQuantity.text.toString()



            if (trayText.isEmpty() ) {
                showToast("Please enter quantity")
            }else{
                if (eggReturnModel.mela == null) {
                    eggReturnModel.mela = EggType()
                }

                if (trayText.isNotEmpty()) {
                    eggReturnModel.mela?.tray = trayText
                }

                returnEggApi(eggReturnModel)
            }
        }

        binding.btSaveToota.setOnClickListener {
            val eggReturnModel=EggReturnModel()

            val trayText = binding.etTootaTrayQuantity.text.toString()



            if (trayText.isEmpty() ) {
                showToast("Please enter quantity")
            }else{
                if (eggReturnModel.toota == null) {
                    eggReturnModel.toota = EggType()
                }

                if (trayText.isNotEmpty()) {
                    eggReturnModel.toota?.tray = trayText
                }

                returnEggApi(eggReturnModel)
            }
        }*/

        binding.btSaveReturn.setOnClickListener {
            val eggReturnModel=EggReturnModel()
            // Peti is converted to trays (1 peti = 12 trays); only tray is sent.
            val sabutTrays = totalTrays(binding.etSabutPetiQuantity.text.toString(), binding.etSabutTrayQuantity.text.toString())
            val melaTrays = totalTrays(binding.etMelaPetiQuantity.text.toString(), binding.etMelaTrayQuantity.text.toString())
            val tootaTrays = totalTrays(binding.etTootaPetiQuantity.text.toString(), binding.etTootaTrayQuantity.text.toString())
            val liquidText = binding.etLiquidQuantity.text.toString().trim()
            val liquidKg = liquidText.toDoubleOrNull() ?: 0.0

            if (sabutTrays <= 0 && melaTrays <= 0 && tootaTrays <= 0 && liquidKg <= 0.0) {
                showToast("Please enter quantity")
            } else {
                eggReturnModel.sabut = EggType()
                eggReturnModel.mela = EggType()
                eggReturnModel.toota = EggType()
                eggReturnModel.liquid = EggType()

                if (sabutTrays > 0) eggReturnModel.sabut?.tray = sabutTrays.toString()
                if (melaTrays > 0) eggReturnModel.mela?.tray = melaTrays.toString()
                if (tootaTrays > 0) eggReturnModel.toota?.tray = tootaTrays.toString()
                if (liquidKg > 0.0) eggReturnModel.liquid?.kg = liquidText

                returnEggApi(eggReturnModel)
            }

        }

    }

    override fun onResume() {
        super.onResume()
       // loadDailyStats()
      //  loadDailyPaymentStats()
        loadCashStats()
        loadProducts()
        refreshUserSession()
    }

    private fun setupRecyclerViews() {

        totalPickedAdapter = RiderHomeStatsAdapter()

        binding.rvTotalPicked.apply {
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )

            adapter = totalPickedAdapter
            setHasFixedSize(true)
            isNestedScrollingEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        remainingAdapter = RiderHomeStatsAdapter()

        binding.rvRemaining.apply {
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = remainingAdapter
            setHasFixedSize(true)
            isNestedScrollingEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }


        sabutAdapter = RiderHomeStatsAdapter()

        binding.rvSabut.apply {
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = sabutAdapter
            setHasFixedSize(true)
            isNestedScrollingEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }



        melaAdapter = RiderHomeStatsAdapter()

        binding.rvMela.apply {
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = melaAdapter
            setHasFixedSize(true)
            isNestedScrollingEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }


        tootaAdapter = RiderHomeStatsAdapter()

        binding.rvToota.apply {
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = tootaAdapter
            setHasFixedSize(true)
            isNestedScrollingEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }
    }



    private fun loadProducts() {
        ViewModel3.getRiderProducts().observe(viewLifecycleOwner) { response ->
            when (response.status) {

                Status.LOADING -> {   AppUtil.startLoader(requireContext())
                }

                Status.SUCCESS -> {
                    AppUtil.stopLoader()

                    val res = response.data
                    if (res != null && res.isSuccessful) {

                        val baseResponse = res.body() as BaseResponse<PickedToday>?
                        val data = baseResponse?.data

                        if (baseResponse?.result == "success" && data != null) {
                           // showProductEmptyState(false)
                            bindPickedItemsData(data)
                        }

                    }
//                    else showProductEmptyState(true)
                }

                Status.ERROR -> {
                    AppUtil.stopLoader()
                    //showProductEmptyState(true)
                    Toast.makeText(requireContext(),"Network connection problem. Please try again.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


    /** Today's cash and remaining eggs (seller/dashboard/stats). Loads quietly; shows "-" for values the server doesn't send. */
    private fun loadCashStats() {
        statsViewModel.getDailyPaymentStats().observe(viewLifecycleOwner) { response ->
            if (response.status != Status.SUCCESS) return@observe
            val data = response.data?.body()?.data ?: return@observe

            binding.tvTodayTotalCash.text = data.today_total_cash.asRupees()
            binding.tvTodayPhysicalCash.text = data.today_physical_cash.asRupees()
            binding.tvTodayCashDifference.text = data.today_cash_difference.asRupees()

            // Remaining eggs can be negative when more was sold than picked; show that in red
            val remaining = data.today_remaining_eggs
            binding.tvRemainingEggs.text = remaining?.formatQty() ?: getString(R.string.dash)
            binding.tvRemainingEggs.setTextColor(
                ContextCompat.getColor(requireContext(), if ((remaining ?: 0.0) < 0) R.color.red else R.color.black)
            )
        }
    }

    private fun toggleSection(
        recyclerView: View,
        emptyView: View,
        hasData: Boolean
    ) {
        recyclerView.visibility = if (hasData) View.VISIBLE else View.GONE
        emptyView.visibility = if (hasData) View.GONE else View.VISIBLE
    }





    private fun bindPickedItemsData(data: PickedToday) {

        val rawTotalPickedList = data.total_picked.map { it.key to it.value }
        val rawRemainingList = data.remaining.map { it.key to it.value }
        val rawSabutList = data.categories.sabut.map { it.key to it.value }
        val rawMelaList = data.categories.mela.map { it.key to it.value }
        val rawTootaList = data.categories.toota.map { it.key to it.value }
         products=data.products

        // Convert raw trays into Pettis + Remaining Trays for ALL lists
        val totalPickedList = convertTraysToPettiAndTrays(rawTotalPickedList)
        val remainingList = convertTraysToPettiAndTrays(rawRemainingList)
        val sabutList = convertTraysToPettiAndTrays(rawSabutList)
        val melaList = convertTraysToPettiAndTrays(rawMelaList)
        val tootaList = convertTraysToPettiAndTrays(rawTootaList)

        binding.tvLiquidQuantity.text = data.categories.liquid.kg.formatQty()

        totalPickedAdapter.submitList(totalPickedList)
        remainingAdapter.submitList(remainingList)
        sabutAdapter.submitList(sabutList)
        melaAdapter.submitList(melaList)
        tootaAdapter.submitList(tootaList)

        toggleSection(binding.rvTotalPicked, binding.emptyTotalPicked, totalPickedList.isNotEmpty())
        toggleSection(binding.rvRemaining, binding.emptyRemaining, remainingList.isNotEmpty())
        toggleSection(binding.rvSabut, binding.emptySabut, sabutList.isNotEmpty())
        toggleSection(binding.rvMela, binding.emptyMela, melaList.isNotEmpty())
        toggleSection(binding.rvToota, binding.emptyToota, tootaList.isNotEmpty())
    }



    private fun getTodayDate(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun getTodayDay(): String {
        val sdf = SimpleDateFormat("EEEE", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun formatNumber(value: Int): String {
        return when {
            value >= 1_000_000 -> {
                val v = value / 1_000_000.0
                String.format("%.1f", v).removeSuffix(".0") + "M"
            }
            value >= 1_000 -> {
                val v = value / 1_000.0
                String.format("%.1f", v).removeSuffix(".0") + "K"
            }
            else -> value.toString()
        }
    }

    private fun formatNumber(value: Double): String {
        return when {
            value >= 1_000_000 -> {
                val v = value / 1_000_000
                String.format("%.1f", v).removeSuffix(".0") + "M"
            }
            value >= 1_000 -> {
                val v = value / 1_000
                String.format("%.1f", v).removeSuffix(".0") + "K"
            }
            else -> value.toInt().toString()
        }
    }


    private fun returnEggApi(eggReturnModel:EggReturnModel) {
        eggReturnModel.date=getCurrentFormattedDate()
        Log.d("returnEggApi", "returnEggApi: "+eggReturnModel)
        ViewModel3.returnEggApi(eggReturnModel).observe(viewLifecycleOwner) { response ->
            when (response.status) {

                Status.LOADING -> {
                    AppUtil.startLoader(requireContext())

                }

                Status.SUCCESS -> {
                    Log.d("returnEggApi", "returnEggApi: SUCCESS "+response)
                    showToast(response.data?.body()?.message ?: "Saved")
                    AppUtil.stopLoader()
                    loadProducts()
                    binding.etSabutTrayQuantity.setText("")
                    binding.etMelaTrayQuantity.setText("")
                    binding.etTootaTrayQuantity.setText("")
                    binding.etSabutPetiQuantity.setText("")
                    binding.etMelaPetiQuantity.setText("")
                    binding.etTootaPetiQuantity.setText("")
                    binding.etLiquidQuantity.setText("")

                }

                Status.ERROR -> {
                    Log.d("returnEggApi", "returnEggApi: ERROR "+response)
                    AppUtil.stopLoader()
                    Toast.makeText(requireContext(),"Network connection problem. Please try again.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    fun getCurrentFormattedDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        return sdf.format(Date())
    }

}
