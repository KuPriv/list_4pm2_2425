package com.example.list_4pm2_2425.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.list_4pm2_2425.data.Section
import com.example.list_4pm2_2425.data.Group
import com.example.list_4pm2_2425.data.Product
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface ListDAO {

    @Query("select * from sections order by section_name")
    fun getSection(): Flow<List<Section>>

    @Insert(entity = Section::class, onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSections(section: Section)

    @Update(entity = Section::class)
    suspend fun updateSection(section: Section)

    @Insert(entity = Section::class, onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSections(sectionList: List<Section>)

    @Delete(entity = Section::class)
    suspend fun deleteSection(section: Section)

    @Query("delete from sections")
    suspend fun deleteAllSections()

    @Query("select * from groups")
    fun getAllGroups(): Flow<List<Group>>

    @Query("select * from groups where section_id=:sectionID")
    fun getSectionGroups(sectionID: UUID): Flow<List<Group>>

    @Insert(entity = Group::class, onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: Group)

    @Delete(entity = Group::class)
    suspend fun deleteGroup(group: Group)

    @Query("delete from groups")
    suspend fun deleteAllGroups()

    @Query("select * from products")
    fun getAllProducts(): Flow<List<Product>>

    @Query("select * from products where group_id=:groupID")
    fun getGroupProducts(groupID: UUID): Flow<List<Product>>

    @Insert(entity = Product::class, onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Delete(entity = Product::class)
    suspend fun deleteProduct(product: Product)

    @Query("delete from products")
    suspend fun deleteAllProducts()

}