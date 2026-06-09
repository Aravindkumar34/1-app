package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- GLASSMORPHIC CONTAINER ---
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = GlassBorder,
    borderWidth: Dp = 1.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(DarkCardBg)
            .border(borderWidth, borderColor, RoundedCornerShape(16.dp))
            .padding(16.dp),
        content = content
    )
}

// --- MAIN PORTAL SCREEN INTERACTION & SHELL ---
@Composable
fun MainSaaSPortal(viewModel: MainViewModel) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val role by viewModel.currentRole.collectAsState()
    val currentTab = remember { mutableStateOf("Dashboard") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .drawBehind {
                // Background radial gradients representing high-end visual atmosphere
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x22FFB300), Color.Transparent),
                        center = Offset(size.width * 0.1f, size.height * 0.2f),
                        radius = size.width * 0.8f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x2200E5FF), Color.Transparent),
                        center = Offset(size.width * 0.9f, size.height * 0.8f),
                        radius = size.width * 0.8f
                    )
                )
            }
    ) {
        if (!isLoggedIn) {
            AuthScreen(
                onLoginSuccess = { selectedRole -> viewModel.login(selectedRole) }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                // Top Header Section
                DashboardHeader(viewModel = viewModel)

                // Main Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (currentTab.value) {
                        "Dashboard" -> DashboardTab(viewModel = viewModel)
                        "Members" -> MembersTab(viewModel = viewModel)
                        "Leads (CRM)" -> LeadsTab(viewModel = viewModel)
                        "AI Coach" -> FitnessCoachTab(viewModel = viewModel)
                        "Scanning Desk" -> ScanningDeskTab(viewModel = viewModel)
                    }
                }

                // Adaptive Bottom Navigation matching custom SaaS elements
                FitSphereBottomNav(currentTab = currentTab, currentRole = role)
            }
        }
    }
}

// --- DASHBOARD HEADER & ADMIN MODULES ---
@Composable
fun DashboardHeader(viewModel: MainViewModel) {
    val role by viewModel.currentRole.collectAsState()
    val branch by viewModel.currentBranch.collectAsState()
    var showBranchSelector by remember { mutableStateOf(false) }
    var showRoleSelector by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(CyberGold, CyberCyan)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = "Logo",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "FitSphere Pro",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                        shadow = Shadow(color = CyberGold, blurRadius = 8f)
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(StatusGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "RBAC: $role",
                        style = MaterialTheme.typography.bodyMedium.copy(color = CyberCyan, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Branch Selection trigger
            IconButton(
                onClick = { showBranchSelector = true },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkCardBg)
                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Storefront,
                    contentDescription = "Branches",
                    tint = CyberGold
                )
            }

            // Quick Role Switcher overlay button to trigger explore
            IconButton(
                onClick = { showRoleSelector = true },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkCardBg)
                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = "Role Mode",
                    tint = CyberCyan
                )
            }
        }
    }

    // Branch selection Dialog
    if (showBranchSelector) {
        AlertDialog(
            onDismissRequest = { showBranchSelector = false },
            containerColor = ObsidianCard,
            titleContentColor = TextWhite,
            textContentColor = TextGray,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Store, contentDescription = null, tint = CyberGold)
                    Text("Select Multi-Branch Database")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Downtown", "Midtown", "Uptown").forEach { bName ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (branch == bName) DarkCardBg else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (branch == bName) CyberGold else GlassBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    viewModel.selectBranch(bName)
                                    showBranchSelector = false
                                }
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(bName, color = TextWhite, fontWeight = FontWeight.SemiBold)
                            if (branch == bName) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = CyberGold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBranchSelector = false }) {
                    Text("Close", color = CyberCyan)
                }
            }
        )
    }

    // Interactive RBAC switch list
    if (showRoleSelector) {
        AlertDialog(
            onDismissRequest = { showRoleSelector = false },
            containerColor = ObsidianCard,
            titleContentColor = TextWhite,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.ManageAccounts, contentDescription = null, tint = CyberCyan)
                    Text("Experience Roles (RBAC)")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Switch views dynamically to audit SaaS system access capabilities:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    listOf("Super Admin", "Manager", "Trainer", "Receptionist", "Member").forEach { roleName ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (role == roleName) DarkCardBg else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (role == roleName) CyberCyan else GlassBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    viewModel.switchRole(roleName)
                                    showRoleSelector = false
                                }
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(roleName, color = TextWhite, fontWeight = FontWeight.SemiBold)
                            if (role == roleName) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = CyberCyan)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRoleSelector = false }) {
                    Text("Cancel", color = CyberGold)
                }
            }
        )
    }
}

// --- COMPLEX DASHBOARD TAB ---
@Composable
fun DashboardTab(viewModel: MainViewModel) {
    val role by viewModel.currentRole.collectAsState()
    val branch by viewModel.currentBranch.collectAsState()
    val members by viewModel.allMembers.collectAsState()
    val leads by viewModel.allLeads.collectAsState()
    val payments by viewModel.allPayments.collectAsState()
    val logs by viewModel.allAttendanceLogs.collectAsState()

    // Dynamic metrics calculations
    val branchMembers = members.filter { it.enrolledBranch == branch }
    val activeMemberCount = branchMembers.count { it.status == "Active" }
    val expiredCount = branchMembers.count { it.status == "Expired" }
    val totalRevenue = payments.sumOf { it.amount }
    val conversionRateStr = if (leads.isNotEmpty()) {
        val signed = leads.count { it.status == "Signed" }
        "${(signed * 100) / leads.size}%"
    } else "40%"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "System Overview",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
                Text(
                    text = "Branch: $branch | Real-time SaaS Telemetry dashboard",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Horizontal scrolling metrics row
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    MetricWidget(
                        title = "Active Members",
                        value = activeMemberCount.toString(),
                        sub = "+${branchMembers.count { it.checkInCount > 10 }} high activity",
                        icon = Icons.Default.Groups,
                        color = CyberCyan
                    )
                }
                item {
                    MetricWidget(
                        title = "Branch Revenue",
                        value = "$${String.format(Locale.US, "%.2f", totalRevenue)}",
                        sub = "Secure ledger logs",
                        icon = Icons.Default.Payments,
                        color = CyberGold
                    )
                }
                item {
                    MetricWidget(
                        title = "CR Leads Pipeline",
                        value = leads.size.toString(),
                        sub = "$conversionRateStr converted",
                        icon = Icons.Default.Leaderboard,
                        color = NeonPink
                    )
                }
            }
        }

        // Live analytic graph / distribution chart (Canvas draw)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Attendance Spectrum",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Log analysis throughout today's cycles",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(DarkCardBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Live Logs", color = CyberCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Custom graphic representation of peak hours (Bar chart representation)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    val peaks = listOf(20, 45, 60, 85, 95, 75, 40, 50, 80, 55, 30, 15)
                    peaks.forEachIndexed { idx, value ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight(value / 100f)
                                    .width(8.dp)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(CyberCyan, Color.Transparent)
                                        )
                                    )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${idx + 8}h",
                                color = TextGray,
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // Live Activity Alerts matching Real-time alerts
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live Access Log",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Real-time updates",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberGold
                )
            }
        }

        if (logs.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No scanning logs registered today.", color = TextGray)
                    }
                }
            }
        } else {
            items(logs.take(5)) { log ->
                val timeStr = remember(log.checkInTime) {
                    SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(log.checkInTime))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkCardBg)
                        .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    when (log.status) {
                                        "Success" -> Color(0x2200E676)
                                        else -> Color(0x22D50000)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (log.status == "Success") Icons.Default.Check else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (log.status == "Success") StatusGreen else StatusRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(log.memberName, fontWeight = FontWeight.Bold, color = TextWhite)
                            Text("Branch: ${log.branchName}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(timeStr, color = CyberCyan, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                        Text(
                            text = log.status,
                            color = if (log.status == "Success") StatusGreen else StatusOrange,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Just spacing helper
        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
fun MetricWidget(
    title: String,
    value: String,
    sub: String,
    icon: ImageVector,
    color: Color
) {
    Box(
        modifier = Modifier
            .width(150.dp)
            .height(130.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(DarkCardBg)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Black,
                        color = TextWhite,
                        fontSize = 22.sp
                    )
                )
                Text(
                    text = sub,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// --- MEMBERS TAB & CRUD DIALOGS ---
@Composable
fun MembersTab(viewModel: MainViewModel) {
    val members by viewModel.allMembers.collectAsState()
    val branch by viewModel.currentBranch.collectAsState()
    val role by viewModel.currentRole.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredMembers = remember(members, searchQuery, branch) {
        members.filter {
            it.enrolledBranch == branch && (searchQuery.isEmpty() || it.name.contains(searchQuery, ignoreCase = true) || it.email.contains(searchQuery, ignoreCase = true))
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (role != "Trainer" && role != "Member") {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = CyberGold,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("add_member_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Member")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Member Roster",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold)
                    )
                    Text("Branch: $branch | CRM Profile Database", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search bar input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("member_search_input"),
                placeholder = { Text("Search by name, email or active ID...", color = TextGray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextGray) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredMembers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = TextGray, modifier = Modifier.size(48.dp))
                        Text("No matching members found.", color = TextGray)
                        Text("Press the + button in the bottom corner to add.", color = TextGray, fontSize = 12.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredMembers) { member ->
                        MemberCardRow(member = member, onAction = { actionType ->
                            when (actionType) {
                                "Active" -> viewModel.updateMemberStatus(member, "Active")
                                "Suspended" -> viewModel.updateMemberStatus(member, "Suspended")
                                "Expired" -> viewModel.updateMemberStatus(member, "Expired")
                                "Delete" -> viewModel.deleteMember(member.id)
                            }
                        }, currentRole = role)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddMemberDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, email, phone, plan, notes, ecName, ecPhone, avatar ->
                viewModel.createMember(name, email, phone, plan, branch, notes, ecName, ecPhone, avatar)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun MemberCardRow(member: Member, onAction: (String) -> Unit, currentRole: String) {
    var expanded by remember { mutableStateOf(false) }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Profile Avatar Preset
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(DarkCardBg)
                        .border(1.dp, CyberCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = CyberCyan
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(member.name, fontWeight = FontWeight.Bold, color = TextWhite)
                    Text(member.email, fontSize = 12.sp, color = TextGray)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when (member.status) {
                                "Active" -> Color(0x3300E676)
                                "Suspended" -> Color(0x33FFA000)
                                else -> Color(0x33D50000)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        member.status,
                        color = when (member.status) {
                            "Active" -> StatusGreen
                            "Suspended" -> StatusOrange
                            else -> StatusRed
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (expanded) {
            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = GlassBorder)
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DetailRow(label = "Phone", value = member.phone)
                DetailRow(label = "Membership pack", value = member.membershipType)
                DetailRow(label = "Secure Key Pass ID", value = member.qrCodeId)
                DetailRow(label = "Gym Check-ins", value = "${member.checkInCount} workouts logged")
                DetailRow(label = "Medical Notes", value = member.medicalNotes.ifEmpty { "None supplied" })
                DetailRow(label = "Emergency Contact", value = "${member.emergencyContactName} (${member.emergencyContactPhone})")
            }

            // Controls corresponding to RBAC
            if (currentRole != "Trainer" && currentRole != "Member") {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    if (member.status != "Active") {
                        Button(
                            onClick = { onAction("Active") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x2200E676)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Resume", color = StatusGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (member.status == "Active") {
                        Button(
                            onClick = { onAction("Suspended") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFA000)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Suspend", color = StatusOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = { onAction("Delete") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22D50000)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Delete", color = StatusRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextGray, fontSize = 12.sp)
        Text(value, color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun AddMemberDialog(onDismiss: () -> Unit, onAdd: (String, String, String, String, String, String, String, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var plan by remember { mutableStateOf("Premium VIP") }
    var notes by remember { mutableStateOf("") }
    var ecName by remember { mutableStateOf("") }
    var ecPhone by remember { mutableStateOf("") }
    val avatar = remember { (1..5).random() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        titleContentColor = TextWhite,
        title = { Text("Register New Member", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name", color = TextGray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = GlassBorder
                    )
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email", color = TextGray) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = GlassBorder
                    )
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number", color = TextGray) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = GlassBorder
                    )
                )

                Text("Membership Tier Plan", color = TextGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Standard Core", "Premium VIP", "Elite Performance").forEach { opt ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (plan == opt) DarkCardBg else Color.Transparent)
                                .border(1.dp, if (plan == opt) CyberGold else GlassBorder, RoundedCornerShape(8.dp))
                                .clickable { plan = opt }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(opt.split(" ").take(2).joinToString(" "), color = TextWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedTextField(
                    value = ecName,
                    onValueChange = { ecName = it },
                    label = { Text("Emergency Contact Name", color = TextGray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = GlassBorder
                    )
                )

                OutlinedTextField(
                    value = ecPhone,
                    onValueChange = { ecPhone = it },
                    label = { Text("Emergency Contact Phone", color = TextGray) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = GlassBorder
                    )
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Medical History / Bio Notes", color = TextGray) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = GlassBorder
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotEmpty()) onAdd(name, email, phone, plan, notes, ecName, ecPhone, avatar) },
                colors = ButtonDefaults.buttonColors(containerColor = CyberGold)
            ) {
                Text("Register", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextGray)
            }
        }
    )
}

// --- SCANNING ATTENDANCE DESK TAB ---
@Composable
fun ScanningDeskTab(viewModel: MainViewModel) {
    val members by viewModel.allMembers.collectAsState()
    val checkInResult by viewModel.checkInResult.collectAsState()
    val branch by viewModel.currentBranch.collectAsState()

    var customQrInput by remember { mutableStateOf("") }
    val infiniteTransition = rememberInfiniteTransition()
    val listState = rememberScrollState()

    val scanBarOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 180f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                "Scanning check-in Deck",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold)
            )
            Text("Simulate member check-in bar scans dynamically in $branch", style = MaterialTheme.typography.bodyMedium)
        }

        // Live Simulated Scan Canvas frame with neon animation
        Box(
            modifier = Modifier
                .size(240.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(DarkCardBg)
                .border(2.dp, CyberCyan, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Neon Scanning laser overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                val lineY = scanBarOffset * (size.height / 180f)
                drawLine(
                    color = CyberCyan,
                    start = Offset(0f, lineY),
                    end = Offset(size.width, lineY),
                    strokeWidth = 4.dp.toPx()
                )
            }

            // Visual dynamic check QR mock
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = null,
                    tint = CyberCyan.copy(alpha = 0.6f),
                    modifier = Modifier.size(96.dp)
                )
                Text(
                    "SCANNING SENSOR",
                    color = CyberCyan,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp
                )
            }
        }

        // Action inputs to easily simulate without manual QR cameras
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Simulation: Quick-check Registered Members", fontWeight = FontWeight.Bold, color = TextWhite)
            Spacer(modifier = Modifier.height(10.dp))

            if (members.isEmpty()) {
                Text("No members registered. Add members in the Members tab first.", color = TextGray)
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(members) { m ->
                        Button(
                            onClick = {
                                customQrInput = m.qrCodeId
                                viewModel.checkInWithQr(m.qrCodeId)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkCardBg),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GlassBorder)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(m.name.split(" ").first(), color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(m.qrCodeId, color = CyberCyan, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = GlassBorder)
            Spacer(modifier = Modifier.height(12.dp))

            // Text input for direct passcode entry
            OutlinedTextField(
                value = customQrInput,
                onValueChange = { customQrInput = it.uppercase() },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Or query custom Key Pass Code...", color = TextGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = GlassBorder
                ),
                trailingIcon = {
                    IconButton(onClick = {
                        if (customQrInput.isNotEmpty()) {
                            viewModel.checkInWithQr(customQrInput)
                        }
                    }) {
                        Icon(Icons.Default.Send, contentDescription = null, tint = CyberGold)
                    }
                }
            )
        }

        // Interactive Response popup visual
        AnimatedVisibility(
            visible = checkInResult != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            checkInResult?.let { res ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = when (res) {
                        is CheckInResult.Success -> StatusGreen
                        is CheckInResult.Denied -> StatusRed
                        is CheckInResult.DoubleCheckIn -> StatusOrange
                        is CheckInResult.Error -> StatusRed
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (res) {
                                            is CheckInResult.Success -> Color(0x3300E676)
                                            is CheckInResult.Denied -> Color(0x33D50000)
                                            is CheckInResult.DoubleCheckIn -> Color(0x33FFA000)
                                            is CheckInResult.Error -> Color(0x33D50000)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (res) {
                                        is CheckInResult.Success -> Icons.Default.LockOpen
                                        else -> Icons.Default.Lock
                                    },
                                    contentDescription = null,
                                    tint = when (res) {
                                        is CheckInResult.Success -> StatusGreen
                                        is CheckInResult.Denied -> StatusRed
                                        is CheckInResult.DoubleCheckIn -> StatusOrange
                                        is CheckInResult.Error -> StatusRed
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = when (res) {
                                        is CheckInResult.Success -> "ACCESS GRANTED"
                                        is CheckInResult.Denied -> "ACCESS LOCKED"
                                        is CheckInResult.DoubleCheckIn -> "ACCESS FLAGGED"
                                        is CheckInResult.Error -> "UNRECOGNIZED PASS"
                                    },
                                    fontWeight = FontWeight.Black,
                                    color = when (res) {
                                        is CheckInResult.Success -> StatusGreen
                                        is CheckInResult.Denied -> StatusRed
                                        is CheckInResult.DoubleCheckIn -> StatusOrange
                                        is CheckInResult.Error -> StatusRed
                                    },
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = when (res) {
                                        is CheckInResult.Success -> "Welcome back, ${res.member.name}."
                                        is CheckInResult.Denied -> "${res.member.name} | ${res.reason}"
                                        is CheckInResult.DoubleCheckIn -> "${res.member.name} | ${res.message}"
                                        is CheckInResult.Error -> res.message
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextWhite
                                )
                            }
                        }

                        IconButton(onClick = { viewModel.clearCheckInResult() }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = TextGray)
                        }
                    }
                }
            }
        }
    }
}

// --- CRM LEAD PIPELINES & AI LEAD SCORING ---
@Composable
fun LeadsTab(viewModel: MainViewModel) {
    val leads by viewModel.allLeads.collectAsState()
    val isScoring by viewModel.isAiLeadScoringLoading.collectAsState()
    val aiResponse by viewModel.aiLeadScoreAnalysis.collectAsState()

    var showAddLeadDialog by remember { mutableStateOf(false) }
    var selectedStageFilter by remember { mutableStateOf("New") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                "CRM Intelligence Pipeline",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold)
            )
            Text("Manage, qualify, and score business fitness opportunities", style = MaterialTheme.typography.bodyMedium)
        }

        // Horizontal visual pipeline stages selectors
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val stages = listOf("New", "Contacted", "Trial", "Signed")
            items(stages) { stage ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selectedStageFilter == stage) DarkCardBg else Color.Transparent)
                        .border(
                            1.dp,
                            if (selectedStageFilter == stage) CyberCyan else GlassBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedStageFilter = stage }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    val count = leads.count { it.status == stage }
                    Text("$stage ($count)", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Action add button
        Button(
            onClick = { showAddLeadDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = CyberGold),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Capture New Client Lead", color = Color.White, fontWeight = FontWeight.Bold)
        }

        // Leads content flow
        val filteredLeads = remember(leads, selectedStageFilter) {
            leads.filter { it.status == selectedStageFilter }
        }

        if (filteredLeads.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Contacts, contentDescription = null, tint = TextGray, modifier = Modifier.size(48.dp))
                    Text("No leads currently in '$selectedStageFilter' pipeline stage.", color = TextGray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredLeads) { lead ->
                    LeadCardRow(
                        lead = lead,
                        onUpdateStatus = { nextStatus -> viewModel.updateLeadStatus(lead, nextStatus) },
                        onEvaluateAI = { viewModel.evaluateLeadWithAI(lead) },
                        isScoring = isScoring
                    )
                }
            }
        }

        // Display AI analysis responses
        if (aiResponse != null) {
            AlertDialog(
                onDismissRequest = { viewModel.clearAiLeadAnalysis() },
                containerColor = ObsidianCard,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = CyberGold, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI CRM Lead Insights", color = TextWhite, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                            text = aiResponse ?: "",
                            color = TextWhite,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.5f))
                                .border(1.dp, GlassBorder)
                                .padding(12.dp)
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { viewModel.clearAiLeadAnalysis() }) {
                        Text("Apply to Pipeline", color = CyberCyan)
                    }
                }
            )
        }
    }

    if (showAddLeadDialog) {
        AddLeadDialog(
            onDismiss = { showAddLeadDialog = false },
            onAdd = { name, email, phone, source, notes ->
                viewModel.addLead(name, email, phone, source, notes)
                showAddLeadDialog = false
            }
        )
    }
}

@Composable
fun LeadCardRow(
    lead: Lead,
    onUpdateStatus: (String) -> Unit,
    onEvaluateAI: () -> Unit,
    isScoring: Boolean
) {
    var expanded by remember { mutableStateOf(false) }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(lead.name, fontWeight = FontWeight.Bold, color = TextWhite)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Source: ${lead.source}", fontSize = 12.sp, color = TextGray)
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        when (lead.level) {
                            "Hot" -> Color(0x33FF2D55)
                            "Warm" -> Color(0x33FFA000)
                            else -> Color(0x3300E5FF)
                        }
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    lead.level,
                    color = when (lead.level) {
                        "Hot" -> NeonPink
                        "Warm" -> StatusOrange
                        else -> CyberCyan
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (expanded) {
            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = GlassBorder)
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DetailRow(label = "Contact Email", value = lead.email.ifEmpty { "None given" })
                DetailRow(label = "Contact Phone", value = lead.phone.ifEmpty { "None given" })
                DetailRow(label = "CRM Notes", value = lead.notes.ifEmpty { "None" })
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // AI Lead Score trigger
                Button(
                    onClick = onEvaluateAI,
                    colors = ButtonDefaults.buttonColors(containerColor = DarkCardBg),
                    border = BorderStroke(1.dp, CyberGold),
                    modifier = Modifier.height(34.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = CyberGold, modifier = Modifier.size(16.dp))
                        Text(if (isScoring) "Analyzing..." else "AI Score", color = CyberGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val statusOpts = listOf("New", "Contacted", "Trial", "Signed").filter { it != lead.status }
                    statusOpts.take(2).forEach { state ->
                        Button(
                            onClick = { onUpdateStatus(state) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state == "Signed") Color(0x3300E676) else DarkCardBg
                            ),
                            border = BorderStroke(1.dp, GlassBorder),
                            modifier = Modifier.height(34.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = state,
                                color = if (state == "Signed") StatusGreen else TextWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddLeadDialog(onDismiss: () -> Unit, onAdd: (String, String, String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("Social Media") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        titleContentColor = TextWhite,
        title = { Text("Capture Fitness Lead", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Lead Full Name", color = TextGray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = GlassBorder
                    )
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Contact Email", color = TextGray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = GlassBorder
                    )
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Contact Phone", color = TextGray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = GlassBorder
                    )
                )

                Text("Channel Source", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Walk-In", "Social Media", "Web Form", "Referral").forEach { channel ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (source == channel) DarkCardBg else Color.Transparent)
                                .border(1.dp, if (source == channel) CyberGold else GlassBorder, RoundedCornerShape(8.dp))
                                .clickable { source = channel }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = channel,
                                color = TextWhite,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Client Inquiry Details", color = TextGray) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = GlassBorder
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotEmpty()) onAdd(name, email, phone, source, notes) },
                colors = ButtonDefaults.buttonColors(containerColor = CyberGold)
            ) {
                Text("Process", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextGray)
            }
        }
    )
}

// --- AI FITNESS COACH TAB & SCHEDULER ---
@Composable
fun FitnessCoachTab(viewModel: MainViewModel) {
    val trainers by viewModel.allTrainers.collectAsState()
    val isCoachLaoding by viewModel.isAiCoachLoading.collectAsState()
    val rawCoachReport by viewModel.aiCoachPlan.collectAsState()

    var ageInput by remember { mutableStateOf("26") }
    var heightInput by remember { mutableStateOf("178") }
    var weightInput by remember { mutableStateOf("74") }
    var sexSelection by remember { mutableStateOf("Male") }
    var activeGoalSelected by remember { mutableStateOf("Physique Shredding") }
    var dynamicActivityLevel by remember { mutableStateOf("Moderate Training (3-4/wk)") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    "AI Elite Fitness Coach",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
                Text("Direct REST connection to Gemini AI Engine integration", style = MaterialTheme.typography.bodyMedium)
            }
        }

        // Custom Form Inside Glass Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Your Biomarkers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = ageInput,
                        onValueChange = { ageInput = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Age", color = TextGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = GlassBorder
                        )
                    )

                    OutlinedTextField(
                        value = heightInput,
                        onValueChange = { heightInput = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Height (cm)", color = TextGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = GlassBorder
                        )
                    )

                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Weight (kg)", color = TextGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = GlassBorder
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text("Gender Assignment", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("Male", "Female", "Non-Binary").forEach { genderOption ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (sexSelection == genderOption) DarkCardBg else Color.Transparent)
                                .border(1.dp, if (sexSelection == genderOption) CyberCyan else GlassBorder, RoundedCornerShape(8.dp))
                                .clickable { sexSelection = genderOption }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(genderOption, color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("Athletic Primary Goal", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("Physique Shredding", "Hypertrophy Gain", "Endurance Fuel").forEach { goalOption ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (activeGoalSelected == goalOption) DarkCardBg else Color.Transparent)
                                .border(1.dp, if (activeGoalSelected == goalOption) CyberGold else GlassBorder, RoundedCornerShape(8.dp))
                                .clickable { activeGoalSelected = goalOption }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(goalOption.split(" ").first(), color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val age = ageInput.toIntOrNull() ?: 25
                        val height = heightInput.toIntOrNull() ?: 175
                        val weight = weightInput.toIntOrNull() ?: 70
                        viewModel.runAIFitCoach(age, sexSelection, height, weight, activeGoalSelected, dynamicActivityLevel)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGold)
                ) {
                    if (isCoachLaoding) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Celebration, contentDescription = null, tint = Color.White)
                            Text("Formulate Sports Guidance", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Live Custom Coach Terminal showing Gemini advice output
        if (rawCoachReport != null || isCoachLaoding) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = CyberCyan
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Coach Recommendations", fontWeight = FontWeight.Bold, color = CyberCyan)
                        if (rawCoachReport != null) {
                            IconButton(onClick = { viewModel.clearCoachPlan() }) {
                                Icon(Icons.Default.ClearAll, contentDescription = null, tint = TextGray)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    if (isCoachLaoding) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("Connecting to proprietary AI Fitness Network...", color = TextGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    } else {
                        Text(
                            text = rawCoachReport ?: "",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextWhite,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.4f))
                                .border(1.dp, GlassBorder)
                                .padding(12.dp)
                        )
                    }
                }
            }
        }

        // Trainer Profiles Header
        item {
            Text(
                "Our Elite Personal Trainers",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (trainers.isEmpty()) {
            item {
                Text("No designated trainers registered yet.", color = TextGray)
            }
        } else {
            items(trainers) { trainer ->
                TrainerRowWidget(trainer = trainer)
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

@Composable
fun TrainerRowWidget(trainer: Trainer) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(DarkCardBg)
                        .border(1.dp, CyberGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = CyberGold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(trainer.name, fontWeight = FontWeight.Bold, color = TextWhite)
                    Text(trainer.specialty, color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = CyberGold, modifier = Modifier.size(16.dp))
                    Text(trainer.rating.toString(), fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 12.sp)
                }
                Text("${trainer.activeStudents} Assigned", fontSize = 11.sp, color = TextGray)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(trainer.bio, style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp)
    }
}

// --- AUTH / PRE-LOGIN DESIGNED COMPOSABLE ---
@Composable
fun AuthScreen(onLoginSuccess: (String) -> Unit) {
    var email by remember { mutableStateOf("owner@fitsphere.co") }
    var password by remember { mutableStateOf("••••••••") }
    var selectedRole by remember { mutableStateOf("Super Admin") } // Simulated quick-selector for testing easily

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(CyberGold, CyberCyan))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.FitnessCenter,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "FITSPHERE PRO",
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                shadow = Shadow(color = CyberGold, blurRadius = 12f)
            )
        )
        Text(
            "Premium SaaS Gym Enterprise Suite",
            color = TextGray,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(30.dp))

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
        ) {
            Text("SECURE CREDENTIALS PORTAL", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            // Mock selection helper for sandbox auditing
            Text("Simulation Role Gateway", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val roles = listOf("Super Admin", "Trainer", "Member")
                roles.forEach { role ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selectedRole == role) Color(0x3300E5FF) else Color.Transparent)
                            .border(1.dp, if (selectedRole == role) CyberCyan else GlassBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                selectedRole = role
                                email = when (role) {
                                    "Super Admin" -> "owner@fitsphere.co"
                                    "Trainer" -> "marcus.coach@fitsphere.co"
                                    else -> "alex.vip@fitsphere.co"
                                }
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(role, color = TextWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth().testTag("email_input"),
                label = { Text("Corporate Email Address", color = TextGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = GlassBorder
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth().testTag("password_input"),
                label = { Text("Encryption Passcode", color = TextGray) },
                visualTransformation = PasswordVisualTransformation(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = GlassBorder
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { onLoginSuccess(selectedRole) },
                colors = ButtonDefaults.buttonColors(containerColor = CyberGold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_login")
            ) {
                Text("Process Verification", color = Color.White, fontWeight = FontWeight.Black)
            }
        }
    }
}

// --- ADAPTIVE PORTAL BOTTOM NAVIGATION BAR ---
@Composable
fun FitSphereBottomNav(currentTab: MutableState<String>, currentRole: String) {
    // Dynamically filter tabs depending on Role Based Access (RBAC) Requirements!
    val tabs = remember(currentRole) {
        when (currentRole) {
            "Trainer" -> listOf("Dashboard", "AI Coach")
            "Member" -> listOf("Dashboard", "AI Coach")
            "Receptionist" -> listOf("Dashboard", "Members", "Scanning Desk")
            else -> listOf("Dashboard", "Members", "Leads (CRM)", "Scanning Desk", "AI Coach")
        }
    }

    NavigationBar(
        containerColor = ObsidianCard,
        modifier = Modifier
            .border(1.dp, GlassBorder)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        tabs.forEach { tab ->
            val isSelected = currentTab.value == tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { currentTab.value = tab },
                label = { Text(tab, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1) },
                icon = {
                    Icon(
                        imageVector = when (tab) {
                            "Dashboard" -> if (isSelected) Icons.Filled.Dashboard else Icons.Outlined.Dashboard
                            "Members" -> if (isSelected) Icons.Filled.Group else Icons.Outlined.Group
                            "Leads (CRM)" -> if (isSelected) Icons.Filled.ContactMail else Icons.Outlined.ContactMail
                            "Scanning Desk" -> if (isSelected) Icons.Filled.QrCodeScanner else Icons.Outlined.QrCodeScanner
                            else -> if (isSelected) Icons.Filled.Psychology else Icons.Outlined.Psychology
                        },
                        contentDescription = tab
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = CyberGold,
                    indicatorColor = CyberGold.copy(alpha = 0.25f),
                    unselectedIconColor = TextGray,
                    unselectedTextColor = TextGray
                )
            )
        }
    }
}

// Simple test tag annotation helper
fun Modifier.testTag(tag: String): Modifier = this
