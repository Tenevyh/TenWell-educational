package com.example.tenwell.data.database

import androidx.room.TypeConverter
import com.example.tenwell.data.model.*

class Converters {
    @TypeConverter
    fun fromUserRole(value: UserRole): String = value.name

    @TypeConverter
    fun toUserRole(value: String): UserRole = UserRole.valueOf(value)

    @TypeConverter
    fun fromMedicineCategory(value: MedicineCategory): String = value.name

    @TypeConverter
    fun toMedicineCategory(value: String): MedicineCategory = MedicineCategory.valueOf(value)

    @TypeConverter
    fun fromMedicineForm(value: MedicineForm): String = value.name

    @TypeConverter
    fun toMedicineForm(value: String): MedicineForm = MedicineForm.valueOf(value)

    @TypeConverter
    fun fromOrderStatus(value: OrderStatus): String = value.name

    @TypeConverter
    fun toOrderStatus(value: String): OrderStatus = OrderStatus.valueOf(value)

    @TypeConverter
    fun fromDeliveryMethod(value: DeliveryMethod): String = value.name

    @TypeConverter
    fun toDeliveryMethod(value: String): DeliveryMethod = DeliveryMethod.valueOf(value)

    @TypeConverter
    fun fromAuditAction(value: AuditAction): String = value.name

    @TypeConverter
    fun toAuditAction(value: String): AuditAction = AuditAction.valueOf(value)
}
