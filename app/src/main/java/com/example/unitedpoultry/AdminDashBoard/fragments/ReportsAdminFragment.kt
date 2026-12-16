package com.example.unitedpoultry.AdminDashBoard.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.unitedpoultry.AdminSettingModule.AdminRateHistoryActivity
import android.app.DatePickerDialog
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.unitedpoultry.AdminDashBoard.viewmodel.ReportViewModel
import com.example.unitedpoultry.AdminRiderModule.model.RiderModel
import com.example.unitedpoultry.AdminRiderModule.viewmodel.RiderViewModel
import com.example.unitedpoultry.R
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

import com.example.unitedpoultry.databinding.FragmentReportsAdminBinding
import com.example.unitedpoultry.network.Status
import com.example.unitedpoultry.network.NetworkStates
import com.example.unitedpoultry.network.retrofit.APIError
import com.example.unitedpoultry.network.retrofit.BaseResponse
import com.example.unitedpoultry.AdminDashBoard.model.ReportData
import com.google.gson.Gson
import retrofit2.Response
import com.example.unitedpoultry.util.AppUtil
import org.koin.androidx.viewmodel.ext.android.viewModel
import kotlin.getValue


class ReportsAdminFragment : Fragment() {

    private lateinit var binding: FragmentReportsAdminBinding

    // private lateinit var shopAdapter: ShopVisitedAdapter
    private val viewModel: ReportViewModel by viewModel()

    // Supplier list for the report filter, loaded the first time the picker opens
    private var suppliers: List<RiderModel>? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentReportsAdminBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardRateHistory.setOnClickListener {
            val intent = Intent(requireContext(), AdminRateHistoryActivity::class.java)
            startActivity(intent)
        }

        binding.cardInventory.setOnClickListener {
            showDateSelectionDialog(requireContext(), "Inventory")
        }

        binding.cardShop.setOnClickListener {
            showDateSelectionDialog(requireContext(), "Shop")
        }

        binding.cardSaleReport.setOnClickListener {
            showDateSelectionDialog(requireContext(), "Sale")
        }

//        binding.cardAreaReport.setOnClickListener {
//            val intent = Intent(requireContext(), AdminAreaReportActivity::class.java)
//            startActivity(intent)
//        }


//        binding.cardDiscountReport.setOnClickListener {
//            val intent = Intent(requireContext(), AdminDiscountReportActivity::class.java)
//            startActivity(intent)
//        }


//        val  = listOf(
//            ShopvisitedModel("Jalal Sons", "Last visit: 3 days ago. Rs. 12500. 12 orders", R.drawable.visitedshopimage1),
//            ShopvisitedModel("Al-Fatah Store", "Last visit: 5 days ago. Cash collection", R.drawable.visitedshopimage2),
//            ShopvisitedModel("Green Valley Mart", "Last visit: 2 days ago. Cash collection", R.drawable.visitedshopimage1),
//            ShopvisitedModel("Mini Mart Central", "Last visit: 1 day ago. 9 Boxes. Credit", R.drawable.visitedshopimage2)
//        )
//
//        shopAdapter = ShopVisitedAdapter(historyList.toMutableList())
//        binding.rvVisitedShops.layoutManager = LinearLayoutManager(requireContext())
//        binding.rvVisitedShops.adapter = shopAdapter

//        val assignedShops = 40
//        val visitedShops = 30
//        val remainingShops = 10
//
//        binding.tvAssignedShops.text = "$assignedShops%"
//        binding.pAssignedshops.progress = assignedShops
//
//        binding.tVisitedShops.text = "$visitedShops%"
//        binding.pVisitedShops.progress = visitedShops
//
//        binding.tvRemainingShops.text = "$remainingShops%"
//        binding.pRemainingShops.progress = remainingShops


    }


    fun showDateSelectionDialog(
        context: Context,
        type: String
    ) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_report, null)

        val btnFromDate = dialogView.findViewById<MaterialButton>(R.id.btnFromDate)
        val btnToDate = dialogView.findViewById<MaterialButton>(R.id.btnToDate)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancel)
        val btnShow = dialogView.findViewById<MaterialButton>(R.id.btnShow)
        val btnSupplier = dialogView.findViewById<MaterialButton>(R.id.btnSupplier)
        var fromDate = ""
        var toDate = ""
        var sellerId: Int? = null // null = all suppliers

        btnSupplier.setOnClickListener {
            withSuppliers { list ->
                showSupplierPicker(context, list, sellerId) { picked ->
                    sellerId = picked?.id
                    btnSupplier.text = picked?.name ?: getString(R.string.all_suppliers)
                }
            }
        }

        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        // Setup DatePicker for From Date
        btnFromDate.setOnClickListener {
            DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    fromDate = dateFormat.format(calendar.time)
                    btnFromDate.text = "From: $fromDate"
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Setup DatePicker for To Date
        btnToDate.setOnClickListener {
            DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    toDate = dateFormat.format(calendar.time)
                    btnToDate.text = "To: $toDate"
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        // Dismiss dialog on Cancel click
        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnShow.setOnClickListener {
            if (fromDate.isEmpty() || toDate.isEmpty()) {
                Toast.makeText(context, "Please select both From and To dates", Toast.LENGTH_SHORT)
                    .show()

            } else {
                if (type == "Inventory") {
                    callInventoryReportApi(fromDate, toDate, sellerId)
                }
                if (type == "Shop") {
                    callShopReportApi(fromDate, toDate, sellerId)
                }
                if (type == "Sale") {
                    callSaleReportApi(fromDate, toDate, sellerId)
                }
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    /** Runs [onReady] with the supplier list, loading it from the server the first time. */
    private fun withSuppliers(onReady: (List<RiderModel>) -> Unit) {
        suppliers?.let { return onReady(it) }

        viewModel.getAllSuppliers().observe(viewLifecycleOwner) { response ->
            when (response.status) {
                Status.LOADING -> AppUtil.startLoader(requireActivity())
                Status.SUCCESS -> {
                    AppUtil.stopLoader()
                    val list = response.data.orEmpty()
                    suppliers = list
                    onReady(list)
                }
                Status.ERROR -> {
                    AppUtil.stopLoader()
                    showReportError(getString(R.string.suppliers_load_failed))
                }
            }
        }
    }

    /** Single-choice list: "All suppliers" first, then each supplier by name. Picks null for all. */
    private fun showSupplierPicker(
        context: Context,
        list: List<RiderModel>,
        selectedId: Int?,
        onPicked: (RiderModel?) -> Unit
    ) {
        val names = listOf(getString(R.string.all_suppliers)) + list.map { it.name }
        val checked = list.indexOfFirst { it.id == selectedId }.let { if (it < 0) 0 else it + 1 }

        AlertDialog.Builder(context)
            .setTitle(R.string.select_supplier)
            .setSingleChoiceItems(names.toTypedArray(), checked) { dialog, which ->
                onPicked(if (which == 0) null else list[which - 1])
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    fun callInventoryReportApi(fromDate: String, toDate: String, sellerId: Int? = null) {
        viewModel.getInventoryReport(fromDate, toDate, sellerId).observe(viewLifecycleOwner, ::handleReportResponse)
    }

    fun callShopReportApi(fromDate: String, toDate: String, sellerId: Int? = null) {
        viewModel.getShopWiseReport(fromDate, toDate, sellerId).observe(viewLifecycleOwner, ::handleReportResponse)
    }

    fun callSaleReportApi(fromDate: String, toDate: String, sellerId: Int? = null) {
        viewModel.getSalesReport(fromDate, toDate, sellerId).observe(viewLifecycleOwner, ::handleReportResponse)
    }

    private fun handleReportResponse(response: NetworkStates<Response<BaseResponse<ReportData>>>) {
        when (response.status) {
            Status.LOADING -> AppUtil.startLoader(requireActivity())

            // No connection, timeout, or a response that could not be read
            Status.ERROR -> {
                AppUtil.stopLoader()
                showReportError(getString(R.string.report_failed_connection))
            }

            Status.SUCCESS -> {
                AppUtil.stopLoader()
                val res = response.data ?: return showReportError(getString(R.string.report_failed))
                val pdfUrl = res.body()?.data?.pdf_url
                when {
                    // 401 is handled by the network layer (session expired -> login screen)
                    res.code() == 401 -> Unit
                    !res.isSuccessful -> showReportError(serverErrorMessage(res))
                    pdfUrl.isNullOrBlank() -> showReportError(
                        res.body()?.message?.takeIf { it.isNotBlank() } ?: getString(R.string.report_failed)
                    )
                    else -> goToLink(pdfUrl)
                }
            }
        }
    }

    /** The server's "message" from an error response, or a generic message if there is none. */
    private fun serverErrorMessage(res: Response<*>): String {
        val message = try {
            res.errorBody()?.charStream()?.use { Gson().fromJson(it, APIError::class.java)?.message }
        } catch (e: Exception) {
            null
        }
        return message?.takeIf { it.isNotBlank() } ?: getString(R.string.report_failed)
    }

    private fun showReportError(message: String) {
        if (!isAdded) return
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    fun goToLink(link: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
        } catch (ex: Exception) {
            showReportError(getString(R.string.report_cannot_open))
        }
    }
}
