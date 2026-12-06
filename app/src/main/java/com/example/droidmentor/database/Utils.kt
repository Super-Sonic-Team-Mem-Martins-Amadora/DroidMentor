package com.example.droidmentor.database

import android.database.sqlite.SQLiteDatabaseLockedException
import android.database.sqlite.SQLiteException
import com.example.droidmentor.core.exceptions.RecoverablePersistenceException
import com.example.droidmentor.core.exceptions.UnrecoverablePersistenceException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch

suspend fun <T> persistingSuspend(errorMessage: String, block: suspend () -> T): T =
    try {
        block()
    } catch (e: SQLiteDatabaseLockedException) {
        throw RecoverablePersistenceException(errorMessage, e)
    } catch (e: SQLiteException) {
        throw UnrecoverablePersistenceException(errorMessage, e)
    }

fun <T> Flow<T>.persistingFlow(errorMessage: String): Flow<T> =
    catch { e ->
        when (e) {
            is SQLiteDatabaseLockedException ->
                throw RecoverablePersistenceException(errorMessage, e)
            is SQLiteException ->
                throw UnrecoverablePersistenceException(errorMessage, e)
            else -> throw e
        }
    }