package com.example.handicapedfinderapp

import java.util.UUID

// Data Models
data class User(
    var id: String = "",
    val name: String,
    val email: String,
    val contactNumber: String = "N/A",
    val role: String, // "ADMIN", "FAMILY", "PUBLIC"
    var status: String = "Active" // "Active", "Inactive", "Banned"
)

data class SightingReport(
    var id: String = "", // Map to reportId
    var imageResId: Int = R.drawable.blind,
    var name: String = "",
    var age: Int = 0,
    var location: String = "",
    var description: String = "No description provided",
    var status: String = "PENDING",
    var relation: String = "Other",
    var contactNumber: String = "", // Matches Firebase key
    var gender: String = "Not Specified",
    var city: String? = ""
)


data class Sighting(
    var id: String = "",
    var reporterName: String = "",
    var reporterContact: String = "",
    var location: String = "",
    var message: String = "",
    var timestamp: String = "",
    var status: String = "PENDING"
)

// Singleton Repository (Now Empty - Firebase Used Instead)
object ReportRepository {
    // Repository is now deprecated in favor of direct Firebase calls.
    // Kept to avoid breaking imports if any left, but should be empty.
}
