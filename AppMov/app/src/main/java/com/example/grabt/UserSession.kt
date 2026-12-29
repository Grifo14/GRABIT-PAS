package com.example.grabt

// Holds the active user session data in memory while the app is running
object UserSession {
    var currentClientId: Int = -1
    var currentRestaurantId: Int = -1
    var currentDeliveryId: Int = -1
    var firebaseUid: String? = null
    var userRole: String? = null // "Cl", "Emp", or "Est"

    // Reset all session data on logout
    fun clear() {
        currentClientId = -1
        currentRestaurantId = -1
        currentDeliveryId = -1
        firebaseUid = null
        userRole = null
    }
}