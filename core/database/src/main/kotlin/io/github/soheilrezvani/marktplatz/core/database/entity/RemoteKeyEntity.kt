package io.github.soheilrezvani.marktplatz.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "remote_keys")
data class RemoteKeyEntity(@PrimaryKey val label: String, val nextSkip: Int?)
