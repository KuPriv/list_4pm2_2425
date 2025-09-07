package com.example.list_4pm2_2425.app_view_models

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.list_4pm2_2425.data.Group
import com.example.list_4pm2_2425.data.Product
import com.example.list_4pm2_2425.fragments.ProductsFragment
import com.example.list_4pm2_2425.fragments.ProductsFragment.Companion
import com.example.list_4pm2_2425.repository.AppRepository

class ProductsViewModel : ViewModel() {
    var productList: MutableLiveData<List<Product>> = MutableLiveData()
    private var _product: Product? = null
    val product
        get()=_product

    lateinit var group : Group

    fun set_Group(group: Group){
        this.group = group
        AppRepository.getInstance().listOfProduct.observeForever{
            productList.postValue(AppRepository.getInstance().getGroupProducts(group.id))
        }
        AppRepository.getInstance().product.observeForever{
            _product = it
        }
    }

    fun search(s: String){
        AppRepository.getInstance().listOfProduct.observeForever{
            productList.postValue(AppRepository.getInstance().getSearch(s, group!!.id))
        }
    }

    fun update_info(typeSort: Int){
        if (typeSort == 1)
            AppRepository.getInstance().listOfProduct.observeForever{
                productList.postValue(AppRepository.getInstance().getGroupProducts(this.group!!.id))
            }
        if (typeSort == 2)
            AppRepository.getInstance().listOfProduct.observeForever{
                productList.postValue(AppRepository.getInstance().getGroupProductsPrice(group!!.id))
            }
        if (typeSort == 3)
            AppRepository.getInstance().listOfProduct.observeForever{
                productList.postValue(AppRepository.getInstance().getGroupProductsCode(group!!.id))
            }
        AppRepository.getInstance().product.observeForever{
            _product=it
        }
    }

    fun deleteProduct(){
        if(product != null)
            AppRepository.getInstance().deleteProduct(product!!)
    }

    fun setCurrentProduct(product: Product){
        AppRepository.getInstance().setCurrentProduct(product)
    }


}