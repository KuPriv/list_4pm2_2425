package com.example.list_4pm2_2425.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import com.example.list_4pm2_2425.R
import com.example.list_4pm2_2425.data.Product
import com.example.list_4pm2_2425.databinding.FragmentProductInfoBinding
import com.example.list_4pm2_2425.repository.AppRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat

private const val ARG_PARAM1 = "product_param"

class ProductInfoFragment : Fragment() {
    private lateinit var product: Product
    private lateinit var _binding: FragmentProductInfoBinding
    var flag_validation = true
    var flag = false
    val binding
        get() = _binding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            val param1 = it.getString(ARG_PARAM1)
            if (param1 == null)
                product = Product()
            else {
                val paramType = object : TypeToken<Product>() {}.type
                product = Gson().fromJson<Product>(param1, paramType)
            }
        }
    }

    companion object {
        fun newInstance(product: Product) =
            ProductInfoFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, Gson().toJson(product))
                }
            }
    }

    fun validation(
        et1: String,
        et2: String,
        et3: String,
        et4: String,
        et5: String,
        et6: String,
        et7: String
    ) {
        flag_validation = true
        if (et2.isBlank()) {
            binding.etName.requestFocus()
            binding.etName.setError("Введите корректные данные")
            flag_validation = false
        }
        if (et3.isBlank() or !(et3.toString().toInt() > 1)) {
            binding.etPrice.requestFocus()
            binding.etPrice.setError("Введите корректные данные")
            flag_validation = false
        }
        if (et4.isBlank() or !(et4.toString().toInt() > 1)) {
            binding.etCode.requestFocus()
            binding.etCode.setError("Введите корректные данные")
            flag_validation = false
        }
        if (et7.isBlank()) {
            binding.etCountry.requestFocus()
            binding.etCountry.setError("Введите корректные данные")
            flag_validation = false
        }
    }
        @SuppressLint("SimpleDateFormat")
        override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            _binding = FragmentProductInfoBinding.inflate(inflater, container, false)
            flag = product.desc.isNotBlank()
            binding.btnSave.text = if (flag) "Изменить" else "Добавить"
            binding.etDate1.setOnDateChangeListener { view, year, month, dayOfMonth ->
                product.prodDate.time =
                    SimpleDateFormat("yyyy.MM.dd").parse("$year.$month.$dayOfMonth")?.time
                        ?: product.prodDate.time
            }
            binding.etName.setText(product.name)
            binding.etPrice.setText(product.price.toString())
            binding.etCode.setText(product.code.toString())
            binding.etInfo.setText(product.desc)
            binding.etSize.setText(product.size)
            binding.etCountry.setText(product.country)
            binding.etDate1.date = product.prodDate.time
            binding.btnCancel.setOnClickListener {
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
            binding.btnSave.setOnClickListener {
                validation(
                    binding.etDate1.date.toString(),
                    binding.etName.text.toString(),
                    binding.etPrice.text.toString(),
                    binding.etCode.text.toString(),
                    binding.etInfo.text.toString(),
                    binding.etSize.text.toString(),
                    binding.etCountry.text.toString(),
                )
                if (flag_validation) {
                    product.name = binding.etName.text.toString()
                    product.price = binding.etPrice.text.toString().toInt()
                    product.code = binding.etCode.text.toString().toInt()
                    product.desc = binding.etInfo.text.toString()
                    product.size = binding.etSize.text.toString()
                    product.country = binding.etCountry.text.toString()
                    if (flag)
                        AppRepository.getInstance().updateProduct(product)
                    else
                        AppRepository.getInstance().addProduct(product)
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                }
            }
            return binding.root
        }
    }