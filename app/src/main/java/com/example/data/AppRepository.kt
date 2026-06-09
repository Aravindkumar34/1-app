package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

class AppRepository(private val db: AppDatabase) {
    private val memberDao = db.memberDao()
    private val leadDao = db.leadDao()
    private val paymentDao = db.paymentDao()
    private val attendanceDao = db.attendanceDao()
    private val trainerDao = db.trainerDao()

    val allMembers: Flow<List<Member>> = memberDao.getAllMembersFlow()
    val allLeads: Flow<List<Lead>> = leadDao.getAllLeadsFlow()
    val allPayments: Flow<List<Payment>> = paymentDao.getAllPaymentsFlow()
    val allAttendanceLogs: Flow<List<AttendanceLog>> = attendanceDao.getAllAttendanceLogsFlow()
    val allTrainers: Flow<List<Trainer>> = trainerDao.getAllTrainersFlow()

    fun getMembersByBranch(branch: String): Flow<List<Member>> = memberDao.getMembersByBranchFlow(branch)
    fun getAttendanceByBranch(branch: String): Flow<List<AttendanceLog>> = attendanceDao.getAttendanceLogsByBranchFlow(branch)

    // Prepopulate DB if empty
    suspend fun checkAndPrepopulate() = withContext(Dispatchers.IO) {
        val currentTrainers = trainerDao.getAllTrainersFlow().first()
        if (currentTrainers.isEmpty()) {
            // Seed Trainers
            val seedTrainers = listOf(
                Trainer(name = "Marcus 'Iron' Vance", specialty = "Strength & Powerbuilding", bio = "Former bodybuilding champion with 12+ years training elite athletes.", rating = 4.9, activeStudents = 18, imageIndex = 1),
                Trainer(name = "Seraphina Stone", specialty = "Yoga & Mindfulness Flow", bio = "Specializes in deep mobility, breath control, and holistic mind-muscle therapy.", rating = 4.8, activeStudents = 14, imageIndex = 2),
                Trainer(name = "Leopold 'Hype' Rossi", specialty = "HIIT & Cardio Athleticism", bio = "High-energy functional coach. Certified Olympic lifting specialist.", rating = 4.7, activeStudents = 22, imageIndex = 3),
                Trainer(name = "Kira Vance", specialty = "Pilates & Core Dynamics", bio = "Expert in postural alignment, athletic rehabilitation, and core sculpt.", rating = 4.9, activeStudents = 15, imageIndex = 4)
            )
            for (t in seedTrainers) {
                trainerDao.insertTrainer(t)
            }
        }

        val currentMembers = memberDao.getAllMembersFlow().first()
        if (currentMembers.isEmpty()) {
            val weekFromNow = Calendar.getInstance().apply { add(Calendar.DATE, 7) }.timeInMillis
            val sixMonthsFromNow = Calendar.getInstance().apply { add(Calendar.MONTH, 6) }.timeInMillis
            val oneMonthAgo = Calendar.getInstance().apply { add(Calendar.MONTH, -1) }.timeInMillis

            val seedMembers = listOf(
                Member(name = "Alex Mercer", email = "alex@cybernet.io", phone = "+1 (555) 349-2311", membershipType = "Elite Performance", status = "Active", expiryDate = sixMonthsFromNow, enrolledBranch = "Downtown", profilePhotoIndex = 1, checkInCount = 42),
                Member(name = "Elena Rostova", email = "elena.r@hologram.net", phone = "+1 (555) 983-2004", membershipType = "Premium VIP", status = "Active", expiryDate = sixMonthsFromNow, enrolledBranch = "Midtown", profilePhotoIndex = 2, checkInCount = 31),
                Member(name = "Dianne Sterling", email = "dianne.s@apex.co", phone = "+1 (555) 233-9111", membershipType = "Standard Core", status = "Suspended", expiryDate = weekFromNow, enrolledBranch = "Downtown", profilePhotoIndex = 3, checkInCount = 12),
                Member(name = "Kenji Sato", email = "kenjisato@shogun.jp", phone = "+1 (555) 762-0922", membershipType = "Elite Performance", status = "Active", expiryDate = sixMonthsFromNow, enrolledBranch = "Uptown", profilePhotoIndex = 4, checkInCount = 55),
                Member(name = "Marcus Reed", email = "mreed@vortex.org", phone = "+1 (555) 455-8912", membershipType = "Standard Core", status = "Expired", expiryDate = oneMonthAgo, enrolledBranch = "Downtown", profilePhotoIndex = 5, checkInCount = 6)
            )

            for (m in seedMembers) {
                val memberId = memberDao.insertMember(m).toInt()
                
                // Add initial payment corresponding to membership
                val amount = when (m.membershipType) {
                    "Elite Performance" -> 199.99
                    "Premium VIP" -> 149.99
                    else -> 99.99
                }
                paymentDao.insertPayment(
                    Payment(
                        memberId = memberId,
                        memberName = m.name,
                        amount = amount,
                        planType = m.membershipType,
                        status = "Completed",
                        date = System.currentTimeMillis() - (86400000L * 15) // 15 days ago
                    )
                )

                // Add initial attendance logs
                attendanceDao.insertAttendanceLog(
                    AttendanceLog(
                        memberId = memberId,
                        memberName = m.name,
                        branchName = m.enrolledBranch,
                        checkInTime = System.currentTimeMillis() - (3600000L * 2) // 2 hours ago
                    )
                )
            }
        }

        val currentLeads = leadDao.getAllLeadsFlow().first()
        if (currentLeads.isEmpty()) {
            val seedLeads = listOf(
                Lead(name = "Sophia Henderson", email = "sophia.h@cloud.net", phone = "+1 (555) 211-5401", source = "Social Media", level = "Hot", status = "Trial", notes = "Attended Saturday morning intro class. Extremely motivated to start weightloss journey."),
                Lead(name = "Benjamin Shaw", email = "bshaw@titan.com", phone = "+1 (555) 873-1994", source = "Walk-In", level = "Warm", status = "New", notes = "Inquired about corporate discounts. Working as a Software Architect downtown."),
                Lead(name = "Theresa Wells", email = "twells@vivid.ca", phone = "+1 (555) 604-3294", source = "Web Form", level = "Cold", status = "Contacted", notes = "Submitted form on website. Left voicemail. Prefers evening workouts.")
            )
            for (l in seedLeads) {
                leadDao.insertLead(l)
            }
        }
    }

    // Members CRUD
    suspend fun insertMember(member: Member): Int = withContext(Dispatchers.IO) {
        memberDao.insertMember(member).toInt()
    }

    suspend fun updateMember(member: Member) = withContext(Dispatchers.IO) {
        memberDao.updateMember(member)
    }

    suspend fun deleteMember(id: Int) = withContext(Dispatchers.IO) {
        memberDao.deleteMemberById(id)
    }

    suspend fun getMemberById(id: Int): Member? = withContext(Dispatchers.IO) {
        memberDao.getMemberById(id)
    }

    // QR Check-In with validation
    suspend fun processQrCheckIn(qrCode: String, branch: String): CheckInResult = withContext(Dispatchers.IO) {
        val member = memberDao.getMemberByQrCode(qrCode)
            ?: return@withContext CheckInResult.Error("Access Denied: Unrecognized Membership Pass ID ($qrCode)")

        when (member.status) {
            "Suspended" -> {
                attendanceDao.insertAttendanceLog(
                    AttendanceLog(
                        memberId = member.id,
                        memberName = member.name,
                        branchName = branch,
                        status = "Denied: Account Suspended"
                    )
                )
                return@withContext CheckInResult.Denied(member, "Access Blocked: Account has been suspended by management.")
            }
            "Expired" -> {
                attendanceDao.insertAttendanceLog(
                    AttendanceLog(
                        memberId = member.id,
                        memberName = member.name,
                        branchName = branch,
                        status = "Denied: Pass Expired"
                    )
                )
                return@withContext CheckInResult.Denied(member, "Access Blocked: Custom membership pass has expired. Renewal required.")
            }
            else -> {
                // Check for double scan in last 5 minutes to prevent duplicate entry fraud
                val logs = attendanceDao.getAllAttendanceLogsFlow().first()
                val recentLog = logs.firstOrNull { it.memberId == member.id }
                if (recentLog != null && (System.currentTimeMillis() - recentLog.checkInTime) < 300000L) {
                    attendanceDao.insertAttendanceLog(
                        AttendanceLog(
                            memberId = member.id,
                            memberName = member.name,
                            branchName = branch,
                            status = "Double Scan Blocked"
                        )
                    )
                    return@withContext CheckInResult.DoubleCheckIn(member, "Security Warning: Repeated scans detected. Anti-passback activated.")
                }

                // Successful Scan
                val updatedMember = member.copy(checkInCount = member.checkInCount + 1)
                memberDao.updateMember(updatedMember)

                attendanceDao.insertAttendanceLog(
                    AttendanceLog(
                        memberId = member.id,
                        memberName = member.name,
                        branchName = branch,
                        status = "Success"
                    )
                )
                return@withContext CheckInResult.Success(updatedMember)
            }
        }
    }

    // CRM Leads CRUD
    suspend fun insertLead(lead: Lead) = withContext(Dispatchers.IO) {
        leadDao.insertLead(lead)
    }

    suspend fun updateLead(lead: Lead) = withContext(Dispatchers.IO) {
        leadDao.updateLead(lead)
    }

    suspend fun deleteLead(id: Int) = withContext(Dispatchers.IO) {
        leadDao.deleteLeadById(id)
    }

    // AI Scoring based on simple dynamic criteria and helper
    fun scoreLeadLocally(age: Int, activityFrequency: Int, trialAttended: Boolean, goalScore: Int): String {
        val total = (if (age in 20..40) 2 else 1) + 
                    (if (activityFrequency >= 3) 4 else activityFrequency) + 
                    (if (trialAttended) 4 else 0) + 
                    (if (goalScore > 7) 2 else 0)
        return when {
            total >= 8 -> "Hot"
            total >= 5 -> "Warm"
            else -> "Cold"
        }
    }

    // Payments
    suspend fun processPayment(memberId: Int, memberName: String, amount: Double, planType: String, status: String = "Completed"): Payment = withContext(Dispatchers.IO) {
        val payObj = Payment(
            memberId = memberId,
            memberName = memberName,
            amount = amount,
            planType = planType,
            status = status
        )
        paymentDao.insertPayment(payObj)
        
        // Also update member if expiry is handled
        val member = memberDao.getMemberById(memberId)
        if (member != null) {
            val extension = when (planType) {
                "Elite Performance" -> 180L * 86400000L // 6 months
                "Premium VIP" -> 30L * 86400000L // 1 month
                else -> 30L * 86400000L
            }
            val newExpiry = System.currentTimeMillis() + extension
            memberDao.updateMember(member.copy(expiryDate = newExpiry, status = "Active", membershipType = planType))
        }
        payObj
    }

    // AI Fitness Coach Logic using Gemini API Helper
    suspend fun getAIFitnessPlan(
        age: Int,
        gender: String,
        height: Int,
        weight: Int,
        goal: String,
        activityLevel: String
    ): String {
        val systemPrompt = """
            You are the ultimate AI Fitness Coach inside the ultra-premium FitSphere Pro Gym Management ecosystem.
            Provide precise, elite-level fitness guidance based on the user's details.
            Format your output using clean Markdown, with sections:
            - 💪 FITSPHERE NUTRITION ANALYSIS
            - ⚡ WORKOUT SPLIT (Optimized for the goal)
            - 🥗 DAILY DIET FRAMEWORK
            - 💎 PROFESSIONAL ADVICE (SaaS Elite Lifestyle Tip)
            Keep the tone ultra-supportive, energetic, high-performance, and motivating. Avoid flowery preambles. Run calculations and recommendations perfectly.
        """.trimIndent()

        val prompt = """
            Generate an elite athletic guidance plan for:
            - Age: $age
            - Gender: $gender
            - Height: $height cm
            - Weight: $weight kg
            - Primary Goal: $goal
            - Activity Level: $activityLevel
            
            Provide real target calorie and protein intake calculations. Provide a solid workout split structure. Keep your answer professional and impactful.
        """.trimIndent()

        return GeminiApiHelper.generateContent(prompt, systemPrompt)
    }

    // AI Lead Scorer using Gemini
    suspend fun getAILeadScoreAnalysis(
        leadName: String,
        inquiryText: String,
        phoneGiven: Boolean,
        emailGiven: Boolean,
        referralSource: String
    ): String {
        val systemPrompt = """
            You are FitSphere Pro's proprietary AI CRM Sales Intelligence algorithm.
            You evaluate incoming lead details and score them as "Hot Lead", "Warm Lead", or "Cold Lead".
            Provide a response in structured JSON with:
            {
               "score": "Hot" | "Warm" | "Cold",
               "confidence": 0.0 - 1.0,
               "conversionProbability": "XX%",
               "suggestedAction": "First direct action for the sales receptionist to convert",
               "salesRationale": "1 sentence explain why"
            }
            Only return the JSON object, absolutely no surrounding formatting wrapper except clean JSON. Avoid markdown tags like ```json if possible, or keep it perfectly readable.
        """.trimIndent()

        val prompt = """
            Analyze lead:
            - Name: $leadName
            - Inquiry: "$inquiryText"
            - Contact info complete: Phone ($phoneGiven), Email ($emailGiven)
            - Marketing Channel: $referralSource
        """.trimIndent()

        return GeminiApiHelper.generateContent(prompt, systemPrompt)
    }
}

sealed class CheckInResult {
    data class Success(val member: Member) : CheckInResult()
    data class Denied(val member: Member, val reason: String) : CheckInResult()
    data class DoubleCheckIn(val member: Member, val message: String) : CheckInResult()
    data class Error(val message: String) : CheckInResult()
}
