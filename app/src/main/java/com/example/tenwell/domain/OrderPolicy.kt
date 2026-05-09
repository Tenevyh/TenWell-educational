package com.example.tenwell.domain

import com.example.tenwell.data.model.OrderStatus

/**
 * Единое место для правил заказа.
 *
 * Логика вынесена из UI/ViewModel, чтобы:
 * - правила было проще читать и менять;
 * - их можно было покрыть unit-тестами без Android окружения.
 */
object OrderPolicy {
    /**
     * Порог (в рублях), после которого заказ уходит на согласование.
     * Значение вынесено в константу, чтобы правило было легко параметризовать.
     */
    const val APPROVAL_AMOUNT_THRESHOLD = 3000.0

    fun requiresApproval(totalAmount: Double, hasApprovalRestrictedMedicine: Boolean): Boolean {
        // Согласование требуется либо из-за состава (ограниченные позиции),
        // либо из-за суммы (дорогие заказы).
        return hasApprovalRestrictedMedicine || totalAmount > APPROVAL_AMOUNT_THRESHOLD
    }

    fun initialStatus(requiresApproval: Boolean): OrderStatus {
        // Если согласование не нужно, заказ сразу попадает в общий пул обработки.
        return if (requiresApproval) OrderStatus.APPROVAL_REQUIRED else OrderStatus.PENDING
    }

    fun canSpend(usedLimit: Double, monthlyLimit: Double, orderAmount: Double): Boolean {
        // Лимит проверяется до создания заказа: так проще объяснить пользователю причину отказа,
        // и не возникает "создался, но потом откатился".
        return usedLimit + orderAmount <= monthlyLimit
    }

    fun availableLimit(usedLimit: Double, monthlyLimit: Double): Double {
        // На случай неконсистентных данных (usedLimit > monthlyLimit) не возвращается отрицательное значение.
        return (monthlyLimit - usedLimit).coerceAtLeast(0.0)
    }

    fun limitDeficit(usedLimit: Double, monthlyLimit: Double, orderAmount: Double): Double {
        // Сколько не хватает лимита, чтобы заказ можно было оформить.
        return (orderAmount - availableLimit(usedLimit, monthlyLimit)).coerceAtLeast(0.0)
    }
}
