package com.example.droidmentor.database

import android.database.sqlite.SQLiteDatabaseLockedException
import android.database.sqlite.SQLiteException

suspend fun <T> persisting(errorMessage: String, block: suspend () -> T): T =
    try {
        block()
    } catch (e: SQLiteDatabaseLockedException) {
        throw RecoverablePersistenceException(errorMessage,e)
    } catch (e: SQLiteException) {
        throw UnrecoverablePersistenceException(errorMessage,e)
    }