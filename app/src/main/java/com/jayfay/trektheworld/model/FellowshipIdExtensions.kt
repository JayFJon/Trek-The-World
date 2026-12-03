package com.jayfay.trektheworld.model

/**
 * Assumes default id format is location1Id_location2Id
 * @return Pair<id1, id2>
 */
fun String.toLocationIds(): Pair<String, String> {
    return try {
        if (this.contains("_")) {
            val parts = this.split("_")
            if (parts.size >= 2) {
                parts[0] to parts[1]
            } else {
                this to this
            }
        } else {
            this to this
        }
    } catch (e: Exception) {
        this to this
    }
}