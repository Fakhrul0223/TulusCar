package com.example

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.ThemeMode
import com.example.ui.StorageMode
import com.example.ui.TulusTab
import com.example.ui.TulusViewModel
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.ExpensesDossierScreen
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.LogbookScreen
import com.example.ui.screens.ProAccountScreen
import com.example.ui.screens.SpecsShopScreen
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.TulusCarTheme
import com.example.ui.theme.VerifiedTeal
import com.example.ui.theme.WarmAmber

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.example.data.model.MalaysiaCarSpecs.initialize(applicationContext)
        enableEdgeToEdge()
        setContent {
            TulusCarApp()
        }
    }
}

private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

private data class NavTabItem(
    val tab: TulusTab,
    val label: String,
    val descRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun TulusCarApp(viewModel: TulusViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val snackbarHostState = remember { SnackbarHostState() }

    val darkTheme = when (state.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val strings = remember(state.language) { stringsFor(state.language) }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    TulusCarTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalAppStrings provides strings) {
            // Scope workspace per identity (Guest testing or optional signed-in user)
            key(state.currentUser?.uid ?: "guest") {
                BackHandler(enabled = state.activeTab != TulusTab.GARAGE) {
                    viewModel.selectTab(TulusTab.GARAGE)
                }

                    val navItems = remember(strings) {
                        listOf(
                            NavTabItem(
                                tab = TulusTab.GARAGE,
                                label = strings.tabGarage,
                                descRes = R.string.nav_desc_garage,
                                selectedIcon = Icons.Filled.DirectionsCar,
                                unselectedIcon = Icons.Outlined.DirectionsCar,
                                testTag = "nav_garage"
                            ),
                            NavTabItem(
                                tab = TulusTab.SPECS,
                                label = strings.tabSpecs,
                                descRes = R.string.nav_desc_specs,
                                selectedIcon = Icons.Filled.MenuBook,
                                unselectedIcon = Icons.Outlined.MenuBook,
                                testTag = "nav_specs"
                            ),
                            NavTabItem(
                                tab = TulusTab.LOG,
                                label = strings.tabLog,
                                descRes = R.string.nav_desc_log,
                                selectedIcon = Icons.Filled.AddCircle,
                                unselectedIcon = Icons.Outlined.AddCircleOutline,
                                testTag = "nav_log"
                            ),
                            NavTabItem(
                                tab = TulusTab.EXPENSES,
                                label = strings.tabExpenses,
                                descRes = R.string.nav_desc_expenses,
                                selectedIcon = Icons.Filled.PieChart,
                                unselectedIcon = Icons.Outlined.PieChart,
                                testTag = "nav_expenses"
                            ),
                            NavTabItem(
                                tab = TulusTab.PRO,
                                label = strings.tabPro,
                                descRes = R.string.nav_desc_pro,
                                selectedIcon = Icons.Filled.WorkspacePremium,
                                unselectedIcon = Icons.Outlined.WorkspacePremium,
                                testTag = "nav_pro"
                            )
                        )
                    }

                    val activeVehicle = state.activeVehicle
                    val healthBadges = remember(activeVehicle, state.logs, strings) {
                        if (activeVehicle != null) {
                            viewModel.computeHealthBadges(activeVehicle, state.logs, strings)
                        } else {
                            emptyList()
                        }
                    }

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        topBar = {
                            TulusTopBar(
                                isPro = state.isPro,
                                storageMode = state.storageMode
                            )
                        },
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 8.dp,
                                windowInsets = NavigationBarDefaults.windowInsets,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                navItems.forEach { item ->
                                    val selected = state.activeTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = stringResource(item.descRes),
                                                modifier = Modifier.size(if (item.tab == TulusTab.LOG) 26.dp else 22.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.label,
                                                fontSize = 10.sp,
                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = if (item.tab == TulusTab.LOG) Color.White else MaterialTheme.colorScheme.secondary,
                                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                            indicatorColor = if (item.tab == TulusTab.LOG) DeepNavy else VerifiedTeal.copy(alpha = 0.16f),
                                            unselectedIconColor = if (item.tab == TulusTab.LOG) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = if (item.tab == TulusTab.LOG) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            when (state.activeTab) {
                                TulusTab.GARAGE -> GarageScreen(
                                    vehicles = state.visibleVehicles,
                                    activeVehicle = activeVehicle,
                                    logs = state.logs,
                                    isPro = state.isPro,
                                    healthBadges = healthBadges,
                                    onSelectVehicle = viewModel::selectVehicle,
                                    onUpdateOdometer = viewModel::updateOdometer,
                                    onAddVehicle = viewModel::addVehicle,
                                    onPromptUpgrade = viewModel::promptUpgrade,
                                    onGoToSpecs = viewModel::openSpecsForCar,
                                    onGoToLog = { viewModel.selectTab(TulusTab.LOG) }
                                )

                                TulusTab.SPECS -> SpecsShopScreen(
                                    selectedSpecId = state.selectedSpecId,
                                    onSelectSpecId = viewModel::selectSpecModel
                                )

                                TulusTab.LOG -> LogbookScreen(
                                    vehicles = state.visibleVehicles,
                                    activeVehicle = activeVehicle,
                                    isPro = state.isPro,
                                    isCloudSynced = state.storageMode == StorageMode.CLOUD_PRO,
                                    onGoToGarage = { viewModel.selectTab(TulusTab.GARAGE) },
                                    onSaveLog = viewModel::saveServiceLog
                                )

                                TulusTab.EXPENSES -> ExpensesDossierScreen(
                                    vehicles = state.visibleVehicles,
                                    activeVehicle = activeVehicle,
                                    logs = state.logs,
                                    isPro = state.isPro,
                                    onPromptUpgrade = viewModel::promptUpgrade,
                                    onGoToGarage = { viewModel.selectTab(TulusTab.GARAGE) }
                                )

                                TulusTab.PRO -> ProAccountScreen(
                                    isPro = state.isPro,
                                    currentUser = state.currentUser,
                                    storageMode = state.storageMode,
                                    language = state.language,
                                    themeMode = state.themeMode,
                                    isSigningIn = state.isSigningIn,
                                    storageUsedKb = state.storageUsedKb,
                                    onTogglePro = viewModel::setProMode,
                                    onSignInWithGoogle = {
                                        activity?.let { viewModel.signInWithGoogle(it, openCheckoutAfter = false) }
                                    },
                                    onSignOut = { viewModel.signOut(context) },
                                    onSelectLanguage = viewModel::setLanguage,
                                    onSelectThemeMode = viewModel::setThemeMode,
                                    onResetDemoData = viewModel::resetDemoData,
                                    onGenerateBackupJson = viewModel::generateBackupJson,
                                    onShowMessage = viewModel::showToast
                                )
                            }
                        }
                    }

                    // Free Tier Upgrade Prompt Dialog
                    state.upgradePromptMessage?.let { message ->
                        AlertDialog(
                            onDismissRequest = viewModel::dismissUpgradePrompt,
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.WorkspacePremium,
                                    contentDescription = "TulusCar Pro",
                                    tint = WarmAmber,
                                    modifier = Modifier.size(32.dp)
                                )
                            },
                            title = {
                                Text(
                                    text = strings.unlockProTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            },
                            text = {
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        viewModel.dismissUpgradePrompt()
                                        viewModel.selectTab(TulusTab.PRO)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = VerifiedTeal),
                                    modifier = Modifier.testTag("view_pro_plans_button")
                                ) {
                                    Text(strings.viewProPlans)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = viewModel::dismissUpgradePrompt) {
                                    Text(strings.stayOnFree)
                                }
                            }
                        )
                    }

                    // Dummy Payment Checkout Dialog for TulusCar Pro
                    if (state.showProCheckout) {
                        com.example.ui.screens.ProCheckoutDialog(
                            userEmail = state.currentUser?.email,
                            onCompletePurchase = viewModel::completeDummyProPurchase,
                            onDismiss = viewModel::dismissProCheckout
                        )
                    }
            }
        }
    }
}

@Composable
private fun TulusTopBar(
    isPro: Boolean,
    storageMode: StorageMode
) {
    val strings = LocalAppStrings.current
    Surface(
        color = DeepNavy,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = Color(0xFFFEFEFE),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.tuluscar_logo_mark),
                        contentDescription = strings.appName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp)
                    )
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Surface(
                            color = if (isPro) VerifiedTeal else Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isPro) "PRO" else "FREE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = strings.tagline,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF5EEAD4)
                    )
                }
            }

            // Compact storage indicator badge (Cloud vs Local)
            Surface(
                color = if (storageMode == StorageMode.CLOUD_PRO) {
                    VerifiedTeal.copy(alpha = 0.25f)
                } else {
                    Color.White.copy(alpha = 0.14f)
                },
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (storageMode == StorageMode.CLOUD_PRO) Icons.Default.CloudDone else Icons.Default.PhoneAndroid,
                        contentDescription = null,
                        tint = if (storageMode == StorageMode.CLOUD_PRO) Color(0xFF5EEAD4) else Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = when (storageMode) {
                            StorageMode.CLOUD_PRO -> "CLOUD"
                            StorageMode.LOCAL_PRO_TESTING -> "PRO DEMO"
                            StorageMode.LOCAL_FREE_ACCOUNT -> "LOCAL"
                            StorageMode.LOCAL_GUEST -> "GUEST"
                        },
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
