package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutUser
import com.example.data.Booking
import com.example.data.Deal
import com.example.data.Hall
import com.example.data.MenuItem
import com.example.data.Order
import com.example.data.OrderStatus
import com.example.data.Rider
import com.example.data.SeedData
import com.example.data.SerinaRepository
import com.example.data.UiState
import com.example.ui.components.ContactUsBottomSheet
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.DealsScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.FoodDetailSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveTrackingScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.SerinaAuthScreen
import com.example.ui.screens.SerinaSplashScreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RichCharcoal
import com.example.ui.theme.RoyalSurface
import com.example.ui.theme.RoyalYellow
import com.example.ui.theme.SerinaRestaurantTheme
import com.example.ui.theme.WarmGray
import com.example.viewmodel.SerinaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class AppDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector? = null,
    val unselectedIcon: ImageVector? = null,
    val showInNav: Boolean = false
) {
    HOME("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home, true),
    MENU("menu", "Menu", Icons.Rounded.RestaurantMenu, Icons.Outlined.RestaurantMenu, true),
    DEALS("deals", "Deals", Icons.Rounded.LocalOffer, Icons.Outlined.LocalOffer, true),
    EVENTS("events", "Events", Icons.Rounded.Celebration, Icons.Outlined.Celebration, true),
    ADMIN("admin", "Admin", Icons.Rounded.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, true),
    CART("cart", "Cart"),
    TRACKING("tracking", "Tracking")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContent {
            SerinaRestaurantTheme {
                SerinaAppRoot()
            }
        }
    }
}

@Composable
private fun SerinaAppRoot() {
    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(null) }

    DisposableEffect(Unit) {
        val auth = Firebase.auth
        currentUser = auth.currentUser
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    when {
        showSplash -> SerinaSplashScreen(onFinished = { showSplash = false })
        currentUser == null -> SerinaAuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        else -> {
            val user = currentUser!!
            key(user.uid) {
                SerinaAuthenticatedApp(user = user)
            }
        }
    }
}

@Composable
private fun SerinaAuthenticatedApp(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: SerinaViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                SerinaViewModel(
                    repository = SerinaRepository(db),
                    currentUserId = user.uid,
                    currentUserEmail = user.email.orEmpty(),
                    currentUserName = user.displayName.orEmpty(),
                    emailVerified = user.isEmailVerified
                )
            }
        }
    )

    val menuState by vm.menuItemsState.collectAsStateWithLifecycle()
    val dealsState by vm.dealsState.collectAsStateWithLifecycle()
    val hallsState by vm.hallsState.collectAsStateWithLifecycle()
    val userOrdersState by vm.userOrdersState.collectAsStateWithLifecycle()
    val userBookingsState by vm.userBookingsState.collectAsStateWithLifecycle()
    val adminOrdersState by vm.adminOrdersState.collectAsStateWithLifecycle()
    val adminBookingsState by vm.adminBookingsState.collectAsStateWithLifecycle()
    val adminRidersState by vm.adminRidersState.collectAsStateWithLifecycle()
    val cart by vm.cart.collectAsStateWithLifecycle()
    val cartCount by vm.cartCount.collectAsStateWithLifecycle()
    val cartSubtotal by vm.cartSubtotal.collectAsStateWithLifecycle()
    val cartTotal by vm.cartTotal.collectAsStateWithLifecycle()
    val activeTrackOrderId by vm.activeTrackOrderId.collectAsStateWithLifecycle()
    val isBusy by vm.busy.collectAsStateWithLifecycle()

    val menuItems: List<MenuItem> = (menuState as? UiState.Success)?.data ?: SeedData.defaultMenuItems
    val deals: List<Deal> = (dealsState as? UiState.Success)?.data ?: SeedData.defaultDeals
    val halls: List<Hall> = (hallsState as? UiState.Success)?.data ?: SeedData.defaultHalls
    val userOrders: List<Order> = (userOrdersState as? UiState.Success)?.data ?: emptyList()
    val userBookings: List<Booking> = (userBookingsState as? UiState.Success)?.data ?: emptyList()
    val adminOrders: List<Order> = (adminOrdersState as? UiState.Success)?.data ?: emptyList()
    val adminBookings: List<Booking> = (adminBookingsState as? UiState.Success)?.data ?: emptyList()
    val adminRiders: List<Rider> = (adminRidersState as? UiState.Success)?.data ?: emptyList()

    val activeOrder = remember(userOrders) {
        userOrders.firstOrNull {
            val s = OrderStatus.fromRaw(it.status)
            s != OrderStatus.DELIVERED && s != OrderStatus.CANCELLED
        }
    }

    var currentDestination by remember { mutableStateOf(AppDestination.HOME) }
    var selectedMenuCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedDish by remember { mutableStateOf<MenuItem?>(null) }
    var showContactSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        vm.snackbar.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back handling for secondary screens
    BackHandler(enabled = currentDestination != AppDestination.HOME) {
        currentDestination = when (currentDestination) {
            AppDestination.CART, AppDestination.TRACKING -> AppDestination.HOME
            else -> AppDestination.HOME
        }
    }

    val navItems = remember { AppDestination.entries.filter { it.showInNav } }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = RoyalYellow,
                        contentColor = ObsidianBlack,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            bottomBar = {
                if (!useRail && currentDestination.showInNav) {
                    NavigationBar(
                        containerColor = RichCharcoal,
                        contentColor = RoyalYellow
                    ) {
                        navItems.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon!! else dest.unselectedIcon!!,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = RoyalYellow,
                                    indicatorColor = RoyalYellow,
                                    unselectedIconColor = WarmGray,
                                    unselectedTextColor = WarmGray
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && currentDestination.showInNav) {
                    NavigationRail(
                        containerColor = RichCharcoal,
                        contentColor = RoyalYellow,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        navItems.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon!! else dest.unselectedIcon!!,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = RoyalYellow,
                                    indicatorColor = RoyalYellow,
                                    unselectedIconColor = WarmGray,
                                    unselectedTextColor = WarmGray
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentDestination) {
                        AppDestination.HOME -> HomeScreen(
                            menuItems = menuItems,
                            deals = deals,
                            activeOrder = activeOrder,
                            cartCount = cartCount,
                            searchQuery = searchQuery,
                            onSearchChange = { searchQuery = it },
                            onOpenMenu = { cat ->
                                selectedMenuCategory = cat
                                currentDestination = AppDestination.MENU
                            },
                            onOpenDeals = { currentDestination = AppDestination.DEALS },
                            onOpenEvents = { currentDestination = AppDestination.EVENTS },
                            onOpenContact = { showContactSheet = true },
                            onOpenCart = { currentDestination = AppDestination.CART },
                            onOpenTracking = { orderId ->
                                vm.selectOrderForTracking(orderId)
                                currentDestination = AppDestination.TRACKING
                            },
                            onDishClick = { selectedDish = it },
                            onQuickAddDish = { vm.addToCart(it, 1) },
                            onAddDeal = { vm.addDealToCart(it) },
                            onSignOut = { signOutUser(credentialManager, scope) }
                        )

                        AppDestination.MENU -> MenuScreen(
                            menuItems = menuItems,
                            selectedCategory = selectedMenuCategory,
                            searchQuery = searchQuery,
                            cartCount = cartCount,
                            onCategorySelect = { selectedMenuCategory = it },
                            onSearchChange = { searchQuery = it },
                            onDishClick = { selectedDish = it },
                            onQuickAdd = { vm.addToCart(it, 1) },
                            onOpenCart = { currentDestination = AppDestination.CART }
                        )

                        AppDestination.DEALS -> DealsScreen(
                            deals = deals,
                            cartCount = cartCount,
                            onAddDeal = { vm.addDealToCart(it) },
                            onOpenCart = { currentDestination = AppDestination.CART }
                        )

                        AppDestination.EVENTS -> EventsScreen(
                            halls = halls,
                            userBookings = userBookings,
                            defaultName = vm.currentUserName,
                            isBusy = isBusy,
                            onSubmitBooking = { name, phone, type, date, time, guests, hall, menu, decor, budget, notes ->
                                vm.createBooking(name, phone, type, date, time, guests, hall, menu, decor, budget, notes) {}
                            }
                        )

                        AppDestination.ADMIN -> AdminScreen(
                            isAdmin = vm.isAdminUser,
                            userEmail = vm.currentUserEmail,
                            menuItems = menuItems,
                            deals = deals,
                            orders = adminOrders,
                            bookings = adminBookings,
                            riders = adminRiders,
                            isBusy = isBusy,
                            onSeedCloud = { vm.seedCloudCatalog() },
                            onSaveMenuItem = { item, done -> vm.saveMenuItem(item, done) },
                            onDeleteMenuItem = { vm.deleteMenuItem(it) },
                            onSaveDeal = { deal, done -> vm.saveDeal(deal, done) },
                            onDeleteDeal = { vm.deleteDeal(it) },
                            onAddRider = { n, p, b, done -> vm.addRider(n, p, b, done) },
                            onUpdateOrder = { id, status, rider -> vm.updateOrderAndRider(id, status, rider) },
                            onUpdateBooking = { id, status -> vm.updateBookingStatus(id, status) }
                        )

                        AppDestination.CART -> CartScreen(
                            cart = cart,
                            subtotalRs = cartSubtotal,
                            totalRs = cartTotal,
                            defaultName = vm.currentUserName,
                            isBusy = isBusy,
                            onUpdateQty = { id, delta -> vm.updateCartQuantity(id, delta) },
                            onPlaceOrder = { name, phone, address, payment, ref, notes ->
                                vm.placeOrder(name, phone, address, payment, ref, notes) {
                                    currentDestination = AppDestination.TRACKING
                                }
                            },
                            onBack = { currentDestination = AppDestination.HOME },
                            onBrowseMenu = { currentDestination = AppDestination.MENU }
                        )

                        AppDestination.TRACKING -> LiveTrackingScreen(
                            orders = userOrders,
                            selectedOrderId = activeTrackOrderId,
                            onSelectOrder = { vm.selectOrderForTracking(it) },
                            onCancelOrder = { vm.cancelOrder(it) },
                            onBack = { currentDestination = AppDestination.HOME }
                        )
                    }
                }
            }
        }
    }

    selectedDish?.let { dish ->
        FoodDetailSheet(
            item = dish,
            onDismiss = { selectedDish = null },
            onAddToCart = { item, qty -> vm.addToCart(item, qty) }
        )
    }

    if (showContactSheet) {
        ContactUsBottomSheet(onDismiss = { showContactSheet = false })
    }
}
