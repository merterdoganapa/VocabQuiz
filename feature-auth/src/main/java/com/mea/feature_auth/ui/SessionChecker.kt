package com.mea.feature_auth.ui

import com.mea.core_data.data.UserData

/** Restores an existing Firebase session, if there is one. */
fun interface SessionChecker {
    suspend operator fun invoke(): Result<UserData>
}
