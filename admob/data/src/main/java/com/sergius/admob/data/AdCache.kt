package com.sergius.admob.data

interface AdCache<AD_TYPE> {
    fun size(): Int
    fun maxSize(): Int
    fun add(ad: AD_TYPE)
    fun getAndRemove(): AD_TYPE?
    fun isEmpty(): Boolean
    fun shouldPreLoadAds(): Boolean
    fun evictStaleAds()
}