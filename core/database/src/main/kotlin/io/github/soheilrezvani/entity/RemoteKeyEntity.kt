package io.github.soheilrezvani.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "remote_keys")
data class RemoteKeyEntity(@PrimaryKey val label: String, val nextSkip: Int?)
