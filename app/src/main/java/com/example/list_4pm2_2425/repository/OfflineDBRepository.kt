package com.example.list_4pm2_2425.repository

import com.example.list_4pm2_2425.data.Section
import com.example.list_4pm2_2425.data.Group
import com.example.list_4pm2_2425.data.Product
import com.example.list_4pm2_2425.database.ListDAO
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class OfflineDBRepository(val dao: ListDAO): DBRepository {

    override fun getSection(): Flow<List<Section>> = dao.getSection()
    override suspend fun insertSection(section: Section) = dao.insertSections(section)
    override suspend fun updateSection(section: Section) = dao.updateSection(section)
    override suspend fun insertAllSections(sectionList: List<Section>) = dao.insertAllSections(sectionList)
    override suspend fun deleteSection(section: Section) = dao.deleteSection(section)
    override suspend fun deleteAllSections() = dao.deleteAllSections()


    override fun getAllGroups(): Flow<List<Group>> = dao.getAllGroups()
    override fun getSectionGroups(sectionID: UUID): Flow<List<Group>> = dao.getSectionGroups(sectionID)
    override suspend fun insertGroup(group: Group) = dao.insertGroup(group)
    override suspend fun deleteGroup(group: Group) = dao.deleteGroup(group)
    override suspend fun deleteAllGroups() = dao.deleteAllGroups()



    override fun getAllProducts(): Flow<List<Product>> = dao.getAllProducts()
    override fun getGroupProducts(groupID: UUID): Flow<List<Product>> = dao.getGroupProducts(groupID)
    override suspend fun insertProduct(product: Product) = dao.insertProduct(product)
    override suspend fun deleteProduct(product: Product) = dao.deleteProduct(product)
    override suspend fun deleteAllProducts() = dao.deleteAllProducts()

}