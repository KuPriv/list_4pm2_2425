package com.example.list_4pm2_2425.repository


import android.telecom.Call
import android.util.Log
import android.widget.TextView
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import com.example.list_4pm2_2425.ListApp4PM_1_2425
import com.example.list_4pm2_2425.MainActivity.AuthStatus
import com.example.list_4pm2_2425.R
import com.example.list_4pm2_2425.data.AccessForUser
import com.example.list_4pm2_2425.data.Section
import com.example.list_4pm2_2425.data.Group
import com.example.list_4pm2_2425.data.MyConsts.TAG
import com.example.list_4pm2_2425.data.Product
import com.example.list_4pm2_2425.database.ListDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.UUID

class AppRepository {
    companion object{
        private var INSTANCE: AppRepository?=null

        fun getInstance(): AppRepository{
            if(INSTANCE == null){
                INSTANCE = AppRepository()
            }
            return INSTANCE ?:
            throw IllegalStateException("Репозиторий не инициализирован")
        }
    }

    var section: MutableLiveData<Section> = MutableLiveData()
    var group: MutableLiveData<Group> = MutableLiveData()
    var product: MutableLiveData<Product> = MutableLiveData()
    var typeOfSort = 1

    fun loadData() {
    }

    fun saveData() {

    }

    fun getSectionPosition(section: Section): Int = listOfSection.value?.indexOfFirst{
        it.id==section.id } ?:-1

    fun getSectionPosition()=getSectionPosition(section.value?: Section())

    fun setCurrentSection(position: Int){
        if(listOfSection.value==null || position<0 ||
            (listOfSection.value?.size!!<=position))
            return
        setCurrentSection(listOfSection.value!![position])
    }

    fun getSearch(s: String, courseID: UUID) =
        (listOfProduct.value?.filter { ((s in it.name) or (s in it.price.toString()) or (s in it.code.toString())) and (it.groupID == courseID) }?.sortedBy { it.code }?: listOf())


    fun setCurrentSection(_section: Section){
        section.postValue(_section)
    }

    fun getGroupPosition(group: Group): Int = listOfGroup.value?.indexOfFirst {
        it.id==group.id} ?:-1

    fun getGroupPosition()=getGroupPosition(group.value?: Group())

    fun setCurrentGroup(position: Int){
        if(listOfGroup.value==null || position<0 ||
            (listOfGroup.value?.size!!<=position))
            return
        setCurrentGroup(listOfGroup.value!![position])
    }

    fun setCurrentGroup(_group: Group){
        group.postValue(_group)
    }

    val sectionGroups
        get()=listOfGroup.value?.filter{it.sectionID == (section.value?.id ?: 0)}?.sortedBy { it.name } ?: listOf()

    fun getSectionGroups(sectionID: UUID) =
        (listOfGroup.value?.filter{ it.sectionID == sectionID }?.sortedBy { it.name } ?: listOf())

    fun getProductPosition(product: Product): Int = listOfProduct.value?.indexOfFirst {
        it.id==product.id} ?:-1

    fun getProductPosition()=getProductPosition(product.value?: Product())

    fun setCurrentProduct(position: Int){
        if(listOfProduct.value==null || position<0 ||
            (listOfProduct.value?.size!!<=position))
            return
        setCurrentProduct(listOfProduct.value!![position])
    }

    fun setCurrentProduct(_product: Product){
        product.postValue(_product)
    }

    fun getGroupProducts(groupID: UUID) =
        (listOfProduct.value?.filter { it.groupID == groupID }?.sortedBy { it.name }?: listOf())
    fun getGroupProductsPrice(groupID: UUID) =
        (listOfProduct.value?.filter { it.groupID == groupID }?.sortedBy { it.price }?: listOf())
    fun getGroupProductsCode(groupID: UUID) =
        (listOfProduct.value?.filter { it.groupID == groupID }?.sortedBy { it.code }?: listOf())


    private val listDB by lazy { OfflineDBRepository(ListDatabase.getDatabase(ListApp4PM_1_2425.context).listDAO()) }

    private val myCoroutineScope = CoroutineScope(Dispatchers.Main)

    fun onDestroy(){
        myCoroutineScope.cancel()
    }

    val listOfSection : LiveData<List<Section>> = listDB.getSection()
        .asLiveData()

    fun addSection(section: Section){
        myCoroutineScope.launch {
            listDB.insertSection(section)
            setCurrentSection(section)
        }
    }

    fun updateSection(section: Section){
        addSection(section)
    }

    fun deleteSection(section: Section){
        myCoroutineScope.launch {
            listDB.deleteSection(section)
            setCurrentSection(0)
        }
    }

    val listOfGroup: LiveData<List<Group>> = listDB.getAllGroups().asLiveData()

    fun addGroup(group: Group){
        myCoroutineScope.launch {
            listDB.insertGroup(group)
            setCurrentGroup(group)
        }
    }

    fun updateGroup(group: Group){
        addGroup(group)
    }

    fun deleteGroup(group: Group){
        myCoroutineScope.launch {
            listDB.deleteGroup(group)
            setCurrentGroup(0)
        }
    }

    val listOfProduct: LiveData<List<Product>> = listDB.getAllProducts().asLiveData()

    fun addProduct(product: Product){
        myCoroutineScope.launch {
            listDB.insertProduct(product)
            setCurrentProduct(product)
        }

    }

    fun updateProduct(product: Product){
        addProduct(product)
    }

    fun deleteProduct(product: Product){
        myCoroutineScope.launch {
            listDB.deleteProduct(product)
            setCurrentProduct(0)
        }
    }

    fun login(userName: String, pwd : String, nthg : TextView){
        if (userName == "admin" && pwd == "admin") {
            nthg.text = (1).toString()
            Log.d(TAG, nthg.text.toString())
        }
        if (userName == "user" && pwd == "user")
            nthg.text = (0).toString()
        nthg.callOnClick()
    }
}