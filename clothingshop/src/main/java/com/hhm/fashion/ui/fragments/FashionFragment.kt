package com.hhm.fashion.ui.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mdy.shared.data.model.FashionModel
import com.mdy.shared.data.model.FashionModelImpl
import com.mdy.shared.data.model.RestaurantModel
import com.mdy.shared.data.model.RestaurantModelImpl
import com.mdy.shared.data.vo.ProductVo
import com.hhm.fashion.R
import com.hhm.fashion.databinding.BotttomSheetDishBinding
import com.hhm.fashion.databinding.FragmentMenuBinding
import com.hhm.fashion.ui.activities.AddItemActivity
import com.hhm.fashion.ui.adapters.ClothingListAdapter
import com.hhm.fashion.ui.delegates.FashionViewHolderDelegate

class FashionFragment : Fragment() ,FashionViewHolderDelegate{

    private lateinit var mBinding: FragmentMenuBinding
    private lateinit var mDishListAdapter: ClothingListAdapter
    private val mFashionModel : FashionModel = FashionModelImpl
    private val mRestaurantModel : RestaurantModel = RestaurantModelImpl
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private var mRestaurantId = ""
    private var mRestaurantName = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = FragmentMenuBinding.inflate(layoutInflater)
        sharedPreferencesHelper = SharedPreferencesHelper(requireContext())
        mRestaurantId = sharedPreferencesHelper.getLocalData()?.id ?: ""
        mRestaurantName = sharedPreferencesHelper.getLocalData()?.name ?: ""
        return  mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //getDishesFromServer()
        setUpListeners()
        setUpRecyclerView()

    }

    private fun setUpListeners(){
        mBinding.fabAddItem.setOnClickListener {
            startActivity(AddItemActivity.newIntent(requireContext(),mRestaurantId,isUpdate = false,"",mRestaurantName))
        }
    }

    override fun onResume() {
        super.onResume()
        getDishesFromServer()
    }

    private fun getDishesFromServer(){
        mRestaurantModel.getDishListById(
            dishId = "",
            mRestaurantId,
            onSuccess = {
                mDishListAdapter.setNewData(it)
            },
            onFailure = { errorMessage ->
                showToast(errorMessage)
            }
        )
    }

    private fun setUpRecyclerView(){
        mDishListAdapter = ClothingListAdapter(this)
        mBinding.rvDishList.adapter = mDishListAdapter
        mBinding.rvDishList.layoutManager =GridLayoutManager(requireContext(),2)
    }

    private fun onTapDelete(dishName : String,dishId : String) {
        val dialogBuilder = MaterialAlertDialogBuilder(requireContext(), R.style.RoundedAlertDialog)
            .setTitle("Delete")
            .setMessage("Are you sure to delete $dishName?")
            .setPositiveButton("OK") { dialog, _ ->
                mFashionModel.deleteDishById(
                    dishId = dishId,
                    onSuccess = {
                        getDishesFromServer()
                        showToast(it)
                    },
                    onFailure = { errorMessage ->
                        showToast(errorMessage)
                    }
                )
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
        val alertDialog = dialogBuilder.create()
        alertDialog.show()
    }

    override fun onTapDish(dish: ProductVo) {
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val binding = BotttomSheetDishBinding.inflate(layoutInflater)
        bottomSheetDialog.setContentView(binding.root)

        binding.dishName.text = dish.name

        dish.price.toString().also { binding.tvPrice.text = buildString {
            append("MMK ")
            append(it)
        }}
        dish.category.also { binding.tvTaste.text = it }
        binding.tvCalories.text = dish.style

        binding.tvDishDescription.text = dish.description

        binding.btnDeleteDish.setOnClickListener {
            onTapDelete(dish.name,dish.id)
            bottomSheetDialog.cancel()
        }
        binding.btnUpdateDish.setOnClickListener {
            startActivity(AddItemActivity.newIntent(requireContext(),mRestaurantId,isUpdate = true,dish.id,mRestaurantName))
            bottomSheetDialog.cancel()
        }

        bottomSheetDialog.show()
    }

    private fun showToast(error : String){
        if (isAdded && !isDetached) {
            Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
        }
    }
}