package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String,
    val membershipType: String, // Premium VIP, Standard Core, Elite Performance
    val status: String, // Active, Suspended, Expired
    val qrCodeId: String = UUID.randomUUID().toString().take(8).uppercase(),
    val expiryDate: Long,
    val medicalNotes: String = "",
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val profilePhotoIndex: Int = 0, // Selection of presets for simulation
    val checkInCount: Int = 0,
    val enrolledBranch: String = "Downtown" // Downtown, Midtown, Uptown
)

@Entity(tableName = "leads")
data class Lead(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String,
    val source: String, // Social Media, Walk-In, Web Form, Referral
    val level: String, // Hot, Warm, Cold
    val status: String, // New, Contacted, Trial, Signed
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val memberId: Int,
    val memberName: String,
    val amount: Double,
    val planType: String,
    val status: String, // Completed, Pending, Failed
    val referenceId: String = "TXN-${UUID.randomUUID().toString().take(8).uppercase()}",
    val date: Long = System.currentTimeMillis(),
    val invoiceNumber: String = "INV-${(100000 + (Math.random() * 899999).toInt())}"
)

@Entity(tableName = "attendance_logs")
data class AttendanceLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val memberId: Int,
    val memberName: String,
    val checkInTime: Long = System.currentTimeMillis(),
    val branchName: String,
    val status: String = "Success" // Success, Double Check-In, Suspended Account
)

@Entity(tableName = "trainers")
data class Trainer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val specialty: String, // Strength, Cardio, Pilates, Yoga
    val bio: String,
    val rating: Double,
    val activeStudents: Int,
    val imageIndex: Int = 0
)
