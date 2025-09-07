package com.example.list_4pm2_2425.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.util.UUID

@Entity(tableName = "sections",
    indices = [Index("id"), Index("section_name")],
)
data class Section(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    @SerializedName("section_name") @ColumnInfo(name = "section_name") var name: String = "",
)
