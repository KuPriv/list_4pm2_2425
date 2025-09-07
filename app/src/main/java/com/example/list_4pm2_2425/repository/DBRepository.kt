package com.example.list_4pm2_2425.repository

import com.example.list_4pm2_2425.data.Section
import com.example.list_4pm2_2425.data.Group
import com.example.list_4pm2_2425.data.Product
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface DBRepository{

    fun getSection(): Flow<List<Section>>
    suspend fun insertSection(section: Section)
    suspend fun updateSection(section: Section)
    suspend fun insertAllSections(sectionList: List<Section>)
    suspend fun deleteSection(section: Section)
    suspend fun deleteAllSections()


    fun getAllGroups(): Flow<List<Group>>
    fun getSectionGroups(sectionID: UUID): Flow<List<Group>>
    suspend fun insertGroup(group: Group)
    suspend fun deleteGroup(group: Group)
    suspend fun deleteAllGroups()


    fun getAllProducts() : Flow<List<Product>>
    fun getGroupProducts(groupID: UUID) : Flow<List<Product>>
    suspend fun insertProduct(product: Product)
    suspend fun deleteProduct(product: Product)
    suspend fun deleteAllProducts()

}