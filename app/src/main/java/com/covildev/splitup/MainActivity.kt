package com.covildev.splitup

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.covildev.splitup.check.ui.CheckDetailViewModel
import com.covildev.splitup.check.ui.CheckViewModel
import com.covildev.splitup.friend.ui.FriendViewModel
import com.covildev.splitup.friend.ui.UserRegistrationDialog
import com.covildev.splitup.history.ui.PaidCheckDetailViewModel
import com.covildev.splitup.ui.theme.SplitUpTheme
import com.covildev.splitup.ui.theme.SplitUpThemeDefaults
import com.covildev.splitup.ui.theme.ThemePreferences
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

val MainTopBarHeight = 64.dp
val MainTopBarFadeHeight = 12.dp
val FloatingNavHeight = 64.dp
val FloatingNavBottomMargin = 16.dp
val BottomScrimHeight = 112.dp

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var themePreferences: ThemePreferences

    private val friendViewModel: FriendViewModel by viewModels()
    private val checkViewModel: CheckViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val scope = rememberCoroutineScope()

            val isDarkTheme by themePreferences.isDarkTheme.collectAsStateWithLifecycle()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            var showPaidCheckMenu by rememberSaveable(currentRoute) { mutableStateOf(false) }

            SplitUpTheme(darkTheme = isDarkTheme) {
                val isUserFriendLoaded by friendViewModel.isUserFriendLoaded.collectAsStateWithLifecycle()
                val friendUiState by friendViewModel.uiState.collectAsStateWithLifecycle()

                if (isUserFriendLoaded && friendUiState.userFriend == null) {
                    UserRegistrationDialog(
                        onConfirm = { name ->
                            friendViewModel.onSaveUserFriend(name)
                        }
                    )
                }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        AppDrawerContent(
                            isDarkTheme = isDarkTheme,
                            onToggleDarkTheme = { dark -> themePreferences.setDarkTheme(dark) },
                            onHelpClick = {
                                scope.launch { drawerState.close() }
                                openSupportEmail()
                            }
                        )
                    }
                ) {
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets(0.dp),
                        topBar = {
                            when (currentRoute) {
                                Screen.Friends.route,
                                Screen.Checks.route,
                                Screen.History.route -> {
                                    MainListTopBar(onMenuClick = { scope.launch { drawerState.open() } })
                                }

                                Screen.CheckDetail.route -> {
                                    navBackStackEntry?.let { entry ->
                                        val detailViewModel: CheckDetailViewModel = hiltViewModel(entry)
                                        val detailUiState by detailViewModel.uiState.collectAsStateWithLifecycle()

                                        CheckDetailTopBar(
                                            checkName = detailUiState.check?.name ?: "Carregando...",
                                            onBackClick = { navController.navigateUp() },
                                            onEditNameClick = detailViewModel::onShowEditNameDialog
                                        )
                                    }
                                }

                                Screen.PaidCheckDetail.route -> {
                                    navBackStackEntry?.let { entry ->
                                        val paidDetailViewModel: PaidCheckDetailViewModel = hiltViewModel(entry)
                                        val paidUiState by paidDetailViewModel.uiState.collectAsStateWithLifecycle()

                                        PaidCheckTopBar(
                                            checkName = paidUiState.check?.name ?: "Detalhes",
                                            onBackClick = { navController.navigateUp() },
                                            isMenuExpanded = showPaidCheckMenu,
                                            onShareClick = paidDetailViewModel::onExportClicked,
                                            onMenuClick = { showPaidCheckMenu = true },
                                            onMenuDismiss = { showPaidCheckMenu = false },
                                            onReopenClick = {
                                                showPaidCheckMenu = false
                                                paidDetailViewModel.onReopenClicked()
                                            },
                                            onDeleteClick = {
                                                showPaidCheckMenu = false
                                                paidDetailViewModel.onDeleteClicked()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = innerPadding.calculateTopPadding())
                        ) {
                            AppNavHost(
                                navController = navController,
                                friendViewModel = friendViewModel,
                                checkViewModel = checkViewModel
                            )

                            // Subtle 12dp top bar edge-protection fade
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(MainTopBarFadeHeight)
                                    .align(Alignment.TopCenter)
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )

                            // Bottom edge-protection scrim + Floating Pill Bottom Navigation
                            FloatingBottomNavigationOverlay(
                                navController = navController,
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun MainActivity.openSupportEmail() {
    val supportIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://covildev.com")
    )

    runCatching { startActivity(supportIntent) }
        .onFailure {
            if (it is ActivityNotFoundException) {
                Toast.makeText(
                    this,
                    "Nenhum navegador encontrado neste dispositivo.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                Toast.makeText(
                    this,
                    "Não foi possível abrir o site agora.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
}

@Composable
private fun AppDrawerContent(
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onHelpClick: () -> Unit
) {
    val ext = SplitUpThemeDefaults.colors
    val versionName = BuildConfig.VERSION_NAME

    ModalDrawerSheet(
        modifier = Modifier
            .fillMaxWidth(0.82f)
            .widthIn(max = 320.dp)
            .fillMaxHeight(),
        drawerContainerColor = ext.drawerSurface,
        drawerContentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            // Brand header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.icone_topbar),
                        contentDescription = "Logo SplitUp",
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = "SplitUp",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 1. Aparência / Tema (First item at the top per DESIGN.md §4.2)
            Text(
                text = "Tema",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isDarkTheme) "Modo escuro" else "Modo claro",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LightMode,
                        contentDescription = "Tema claro",
                        tint = if (!isDarkTheme) ext.primaryTextOnSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = onToggleDarkTheme,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                            uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            uncheckedTrackColor = ext.surfaceCardElevated,
                            uncheckedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Icon(
                        imageVector = Icons.Outlined.DarkMode,
                        contentDescription = "Tema escuro",
                        tint = if (isDarkTheme) ext.primaryTextOnSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(18.dp))

            // 2. Informações
            Text(
                text = "Informações",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            DrawerInfoRow(
                text = "Versão $versionName",
                badgeText = "i"
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "\u00A9 2026 Covil",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 32.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(18.dp))

            // 3. Ajuda
            Text(
                text = "Ajuda",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            DrawerActionRow(
                title = "Fale conosco",
                icon = { DrawerBadgeCircle(text = "?") },
                onClick = onHelpClick
            )

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun DrawerActionRow(
    title: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
        )
    }
}

@Composable
private fun DrawerInfoRow(
    text: String,
    badgeText: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DrawerBadgeCircle(text = badgeText)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun DrawerBadgeCircle(text: String) {
    val ext = SplitUpThemeDefaults.colors
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(ext.groupTagBackground),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = ext.groupTagText
        )
    }
}

@Composable
private fun MainListTopBar(onMenuClick: () -> Unit) {
    UniversalTopBar {
        Box(
            modifier = Modifier
                .padding(start = 16.dp)
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Color.White.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.icone_topbar),
                contentDescription = "Logo do app",
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = "SplitUp",
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(start = 10.dp)
        )
        Spacer(modifier = Modifier.weight(1f))
        IconButton(
            onClick = onMenuClick,
            modifier = Modifier.padding(end = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "Menu",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
private fun CheckDetailTopBar(
    checkName: String,
    onBackClick: () -> Unit,
    onEditNameClick: () -> Unit
) {
    UniversalTopBar {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.padding(start = 4.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
        Text(
            text = checkName,
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        )
        IconButton(
            onClick = onEditNameClick,
            modifier = Modifier.padding(end = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Editar nome da comanda",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
private fun PaidCheckTopBar(
    checkName: String,
    onBackClick: () -> Unit,
    isMenuExpanded: Boolean,
    onShareClick: () -> Unit,
    onMenuClick: () -> Unit,
    onMenuDismiss: () -> Unit,
    onReopenClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    UniversalTopBar {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.padding(start = 4.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
        Text(
            text = checkName,
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        )

        IconButton(onClick = onShareClick) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Compartilhar comanda",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }

        Box {
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier.padding(end = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Mais opções",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }

            DropdownMenu(
                expanded = isMenuExpanded,
                onDismissRequest = onMenuDismiss,
                containerColor = SplitUpThemeDefaults.colors.surfaceCardElevated
            ) {
                DropdownMenuItem(
                    text = { Text("Reabrir comanda", color = MaterialTheme.colorScheme.onSurface) },
                    onClick = onReopenClick
                )
                DropdownMenuItem(
                    text = { Text("Apagar comanda", color = MaterialTheme.colorScheme.error) },
                    onClick = onDeleteClick
                )
            }
        }
    }
}

@Composable
private fun UniversalTopBar(
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .statusBarsPadding()
            .height(MainTopBarHeight),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
private fun FloatingBottomNavigationOverlay(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val ext = SplitUpThemeDefaults.colors
    val items = listOf(Screen.Friends, Screen.Checks, Screen.History)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Full-width bottom scrim gradient (DESIGN.md §4.1)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(BottomScrimHeight)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            ext.bottomScrim.copy(alpha = 0.85f),
                            ext.bottomScrim
                        )
                    )
                )
        )

        // Centered floating stadium pill navbar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = FloatingNavBottomMargin)
                .height(FloatingNavHeight),
            shape = CircleShape,
            color = ext.floatingNavSurface,
            border = BorderStroke(1.dp, ext.floatingNavBorder),
            shadowElevation = if (ext.isDark) 10.dp else 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { screen ->
                    val isSelected = when (screen) {
                        Screen.Checks -> currentRoute == Screen.Checks.route || currentRoute?.startsWith(
                            "check_detail"
                        ) == true

                        Screen.History -> currentRoute == Screen.History.route || currentRoute?.startsWith(
                            "paid_check_detail"
                        ) == true

                        else -> currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    }

                    val onTabClick: () -> Unit = {
                        if (isSelected && currentRoute != screen.route) {
                            navController.popBackStack(screen.route, inclusive = false)
                        } else if (!isSelected) {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }

                    if (isSelected) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable(onClick = onTabClick)
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.label,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = screen.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onPrimary,
                                maxLines = 1
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onTabClick
                                )
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.label,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = screen.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
