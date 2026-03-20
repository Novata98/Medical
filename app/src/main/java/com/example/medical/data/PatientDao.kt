package com.example.medical.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PatientDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatient(patient: PatientEntity)

    @Query(
        """
        SELECT * FROM patients
        WHERE (:query = '')
           OR name LIKE '%' || :query || '%'
           OR document LIKE '%' || :query || '%'
        ORDER BY id DESC
        """
    )
    fun searchPatients(query: String): Flow<List<PatientEntity>>
}
