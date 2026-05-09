package com.example.tenwell

import com.example.tenwell.data.model.OrderStatus
import com.example.tenwell.domain.OrderPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrderPolicyTest {
    @Test
    fun initialStatus_isApprovalRequired_whenAmountExceedsThreshold() {
        val requiresApproval = OrderPolicy.requiresApproval(
            totalAmount = 3000.01,
            hasApprovalRestrictedMedicine = false
        )

        assertTrue(requiresApproval)
        assertEquals(OrderStatus.APPROVAL_REQUIRED, OrderPolicy.initialStatus(requiresApproval))
    }

    @Test
    fun initialStatus_isApprovalRequired_whenMedicineIsRestricted() {
        val requiresApproval = OrderPolicy.requiresApproval(
            totalAmount = 150.0,
            hasApprovalRestrictedMedicine = true
        )

        assertTrue(requiresApproval)
        assertEquals(OrderStatus.APPROVAL_REQUIRED, OrderPolicy.initialStatus(requiresApproval))
    }

    @Test
    fun initialStatus_isPending_whenNoApprovalRulesAreTriggered() {
        val requiresApproval = OrderPolicy.requiresApproval(
            totalAmount = 1500.0,
            hasApprovalRestrictedMedicine = false
        )

        assertFalse(requiresApproval)
        assertEquals(OrderStatus.PENDING, OrderPolicy.initialStatus(requiresApproval))
    }

    @Test
    fun limitDeficit_returnsOnlyMissingAmount() {
        assertFalse(OrderPolicy.canSpend(usedLimit = 4500.0, monthlyLimit = 5000.0, orderAmount = 700.0))
        assertEquals(500.0, OrderPolicy.availableLimit(usedLimit = 4500.0, monthlyLimit = 5000.0), 0.0)
        assertEquals(200.0, OrderPolicy.limitDeficit(usedLimit = 4500.0, monthlyLimit = 5000.0, orderAmount = 700.0), 0.0)
    }
}
