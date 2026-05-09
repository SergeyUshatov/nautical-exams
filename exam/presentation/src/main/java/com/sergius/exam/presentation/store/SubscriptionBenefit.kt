package com.sergius.exam.presentation.store

enum class SubscriptionBenefit(val description: String) {
    NO_ADS("No ads"),
    NO_LIMIT("No Limit on tests");

    companion object {

        @JvmStatic
        fun benefits(): List<String> {
            return SubscriptionBenefit.entries.map { it.description }
        }
    }
}