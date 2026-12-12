package com.mea.core_data.session

/** Counts the changes made to the learner's progress on the server, so anything kept from it knows it is old. */
object Progress {
    @Volatile
    var version: Int = 0
        private set

    @Synchronized
    fun changed() {
        version++
    }
}
