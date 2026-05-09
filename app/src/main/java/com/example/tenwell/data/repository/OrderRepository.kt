package com.example.tenwell.data.repository

import com.example.tenwell.data.dao.OrderDao
import com.example.tenwell.data.dao.OrderItemDao
import com.example.tenwell.data.model.Order
import com.example.tenwell.data.model.OrderItem
import com.example.tenwell.data.model.OrderStatus
import kotlinx.coroutines.flow.Flow

class OrderRepository(
    private val orderDao: OrderDao,
    private val orderItemDao: OrderItemDao
) {
    fun getAllOrders(): Flow<List<Order>> = orderDao.getAllOrders()
    fun getOrdersByUser(userId: String): Flow<List<Order>> = orderDao.getOrdersByUser(userId)
    suspend fun getOrderById(orderId: String) = orderDao.getOrderById(orderId)
    fun getOrdersByStatus(status: OrderStatus): Flow<List<Order>> = orderDao.getOrdersByStatus(status)
    fun getOrdersByStatuses(statuses: List<OrderStatus>): Flow<List<Order>> = orderDao.getOrdersByStatuses(statuses)
    
    suspend fun insertOrder(order: Order) = orderDao.insertOrder(order)
    suspend fun updateOrder(order: Order) = orderDao.updateOrder(order)
    suspend fun updateOrderStatus(orderId: String, status: OrderStatus, updatedAt: Long = System.currentTimeMillis()) = 
        orderDao.updateOrderStatus(orderId, status, updatedAt)
    
    suspend fun approveOrder(orderId: String, approvedBy: String, status: OrderStatus, updatedAt: Long = System.currentTimeMillis()) =
        orderDao.approveOrder(orderId, approvedBy, updatedAt, status, updatedAt)
    
    suspend fun executeOrder(orderId: String, executedBy: String, status: OrderStatus, updatedAt: Long = System.currentTimeMillis()) =
        orderDao.executeOrder(orderId, executedBy, updatedAt, status, updatedAt)
    
    fun getItemsByOrderId(orderId: String): Flow<List<OrderItem>> = orderItemDao.getItemsByOrderId(orderId)
    suspend fun getItemsByOrderIdSync(orderId: String) = orderItemDao.getItemsByOrderIdSync(orderId)
    suspend fun insertOrderItem(item: OrderItem) = orderItemDao.insertOrderItem(item)
    suspend fun insertAllOrderItems(items: List<OrderItem>) = orderItemDao.insertAllOrderItems(items)
}
