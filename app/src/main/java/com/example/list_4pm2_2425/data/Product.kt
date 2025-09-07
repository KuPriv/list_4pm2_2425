package com.example.list_4pm2_2425.data


import androidx.room.ColumnInfo
import androidx.room.PrimaryKey
import androidx.room.Entity
import androidx.room.Index
import com.google.gson.annotations.SerializedName
import java.util.Date
import java.util.UUID

@Entity(tableName = "products",
    indices = [Index("id"), Index("group_id")])

data class Product(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    @SerializedName("name") var name: String="",
    @SerializedName("code ")var code: Int=0,
    @SerializedName("price") var price: Int=0,
    @SerializedName("prod_date") @ColumnInfo(name= "prod_date") var prodDate: Date=Date(),
    @SerializedName("group_id") @ColumnInfo(name = "group_id") var groupID: UUID?= null,
    @SerializedName("desc") var desc: String="",
    @SerializedName("size") var size: String="",
    @SerializedName("country") var country: String=""
)


