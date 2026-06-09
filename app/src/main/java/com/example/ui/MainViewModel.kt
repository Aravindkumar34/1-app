package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = AppRepository(db)

    // Auth & RBAC State
    private val _currentRole = MutableStateFlow("Super Admin") // Super Admin, Manager, Trainer, Receptionist, Member
    val currentRole: StateFlow<String> = _currentRole.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(true) // Start logged in for seamless demo/explorability
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    // Multi-branch state
    private val _currentBranch = MutableStateFlow("Downtown") // Downtown, Midtown, Uptown
    val currentBranch: StateFlow<String> = _currentBranch.asStateFlow()

    // Flows from DB
    val allMembers = repository.allMembers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allLeads = repository.allLeads.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allPayments = repository.allPayments.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allAttendanceLogs = repository.allAttendanceLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allTrainers = repository.allTrainers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Feedback Toast State
    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage = _toastMessage.asSharedFlow()

    // QR Check-in Desk State
    private val _checkInResult = MutableStateFlow<CheckInResult?>(null)
    val checkInResult: StateFlow<CheckInResult?> = _checkInResult.asStateFlow()

    // AI Fitness coach loading state
    private val _aiCoachPlan = MutableStateFlow<String?>(null)
    val aiCoachPlan: StateFlow<String?> = _aiCoachPlan.asStateFlow()

    private val _isAiCoachLoading = MutableStateFlow(false)
    val isAiCoachLoading: StateFlow<Boolean> = _isAiCoachLoading.asStateFlow()

    // AI Lead scoring state
    private val _aiLeadScoreAnalysis = MutableStateFlow<String?>(null)
    val aiLeadScoreAnalysis: StateFlow<String?> = _aiLeadScoreAnalysis.asStateFlow()

    private val _isAiLeadScoringLoading = MutableStateFlow(false)
    val isAiLeadScoringLoading: StateFlow<Boolean> = _isAiLeadScoringLoading.asStateFlow()

    init {
        viewModelScope.launch {
            // Seed base configuration info, default products, and metrics on startup
            repository.checkAndPrepopulate()
        }
    }

    // Role switcher
    fun switchRole(role: String) {
        _currentRole.value = role
        showToast("Switched viewpoint to role: $role")
    }

    fun logout() {
        _isLoggedIn.value = false
    }

    fun login(role: String) {
        _currentRole.value = role
        _isLoggedIn.value = true
        showToast("Access Granted: Welcome, FitSphere Premium Session initiated.")
    }

    // Set Branch
    fun selectBranch(branch: String) {
        _currentBranch.value = branch
        showToast("Accessing branch database: $branch")
    }

    fun showToast(msg: String) {
        viewModelScope.launch {
            _toastMessage.emit(msg)
        }
    }

    // CRUD Members with RBAC check
    fun createMember(name: String, email: String, phone: String, plan: String, branch: String, notes: String, ecName: String, ecPhone: String, photoIdx: Int) {
        viewModelScope.launch {
            if (currentRole.value == "Trainer" || currentRole.value == "Member") {
                showToast("Access Denied: Role lacks permissions to register members.")
                return@launch
            }
            val sixMonths = Calendar.getInstance().apply { add(Calendar.MONTH, 6) }.timeInMillis
            val newMember = Member(
                name = name,
                email = email,
                phone = phone,
                membershipType = plan,
                status = "Active",
                expiryDate = sixMonths,
                medicalNotes = notes,
                emergencyContactName = ecName,
                emergencyContactPhone = ecPhone,
                profilePhotoIndex = photoIdx,
                enrolledBranch = branch
            )
            val memberId = repository.insertMember(newMember)
            
            // Process initial payment record
            val amount = when (plan) {
                "Elite Performance" -> 199.99
                "Premium VIP" -> 149.99
                else -> 99.99
            }
            repository.processPayment(memberId, name, amount, plan)
            showToast("Success: Registered premium member '$name' & generated billing pass.")
        }
    }

    fun updateMemberStatus(member: Member, status: String) {
        viewModelScope.launch {
            val updated = member.copy(status = status)
            repository.updateMember(updated)
            showToast("Member status adjusted to: $status")
        }
    }

    fun deleteMember(id: Int) {
        viewModelScope.launch {
            repository.deleteMember(id)
            showToast("Removed member record successfully.")
        }
    }

    // Process scanning
    fun checkInWithQr(qrCode: String) {
        viewModelScope.launch {
            _checkInResult.value = null
            val result = repository.processQrCheckIn(qrCode, currentBranch.value)
            _checkInResult.value = result
            
            when (result) {
                is CheckInResult.Success -> showToast("Check-In Success: Welcome back, ${result.member.name}!")
                is CheckInResult.Denied -> showToast("Check-In Denied: Account block active for ${result.member.name}.")
                is CheckInResult.DoubleCheckIn -> showToast("Warning: Duplicate scan flagged for ${result.member.name}.")
                is CheckInResult.Error -> showToast(result.message)
            }
        }
    }

    fun clearCheckInResult() {
        _checkInResult.value = null
    }

    // Leads & AI Scoring
    fun addLead(name: String, email: String, phone: String, source: String, notes: String) {
        viewModelScope.launch {
            // Score locally first
            val initialScore = "Warm" 
            val lead = Lead(
                name = name,
                email = email,
                phone = phone,
                source = source,
                level = initialScore,
                status = "New",
                notes = notes
            )
            repository.insertLead(lead)
            showToast("Lead captured: $name classified as $initialScore.")
        }
    }

    fun updateLeadStatus(lead: Lead, status: String) {
        viewModelScope.launch {
            val updated = lead.copy(status = status)
            repository.updateLead(updated)
            
            // If signed, convert to member
            if (status == "Signed") {
                val sixMonths = Calendar.getInstance().apply { add(Calendar.MONTH, 6) }.timeInMillis
                val memberName = lead.name
                val memberEmail = lead.email
                val memberPhone = lead.phone
                val newM = Member(
                    name = memberName,
                    email = memberEmail,
                    phone = memberPhone,
                    membershipType = "Standard Core",
                    status = "Active",
                    expiryDate = sixMonths,
                    enrolledBranch = currentBranch.value
                )
                repository.insertMember(newM)
                showToast("Lead converted! Registered standard membership pack for $memberName!")
            } else {
                showToast("Lead pipelines updated: ${lead.name} moved to $status.")
            }
        }
    }

    fun evaluateLeadWithAI(lead: Lead) {
        viewModelScope.launch {
            _isAiLeadScoringLoading.value = true
            _aiLeadScoreAnalysis.value = null
            
            val analysis = repository.getAILeadScoreAnalysis(
                leadName = lead.name,
                inquiryText = lead.notes,
                phoneGiven = lead.phone.isNotEmpty(),
                emailGiven = lead.email.isNotEmpty(),
                referralSource = lead.source
            )
            
            _aiLeadScoreAnalysis.value = analysis
            _isAiLeadScoringLoading.value = false
            
            // Apply scored level to lead
            if (!analysis.startsWith("API Connection Error")) {
                val scoreLevel = when {
                    analysis.contains("Hot", ignoreCase = true) -> "Hot"
                    analysis.contains("Warm", ignoreCase = true) -> "Warm"
                    else -> "Cold"
                }
                repository.updateLead(lead.copy(level = scoreLevel))
                showToast("AI Lead analysis completed: Rated $scoreLevel")
            }
        }
    }

    fun clearAiLeadAnalysis() {
        _aiLeadScoreAnalysis.value = null
    }

    // Payments
    fun enterPaymentReceipt(memberId: Int, memberName: String, amount: Double, planType: String) {
        viewModelScope.launch {
            repository.processPayment(memberId, memberName, amount, planType)
            showToast("Completed payment collection of $$amount on reference ledger.")
        }
    }

    // AI Fitness Coach integration
    fun runAIFitCoach(age: Int, gender: String, height: Int, weight: Int, goal: String, activity: String) {
        viewModelScope.launch {
            _isAiCoachLoading.value = true
            _aiCoachPlan.value = null
            
            val plan = repository.getAIFitnessPlan(
                age = age,
                gender = gender,
                height = height,
                weight = weight,
                goal = goal,
                activityLevel = activity
            )
            _aiCoachPlan.value = plan
            _isAiCoachLoading.value = false
        }
    }

    fun clearCoachPlan() {
        _aiCoachPlan.value = null
    }

    // Mock checks/logs to simulate active dynamic gym activity
    fun runMockSimulationCheckIn() {
        viewModelScope.launch {
            val members = allMembers.value
            if (members.isNotEmpty()) {
                val activeMember = members.random()
                repository.processQrCheckIn(activeMember.qrCodeId, currentBranch.value)
            } else {
                showToast("Data required: Register a member first before scanning.")
            }
        }
    }
}
