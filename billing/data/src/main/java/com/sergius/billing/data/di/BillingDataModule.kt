package com.sergius.billing.data.di

import com.sergius.billing.data.BillingClientWrapper
import org.koin.dsl.module

val billingDataModule = module {
    single {
        BillingClientWrapper(
            context = get(),
            coroutineScope = get()
        )
    }
}