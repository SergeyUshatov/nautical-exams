package com.sergius.exam.presentation.store

enum class SubscriptionEnum(val id: String) {
    PRO_1_MONTH("pro_1_month"),
    PRO_3_MONTHS("pro_3_months");

    companion object {

        @JvmStatic
        fun subscriptionIds(): List<String> {
            return SubscriptionEnum.entries.map { it.id }
        }
    }
}