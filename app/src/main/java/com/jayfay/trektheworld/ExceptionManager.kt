package com.jayfay.trektheworld

import javax.inject.Inject
import javax.inject.Singleton
import kotlin.let

@Singleton
class ExceptionManager @Inject constructor() {

    private val exceptions = mutableListOf<String>()

    fun addThrowable(e: Throwable?) {
        e?.let {
            exceptions.add(it.message.orEmpty())
        }
    }
}