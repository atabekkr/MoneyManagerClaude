package com.atabekdev.moneymanagerclaude.data.local.dao

import androidx.room.*
import com.atabekdev.moneymanagerclaude.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query(
        """SELECT * FROM transactions
        WHERE (:fromDate IS NULL OR timestamp >= :fromDate)
        AND (:toDate IS NULL OR timestamp <= :toDate)
        AND (:currencyCode IS NULL OR currencyCode = :currencyCode)
        ORDER BY timestamp DESC"""
    )
    fun getFiltered(
        fromDate: Long?,
        toDate: Long?,
        currencyCode: String?
    ): Flow<List<TransactionEntity>>

    @Query(
        """SELECT * FROM transactions
        WHERE type = :type
        AND (:fromDate IS NULL OR timestamp >= :fromDate)
        AND (:toDate IS NULL OR timestamp <= :toDate)
        AND (:currencyCode IS NULL OR currencyCode = :currencyCode)
        AND (:label IS NULL OR label = :label)
        ORDER BY timestamp DESC"""
    )
    fun getFilteredByType(
        type: String,
        fromDate: Long?,
        toDate: Long?,
        currencyCode: String?,
        label: String?
    ): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)
}