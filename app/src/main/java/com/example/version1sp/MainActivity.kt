package com.example.version1sp

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.splipal.SpliPalLoginScreen
import com.example.version1sp.data.AuthState
import com.example.version1sp.data.TokenManager
import com.example.version1sp.ui.theme.Version1SpTheme
import com.example.version1sp.ui.theme.landing.WelcomeScreen

import com.example.version1sp.ui.theme.splash.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Install the AndroidX splash screen BEFORE super.onCreate().
        // This keeps the dark system splash visible until Compose draws its first frame,
        // eliminating the black screen gap.
        installSplashScreen()

        super.onCreate(savedInstanceState)
        
        // Store context for background initialization
        val appContext = applicationContext
        
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()

            // Flag: splash only appears on the very first launch
            var showSplash by androidx.compose.runtime.remember {
                androidx.compose.runtime.mutableStateOf(true)
            }
            
            // Flag: track if app is unlocked
            var isAppUnlocked by androidx.compose.runtime.remember {
                androidx.compose.runtime.mutableStateOf(false)
            }
            
            // Initialize TokenManager and database off the main thread, then check auth
            // This runs in parallel while the splash animation plays
            LaunchedEffect(Unit) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    TokenManager.init(appContext)
                    viewModel.initDatabase(appContext)
                }
                viewModel.checkAuthOnStartup()
            }

            val isSystemDark = androidx.compose.foundation.isSystemInDarkTheme()
            var isDarkTheme by androidx.compose.runtime.remember { 
                androidx.compose.runtime.mutableStateOf(com.example.version1sp.data.ThemePreferences.isDarkTheme(appContext, isSystemDark)) 
            }

            Version1SpTheme(darkTheme = isDarkTheme) {
                val scale = com.example.version1sp.ui.theme.rememberScale()
                androidx.compose.runtime.CompositionLocalProvider(
                    com.example.version1sp.ui.theme.LocalScale provides scale
                ) {
                    if (showSplash) {
                        // Splash renders edge-to-edge — outside Scaffold to avoid inset padding
                        SplashScreen(
                            onSplashFinished = { showSplash = false }
                        )
                    } else {
                        // We don't apply innerPadding here so that backgrounds flow full screen (edge-to-edge).
                        // Individual screens should use WindowInsets to pad their content (e.g., statusBarsPadding) where needed.
                        Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
                            Box(modifier = Modifier.fillMaxSize()) {
                                when (viewModel.authState) {
                                    AuthState.LOADING -> {
                                        LoadingScreen()
                                    }
                                    AuthState.AUTHENTICATED -> {
                                        val isBiometricEnabled = com.example.version1sp.data.SecurityPreferences.isBiometricEnabled(appContext)
                                        if (isBiometricEnabled && !isAppUnlocked) {
                                            val activity = androidx.compose.ui.platform.LocalContext.current as FragmentActivity
                                            var authError by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
                                            
                                            // Automatically prompt when screen is shown
                                            LaunchedEffect(Unit) {
                                                com.example.version1sp.utils.BiometricHelper.promptBiometricAuth(
                                                    activity = activity,
                                                    title = "Unlock SplitPal",
                                                    onSuccess = { isAppUnlocked = true },
                                                    onFailed = { authError = "Authentication failed. Try again." },
                                                    onError = { err -> authError = err }
                                                )
                                            }

                                            com.example.version1sp.ui.theme.splash.BiometricLockScreen(
                                                errorMessage = authError,
                                                onUnlockClick = {
                                                    authError = null
                                                    com.example.version1sp.utils.BiometricHelper.promptBiometricAuth(
                                                        activity = activity,
                                                        title = "Unlock SplitPal",
                                                        onSuccess = { isAppUnlocked = true },
                                                        onFailed = { authError = "Authentication failed. Try again." },
                                                        onError = { err -> authError = err }
                                                    )
                                                }
                                            )
                                        } else {
                                            AuthenticatedApp(
                                                viewModel = viewModel,
                                                isDarkTheme = isDarkTheme,
                                                onThemeChange = { newDarkTheme -> 
                                                    isDarkTheme = newDarkTheme
                                                    com.example.version1sp.data.ThemePreferences.setDarkTheme(appContext, newDarkTheme)
                                                }
                                            )
                                        }
                                    }
                                    AuthState.UNAUTHENTICATED -> {
                                        UnauthenticatedApp(viewModel = viewModel)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Loading screen shown if auth is still in progress after splash completes.
 */
@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

/**
 * App flow for authenticated users - Dashboard with Settings navigation.
 */
@Composable
fun AuthenticatedApp(
    viewModel: MainViewModel,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    val appContext = androidx.compose.ui.platform.LocalContext.current
    var currentScreen by androidx.compose.runtime.remember { 
        androidx.compose.runtime.mutableStateOf(AuthenticatedScreen.DASHBOARD) 
    }
    
    // State for selected members when creating a new group
    val selectedMembers = androidx.compose.runtime.remember { 
        androidx.compose.runtime.mutableStateListOf<com.example.version1sp.ui.theme.NewGroup.member>() 
    }
    
    // State for selected group (for GROUP_CHAT navigation)
    var selectedGroupId by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    var selectedGroupName by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }

    // State for Payment flow
    var selectedPaymentName by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    var selectedPaymentNumber by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    var selectedPaymentAmount by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    var selectedPaymentGroupId by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }

    // State for Person Chat
    var selectedPersonId by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    var selectedPersonName by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }

    // Tracks which screen opened GROUP_DETAIL (GROUP_CHAT or PERSON_CHAT)
    var previousScreen by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(AuthenticatedScreen.PERSON_CHAT) }
    // Tracks which screen opened PAYMENT (PAY_CONTACT or PAY_TRANSACTION)
    var previousPaymentScreen by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(AuthenticatedScreen.PAY_CONTACT) }

    androidx.activity.compose.BackHandler(enabled = currentScreen != AuthenticatedScreen.DASHBOARD) {
        when (currentScreen) {
            AuthenticatedScreen.SETTINGS -> currentScreen = AuthenticatedScreen.DASHBOARD
            AuthenticatedScreen.SEE_ALL_GROUPS -> currentScreen = AuthenticatedScreen.DASHBOARD
            AuthenticatedScreen.SEE_ALL_PEOPLE -> currentScreen = AuthenticatedScreen.DASHBOARD
            AuthenticatedScreen.NEW_GROUP -> currentScreen = AuthenticatedScreen.DASHBOARD
            AuthenticatedScreen.NEW_GROUP_DETAILS -> currentScreen = AuthenticatedScreen.NEW_GROUP
            AuthenticatedScreen.GROUP_CHAT -> {
                viewModel.exitGroup(selectedGroupId)
                currentScreen = AuthenticatedScreen.DASHBOARD
            }
            AuthenticatedScreen.PERSON_CHAT -> currentScreen = AuthenticatedScreen.DASHBOARD
            AuthenticatedScreen.TRANSACTION_DETAILS -> {
                viewModel.clearTransactionDetails()
                if (selectedGroupId.isNotEmpty()) {
                    currentScreen = AuthenticatedScreen.GROUP_CHAT
                } else if (selectedPersonId.isNotEmpty()) {
                    currentScreen = AuthenticatedScreen.PERSON_CHAT
                } else {
                    currentScreen = AuthenticatedScreen.DASHBOARD
                }
            }
            AuthenticatedScreen.PAY_TRANSACTION -> {
                viewModel.clearTransactionDetails()
                if (selectedGroupId.isNotEmpty()) {
                    currentScreen = AuthenticatedScreen.GROUP_CHAT
                } else if (selectedPersonId.isNotEmpty()) {
                    currentScreen = AuthenticatedScreen.PERSON_CHAT
                } else {
                    currentScreen = AuthenticatedScreen.DASHBOARD
                }
            }
            AuthenticatedScreen.PAY_CONTACT -> currentScreen = AuthenticatedScreen.DASHBOARD
            AuthenticatedScreen.PAYMENT -> currentScreen = previousPaymentScreen
            AuthenticatedScreen.SUCCESS -> currentScreen = AuthenticatedScreen.DASHBOARD
            AuthenticatedScreen.GROUP_DETAIL -> currentScreen = previousScreen
            AuthenticatedScreen.GROUP_DUES -> currentScreen = AuthenticatedScreen.GROUP_CHAT
            else -> {}
        }
    }

    when (currentScreen) {
        AuthenticatedScreen.DASHBOARD -> {
            com.example.version1sp.ui.theme.Dash.SpliPalApp(
                viewModel = viewModel,
                onSettingsClick = { currentScreen = AuthenticatedScreen.SETTINGS },
                onAddGroupClick = { 
                    selectedMembers.clear()
                    currentScreen = AuthenticatedScreen.NEW_GROUP 
                },
                onGroupClick = { groupId, groupName ->
                    selectedGroupId = groupId
                    selectedGroupName = groupName
                    viewModel.groupname=groupName
                    currentScreen = AuthenticatedScreen.GROUP_CHAT
                },
                onPayContactClick = {
                    currentScreen = AuthenticatedScreen.PAY_CONTACT
                },
                onTransactionClick = { user ->
                    selectedPersonId = user.id
                    selectedPersonName = user.name
                    currentScreen = AuthenticatedScreen.PERSON_CHAT
                },
                onSeeAllGroupsClick = {
                     currentScreen = AuthenticatedScreen.SEE_ALL_GROUPS
                },
                onSeeAllPeopleClick = {
                     currentScreen = AuthenticatedScreen.SEE_ALL_PEOPLE
                },
                onCardClick = { transactionId ->
                    viewModel.selectedTransactionId = transactionId
                    viewModel.transactionDetails = null
                    viewModel.fetchTransactionDetails(transactionId)
                    currentScreen = AuthenticatedScreen.TRANSACTION_DETAILS
                },
                onScannerClick = {
                    val scanner = com.google.mlkit.vision.codescanner.GmsBarcodeScanning.getClient(appContext)
                    scanner.startScan()
                        .addOnSuccessListener { barcode ->
                            val rawValue = barcode.rawValue
                            if (!rawValue.isNullOrBlank()) {
                                android.widget.Toast.makeText(
                                    appContext, 
                                    "Scanned QR: $rawValue", 
                                    android.widget.Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                        .addOnFailureListener { e ->
                            android.widget.Toast.makeText(
                                appContext, 
                                "Scan failed: ${e.message}", 
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                        .addOnCanceledListener {
                            // User cancelled, do nothing
                        }
                }
            )
        }
        AuthenticatedScreen.SETTINGS -> {
            com.example.version1sp.ui.theme.Settings.SettingsScreen(
                userName = viewModel.currentUser?.userName ?: "User",
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange,
                onBackClick = { currentScreen = AuthenticatedScreen.DASHBOARD },
                onLogoutClick = { 
                    viewModel.logout() 
                    onThemeChange(false)
                }
            )
        }
        AuthenticatedScreen.SEE_ALL_GROUPS -> {
            com.example.version1sp.ui.theme.Dash.SeeAllGroupsScreen(
                viewModel = viewModel,
                onBackClick = { currentScreen = AuthenticatedScreen.DASHBOARD },
                onGroupClick = { groupId, groupName ->
                    selectedGroupId = groupId
                    selectedGroupName = groupName
                    currentScreen = AuthenticatedScreen.GROUP_CHAT
                }
            )
        }
        AuthenticatedScreen.SEE_ALL_PEOPLE -> {
            com.example.version1sp.ui.theme.Dash.SeeAllPeopleScreen(
                viewModel = viewModel,
                onBackClick = { currentScreen = AuthenticatedScreen.DASHBOARD },
                onPersonClick = { userId, userName ->
                    selectedPersonId = userId
                    selectedPersonName = userName
                    currentScreen = AuthenticatedScreen.PERSON_CHAT
                }
            )
        }
        AuthenticatedScreen.NEW_GROUP -> {
            val context = androidx.compose.ui.platform.LocalContext.current
            var hasPermission by androidx.compose.runtime.remember {
                androidx.compose.runtime.mutableStateOf(
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        context,
                        android.Manifest.permission.READ_CONTACTS
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                )
            }
            
            val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                hasPermission = isGranted
                if (isGranted) {
                    viewModel.fetchContacts(context)
                }
            }
            
            // Request permission on first composition
            androidx.compose.runtime.LaunchedEffect(Unit) {
                if (hasPermission) {
                    viewModel.fetchContacts(context)
                } else {
                    permissionLauncher.launch(android.Manifest.permission.READ_CONTACTS)
                }
            }
            
            // Map UserContact to UI member model
            val availableContacts = viewModel.contacts.map { 
                com.example.version1sp.ui.theme.NewGroup.member(it.name, it.id) 
            }

            com.example.version1sp.ui.theme.NewGroup.NewGroupScreen(
                selectedMembers = selectedMembers,
                availableMembers = availableContacts,
                onBackClick = { currentScreen = AuthenticatedScreen.DASHBOARD },
                onContinueClick = { currentScreen = AuthenticatedScreen.NEW_GROUP_DETAILS }
            )
        }
        AuthenticatedScreen.NEW_GROUP_DETAILS -> {
            com.example.version1sp.ui.theme.NewGroup.NewGroupDetailsScreen(
                selectedMembers = selectedMembers,
                onBackClick = { currentScreen = AuthenticatedScreen.NEW_GROUP },
                onCreateClick = { name, description, members ->
                    // Pass member IDs to createGroup - current user is added automatically by backend
                    val memberIds = members.map { it.id }
                    viewModel.createGroup(name, description, memberIds)
                    currentScreen = AuthenticatedScreen.DASHBOARD
                }
            )
        }
        AuthenticatedScreen.GROUP_CHAT -> {
            com.example.version1sp.ui.theme.Chat.GroupChatScreen(
                viewModel = viewModel,
                groupId = selectedGroupId,
                groupName = selectedGroupName,
                currentUserPhoneNumber = TokenManager.getPhoneNumber() ?: "",
                onBackClick = { groupId ->
                    viewModel.exitGroup(groupId)
                    viewModel.groupname=null
                    currentScreen = AuthenticatedScreen.DASHBOARD
                },
                onTransactionClick = { transactionId ->
                    viewModel.selectedTransactionId = transactionId
                    viewModel.fetchTransactionDetails(transactionId)
                    currentScreen = AuthenticatedScreen.TRANSACTION_DETAILS
                },
                onPayClick = { transactionId ->
                    viewModel.selectedTransactionId = transactionId
                    viewModel.fetchTransactionDetails(transactionId)
                    currentScreen = AuthenticatedScreen.PAY_TRANSACTION
                },
                onDetailClick = { transactionId ->
                    viewModel.selectedTransactionId = transactionId
                    viewModel.fetchTransactionDetails(transactionId)
                    currentScreen = AuthenticatedScreen.TRANSACTION_DETAILS
                },
                onGroupDetailClick = {
                    viewModel.fetchGroupMembers(selectedGroupId)
                    previousScreen = AuthenticatedScreen.GROUP_CHAT
                    currentScreen = AuthenticatedScreen.GROUP_DETAIL
                },
                onPayDuesClick = {
                    viewModel.fetchGroupDues(selectedGroupId)
                    currentScreen = AuthenticatedScreen.GROUP_DUES
                },
                onAddExpenseClick = { transactionId,amount ->
                    viewModel.fetchGroupMembers(selectedGroupId)
                    viewModel.onAssignTransactionToGroup(
                        transactionId = transactionId,
                        groupId = selectedGroupId,
                        amount= amount
                    )
                    currentScreen = AuthenticatedScreen.DASHBOARD
                }
            )
        }
        AuthenticatedScreen.PERSON_CHAT -> {
            com.example.version1sp.ui.theme.Chat.PersonChatScreen(
                viewModel = viewModel,
                targetUserId = selectedPersonId,
                targetUserName = selectedPersonName,
                currentUserPhoneNumber = TokenManager.getPhoneNumber() ?: "",
                onBackClick = { currentScreen = AuthenticatedScreen.DASHBOARD },
                onPayClick = { transactionId -> 
                    viewModel.selectedTransactionId = transactionId
                    viewModel.fetchTransactionDetails(transactionId)
                    currentScreen = AuthenticatedScreen.PAY_TRANSACTION 
                },
                onDetailClick = { transactionId ->
                    viewModel.selectedTransactionId = transactionId
                    viewModel.fetchTransactionDetails(transactionId)
                    currentScreen = AuthenticatedScreen.TRANSACTION_DETAILS
                },
                onGroupDetailClick = {
                    previousScreen = AuthenticatedScreen.PERSON_CHAT
                    currentScreen = AuthenticatedScreen.GROUP_DETAIL
                }
            )
        }
        AuthenticatedScreen.TRANSACTION_DETAILS -> {
            com.example.version1sp.ui.theme.Chat.TransactionDetailScreen(
                viewModel = viewModel,
                transactionId = viewModel.selectedTransactionId ?: "",
                onBackClick = { 
                    viewModel.clearTransactionDetails()
                    // Determine where to go back to? For now default Group Chat or Dashboard?
                    // Ideally check previous screen. 
                    // Simple fix: if selectedGroupId is set, go directly to GroupChat, else check if P2P?
                    if (selectedGroupId.isNotEmpty()) {
                        currentScreen = AuthenticatedScreen.GROUP_CHAT
                    } else if (selectedPersonId.isNotEmpty()) {
                        currentScreen = AuthenticatedScreen.PERSON_CHAT
                    } else {
                         // Check strictly if we came from SEE_ALL
                         // For now defaulting to dashboard if not in specific flow
                        currentScreen = AuthenticatedScreen.DASHBOARD
                    }
                }
            )
        }
        AuthenticatedScreen.PAY_TRANSACTION -> {
            com.example.version1sp.ui.theme.Chat.PayTransactionScreen(
                viewModel = viewModel,
                transactionId = viewModel.transactionDetails?.id ?: "",
                onBackClick = {
                    viewModel.clearTransactionDetails()
                    if (selectedGroupId.isNotEmpty()) {
                        currentScreen = AuthenticatedScreen.GROUP_CHAT
                    } else if (selectedPersonId.isNotEmpty()) {
                        currentScreen = AuthenticatedScreen.PERSON_CHAT
                    } else {
                        currentScreen = AuthenticatedScreen.DASHBOARD
                    }
                },
                onPayClick = { amount ->
                    val details = viewModel.transactionDetails
                    if (details != null) {
                        selectedPaymentName = details.payedBy.name
                        selectedPaymentNumber = details.payedBy.upiId ?: "" 
                        selectedPaymentAmount = amount.toString()
                        selectedPaymentGroupId = null
                        previousPaymentScreen = AuthenticatedScreen.PAY_TRANSACTION
                        currentScreen = AuthenticatedScreen.PAYMENT
                    }
                }
            )
        }
        AuthenticatedScreen.PAY_CONTACT -> {
            val context = androidx.compose.ui.platform.LocalContext.current
            var hasPermission by androidx.compose.runtime.remember {
                androidx.compose.runtime.mutableStateOf(
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        context,
                        android.Manifest.permission.READ_CONTACTS
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                )
            }

            val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                hasPermission = isGranted
                if (isGranted) {
                    viewModel.fetchContacts(context)
                }
            }

            androidx.compose.runtime.LaunchedEffect(Unit) {
                if (hasPermission) {
                    viewModel.fetchContacts(context)
                } else {
                    permissionLauncher.launch(android.Manifest.permission.READ_CONTACTS)
                }
            }

            // Available contacts from ViewModel
            val availableContacts = viewModel.contacts.map {
                com.example.version1sp.ui.theme.NewGroup.member(it.name, it.id)
            }

            com.example.version1sp.ui.theme.payment.PayContactScreen(
                contacts = availableContacts,
                onBackClick = { currentScreen = AuthenticatedScreen.DASHBOARD },
                onContactClick = { name, number ->
                    // Navigate to Payment Screen with selected contact
                    selectedPaymentName = name
                    selectedPaymentNumber = number
                    selectedPaymentAmount = ""
                    selectedPaymentGroupId = null
                    previousPaymentScreen = AuthenticatedScreen.PAY_CONTACT
                    currentScreen = AuthenticatedScreen.PAYMENT
                }
            )
        }
        AuthenticatedScreen.PAYMENT -> {
            val groups = viewModel.dashboardData?.groupList?.map { group ->
                com.example.version1sp.ui.theme.Dash.TransactionUser(
                    id = group.id ?: "",
                    name = group.name ?: "Unknown Group",
                    initials = (group.name ?: "G").take(2).uppercase()
                )
            } ?: emptyList()

            com.example.version1sp.ui.theme.payment.PaymentScreenContent(
                name = selectedPaymentName,
                number = selectedPaymentNumber,
                amount = selectedPaymentAmount,
                onAmountChange = { selectedPaymentAmount = it },
                transactions = groups,
                selectedGroupId = selectedPaymentGroupId,
                onGroupSelect = { groupId ->
                    selectedPaymentGroupId = if (selectedPaymentGroupId == groupId) null else groupId
                },
                isLoading = viewModel.isLoading,
                errorMessage = viewModel.error,
                onBackClick = { currentScreen = previousPaymentScreen },
                onContinueClick = {
                    val cleanAmount = selectedPaymentAmount.replace(",", "").replace(" ", "").trim()
                    val amount = cleanAmount.toIntOrNull()
                    if (amount != null && amount > 0) {
                        viewModel.createTransaction(
                            amount = amount,
                            payedToName = selectedPaymentName,
                            payedToPhoneNumber = selectedPaymentNumber,
                            groupId = null,
                            involvedUser = null,
                            onSuccess = { currentScreen = AuthenticatedScreen.SUCCESS }
                        )
                    } else {
                        currentScreen = AuthenticatedScreen.SUCCESS
                    }
                }
            )
        }
        AuthenticatedScreen.SUCCESS -> {
            com.example.version1sp.ui.theme.payment.SuccessScreen(
                onContinueClick = {
                    // If user selected a group on Payment screen, go to Split Config
                    if (selectedPaymentGroupId != null) {
                        currentScreen = AuthenticatedScreen.SPLIT_CONFIG
                    } else {
                        currentScreen = AuthenticatedScreen.DASHBOARD
                    }
                }
            )
        }
        AuthenticatedScreen.SPLIT_CONFIG -> {
            // Auto-fetch members for the selected group
            androidx.compose.runtime.LaunchedEffect(selectedPaymentGroupId) {
                if (selectedPaymentGroupId != null) {
                    viewModel.fetchGroupMembers(selectedPaymentGroupId!!)
                }
            }

            com.example.version1sp.ui.theme.payment.SplitConfigScreen(
                paymentAmount = selectedPaymentAmount.replace(",", "").trim().toIntOrNull() ?: 0,
                paymentName = selectedPaymentName,
                paymentNumber = selectedPaymentNumber,
                groupMembers = viewModel.groupMembers,
                currentUser = viewModel.currentUser,
                isLoading = viewModel.isLoading,
                errorMessage = viewModel.error,
                onBackClick = { currentScreen = AuthenticatedScreen.DASHBOARD },
                onConfirm = { splits ->
                    val txId = viewModel.selectedTransactionId
                    val grpId = selectedPaymentGroupId
                    if (txId != null) {
                        if (splits.isEmpty()) {
                            // All members deselected → remove group association
                            viewModel.removeGroupFromTransaction(txId)
                        } else if (grpId != null) {
                            val amount = selectedPaymentAmount.replace(",", "").trim().toIntOrNull() ?: 0
                            viewModel.onAssignTransactionToGroup(txId, grpId, amount, customSplits = splits)
                        }
                    }
                    currentScreen = AuthenticatedScreen.DASHBOARD
                },
                onSkip = {
                    currentScreen = AuthenticatedScreen.DASHBOARD
                }
            )
        }


        AuthenticatedScreen.GROUP_DETAIL -> {
            // Fetch real members from API when this screen opens
            androidx.compose.runtime.LaunchedEffect(selectedGroupId) {
                if (selectedGroupId.isNotEmpty()) {
                    viewModel.fetchGroupMembers(selectedGroupId)
                }
            }

            val realMembers = viewModel.groupMembers.mapNotNull { info ->
                val name = info.userName ?: return@mapNotNull null
                // Backend doesn't return id — use phoneNumber as a unique key fallback
                val id = info.id ?: info.phoneNumber ?: return@mapNotNull null
                com.example.version1sp.ui.theme.NewGroup.member(
                    name = name,
                    id   = id
                )
            }

            // Admin detection: use the isAdmin flag the backend sets on each GroupMemberInfo.
            // This is reliable — verified by ObjectId comparison on the server.
            val currentUserPhone = TokenManager.getPhoneNumber() ?: ""
            val isAdmin = viewModel.groupMembers.any { it.isAdmin && it.phoneNumber == currentUserPhone }

            com.example.version1sp.ui.theme.Chat.GroupDetailScreen(
                groupName = selectedGroupName.ifBlank { "Group" },
                members   = realMembers,
                isAdmin   = isAdmin,
                onBackClick = { currentScreen = previousScreen },
                onKickMember = { memberToKick ->
                    viewModel.kickMember(
                        groupId     = selectedGroupId,
                        phoneNumber = memberToKick.id,    // id holds phoneNumber as fallback
                        onSuccess   = { /* member list auto-refreshes via ViewModel */ }
                    )
                }
            )
        }
        AuthenticatedScreen.GROUP_DUES -> {
            com.example.version1sp.ui.theme.Chat.GroupDuesScreen(
                viewModel  = viewModel,
                groupId    = selectedGroupId,
                groupName  = selectedGroupName,
                onBackClick = { currentScreen = AuthenticatedScreen.GROUP_CHAT },
                onPayDue   = { transactionId, _ ->
                    viewModel.fetchTransactionDetails(transactionId)
                    currentScreen = AuthenticatedScreen.PAY_TRANSACTION
                }
            )
        }
    }
}

enum class AuthenticatedScreen { DASHBOARD, SETTINGS, NEW_GROUP, NEW_GROUP_DETAILS, GROUP_CHAT, PERSON_CHAT, SEE_ALL_GROUPS, SEE_ALL_PEOPLE, TRANSACTION_DETAILS, PAY_TRANSACTION, PAY_CONTACT, PAYMENT, SPLIT_CONFIG, SUCCESS, GROUP_DETAIL, GROUP_DUES }

/**
 * App flow for unauthenticated users - Login/Signup flow.
 */
@Composable
fun UnauthenticatedApp(viewModel: MainViewModel) {
    var currentScreen by androidx.compose.runtime.remember { 
        androidx.compose.runtime.mutableStateOf(UnauthScreen.LOGIN) 
    }

    androidx.activity.compose.BackHandler(enabled = currentScreen != UnauthScreen.WELCOME && currentScreen != UnauthScreen.LOGIN) {
        when (currentScreen) {
            UnauthScreen.SIGNUP -> currentScreen = UnauthScreen.LOGIN
            else -> {}
        }
    }

    when (currentScreen) {
        UnauthScreen.WELCOME -> WelcomeScreen(onStartClick = { currentScreen = UnauthScreen.LOGIN })
        UnauthScreen.LOGIN -> SpliPalLoginScreen(
            viewModel = viewModel,
            onLoginSuccess = { /* AuthState will change to AUTHENTICATED */ },
            onNavigateToSignup = { currentScreen = UnauthScreen.SIGNUP }
        )
        UnauthScreen.SIGNUP -> com.example.version1sp.ui.theme.landing.SpliPalSignupScreen(
            viewModel = viewModel,
            onSignupSuccess = { currentScreen = UnauthScreen.LOGIN },
            onNavigateToLogin = { currentScreen = UnauthScreen.LOGIN }
        )
    }
}

enum class UnauthScreen { WELCOME, LOGIN, SIGNUP }
