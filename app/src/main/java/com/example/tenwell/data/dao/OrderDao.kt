package com.example.tenwell.data.dao

import androidx.room.*
import com.example.tenwell.data.model.Order
import com.example.tenwell.data.model.OrderStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun getAllOrders(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY createdAt DESC")
    fun getOrdersByUser(userId: String): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE id = :orderId")
    suspend fun getOrderById(orderId: String): Order?

    @Query("SELECT * FROM orders WHERE status = :status ORDER BY createdAt DESC")
    fun getOrdersByStatus(status: OrderStatus): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE status IN (:statuses) ORDER BY createdAt DESC")
    fun getOrdersByStatuses(statuses: List<OrderStatus>): Flow<List<Order>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)

    @Update
    suspend fun updateOrder(order: Order)

    @Query("UPDATE orders SET status = :status, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: OrderStatus, updatedAt: Long)

    @Query("UPDATE orders SET approvedBy = :approvedBy, approvedAt = :approvedAt, status = :status, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun approveOrder(orderId: String, approvedBy: String, approvedAt: Long, status: OrderStatus, updatedAt: Long)

    @Query("UPDATE orders SET executedBy = :executedBy, executedAt = :executedAt, status = :status, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun executeOrder(orderId: String, executedBy: String, executedAt: Long, status: OrderStatus, updatedAt: Long)
}
