package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.RetailViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val context = LocalContext.current
                val database = remember { AppDatabase.getDatabase(context.applicationContext) }
                val viewmodel: RetailViewModel = viewModel(
                    factory = RetailViewModel.provideFactory(database.cartDao(), database.orderDao())
                )
                MainAppScreen(viewModel = viewmodel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: RetailViewModel) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val totalQuantity = remember(cartItems) { cartItems.sumOf { it.quantity } }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFEBF5EE), // Level 0 Base Soft Mint
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .testTag("bottom_nav_bar"),
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == "Home",
                    onClick = { viewModel.setActiveTab("Home") },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UsmaniaPrimary,
                        selectedTextColor = UsmaniaPrimary,
                        indicatorColor = Color(0xFFEBF5EE),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "Cart",
                    onClick = { viewModel.setActiveTab("Cart") },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (totalQuantity > 0) {
                                    Badge(
                                        containerColor = UsmaniaSecondary,
                                        contentColor = Color.White
                                    ) {
                                        Text(totalQuantity.toString(), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                        }
                    },
                    label = { Text("Cart", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UsmaniaPrimary,
                        selectedTextColor = UsmaniaPrimary,
                        indicatorColor = Color(0xFFEBF5EE),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "Tracker",
                    onClick = { viewModel.setActiveTab("Tracker") },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Active Tracking"
                        )
                    },
                    label = { Text("Tracker", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UsmaniaPrimary,
                        selectedTextColor = UsmaniaPrimary,
                        indicatorColor = Color(0xFFEBF5EE),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "Club",
                    onClick = { viewModel.setActiveTab("Club") },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Usmania Club") },
                    label = { Text("Club", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UsmaniaPrimary,
                        selectedTextColor = UsmaniaPrimary,
                        indicatorColor = Color(0xFFEBF5EE),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                "Home" -> HomeScreen(viewModel = viewModel)
                "Cart" -> CartScreen(viewModel = viewModel)
                "Tracker" -> TrackerScreen(viewModel = viewModel)
                "Club" -> ClubScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun HomeScreen(viewModel: RetailViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()

    val categories = listOf("All", "Organic", "Fruits & Veggies", "Dairy & Eggs", "Bakery", "Fresh Meats")

    // Dynamic Filter
    val filteredProducts = remember(searchQuery, selectedCategory) {
        ProductCatalog.items.filter { product ->
            val matchesCategory = (selectedCategory == "All") || (product.category == selectedCategory)
            val matchesSearch = product.name.contains(searchQuery, ignoreCase = true) ||
                    product.description.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Header
        item {
            Spacer(modifier = Modifier.height(16.dp))
            HeaderBlock()
        }

        // Search Bar
        item {
            SearchBarCompact(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) }
            )
        }

        // Promotional Banner (Clickable Card)
        item {
            PromoHeroBanner(onClaimReward = { code ->
                viewModel.applyPromo(code)
                viewModel.setActiveTab("Cart")
            })
        }

        // Category Selection
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Browse Categories",
                    style = HeadlineMd.copy(fontSize = 18.sp),
                    color = UsmaniaOnBackground
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(categories) { category ->
                        CategoryChip(
                            label = category,
                            isSelected = selectedCategory == category,
                            onClick = { viewModel.selectCategory(category) }
                        )
                    }
                }
            }
        }

        // Product Catalog Grid
        if (filteredProducts.isEmpty()) {
            item {
                EmptySearchState(searchQuery)
            }
        } else {
            item {
                Text(
                    text = "Freshly Curated Items",
                    style = HeadlineMd.copy(fontSize = 18.sp),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // High aesthetic grid implemented as nested standard grid or custom rows to avoid nested scroll issues
            val chunkedProducts = filteredProducts.chunked(2)
            items(chunkedProducts) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ProductItemCard(
                        product = pair[0],
                        quantityInCart = cartItems.find { it.id == pair[0].id }?.quantity ?: 0,
                        onAdd = { viewModel.addToCart(pair[0]) },
                        onRemove = { viewModel.subtractFromCart(pair[0]) },
                        modifier = Modifier.weight(1f)
                    )
                    if (pair.size > 1) {
                        ProductItemCard(
                            product = pair[1],
                            quantityInCart = cartItems.find { it.id == pair[1].id }?.quantity ?: 0,
                            onAdd = { viewModel.addToCart(pair[1]) },
                            onRemove = { viewModel.subtractFromCart(pair[1]) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun HeaderBlock() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFE2E2E5), RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Usmania Fresh",
                style = HeadlineLg.copy(fontSize = 24.sp, color = UsmaniaPrimary)
            )
            Text(
                text = "Premium Domestic Retail",
                style = BodySm.copy(color = Color.Gray, fontWeight = FontWeight.Medium)
            )
        }
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFFFB800).copy(alpha = 0.15f))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "BRONZE MEMBER",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF7C5800)
            )
            Text(
                text = "Loyalty Club",
                fontSize = 12.sp,
                color = Color(0xFF7C5800),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun SearchBarCompact(
    value: String,
    onValueChange: (String) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused }
            .testTag("search_input_field"),
        placeholder = { Text("Search crisp apples, sourdough, fresh steaks...", fontSize = 14.sp) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = if (isFocused) UsmaniaPrimary else Color.Gray) },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear")
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = UsmaniaPrimary,
            unfocusedBorderColor = Color(0xFFD1D5DB),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = UsmaniaPrimary
        ),
        shape = RoundedCornerShape(8.dp),
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            keyboardController?.hide()
            focusManager.clearFocus()
        })
    )
}

@Composable
fun PromoHeroBanner(onClaimReward: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(UsmaniaPrimary, UsmaniaPrimaryContainer)
                )
            )
            .clickable { onClaimReward("FRESH20") }
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(UsmaniaSecondaryContainer)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("HOT PROMO", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                }
                Text("Usmania Launch Reward", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
            }
            Text(
                "Flat 20% Off All Items",
                style = HeadlineLg.copy(fontSize = 22.sp, color = Color.White)
            )
            Text(
                "Tap to apply code FRESH20 instantly inside your shopping cart basket.",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "CLAIM SAVINGS NOW →",
                fontSize = 12.sp,
                color = UsmaniaSecondaryContainer,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CategoryChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp)) // Pill style (100px roundedness)
            .background(if (isSelected) UsmaniaPrimary else Color(0xFFEBF5EE))
            .border(
                1.dp,
                if (isSelected) UsmaniaPrimary else Color(0xFFD1D5DB),
                RoundedCornerShape(100.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = LabelMd.copy(
                color = if (isSelected) Color.White else UsmaniaPrimary,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        )
    }
}

@Composable
fun ProductItemCard(
    product: Product,
    quantityInCart: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(16.dp), // Large item: 16px corner radius
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Pastel top box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(Color(android.graphics.Color.parseColor(product.colorHex)))
                    .padding(8.dp)
            ) {
                // Organic Tag
                if (product.isOrganic) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF007A33))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            "ORGANIC",
                            fontSize = 9.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Food Emoji illustration centered
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val emoji = when (product.id) {
                        "p1" -> "🍎"
                        "p2" -> "🥬"
                        "p3" -> "🥛"
                        "p4" -> "🍞"
                        "p5" -> "🍓"
                        "p6" -> "🥩"
                        "p7" -> "🥚"
                        "p8" -> "🥑"
                        else -> "🍊"
                    }
                    Text(emoji, fontSize = 48.sp)
                }
            }

            // Description & Interactive Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = UsmaniaOnBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${product.unit} • ${product.nutrition.split(",")[0]}",
                    style = BodySm.copy(fontSize = 11.sp, color = Color.Gray)
                )

                // Rating
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = UsmaniaSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        product.rating.toString(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = UsmaniaOnBackground
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Price display
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "$${product.finalPrice}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = UsmaniaPrimary
                    )
                    if (product.discountPercent > 0) {
                        Text(
                            text = "$${product.price}",
                            textDecoration = TextDecoration.LineThrough,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Specialized Quantity Selector horizontal bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF3F3F6))
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (quantityInCart > 0) {
                        IconButton(
                            onClick = onRemove,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        ) {
                            Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                        Text(
                            text = quantityInCart.toString(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UsmaniaOnBackground
                        )
                    } else {
                        Spacer(modifier = Modifier.width(28.dp))
                        Text(
                            text = "Add",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                    }

                    // Plus button utilizing Usmania Secondary (Gold/Yellow) to encourage adding items
                    IconButton(
                        onClick = onAdd,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(UsmaniaSecondary)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add Item",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptySearchState(query: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("🔍", fontSize = 48.sp)
        Text(
            text = "No Items Match \"$query\"",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = UsmaniaOnBackground
        )
        Text(
            text = "Try searching for crisp apples, dairy items, pastries or steaks.",
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun CartScreen(viewModel: RetailViewModel) {
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val appliedPromoCode by viewModel.appliedPromoCode.collectAsStateWithLifecycle()
    val summary by viewModel.cartSummary.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var promoInputState by remember { mutableStateOf("") }
    var showSuccessOrderDialog by remember { mutableStateOf(false) }
    var placedOrderSummary by remember { mutableStateOf<OrderEntity?>(null) }

    if (cartItems.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🛒", fontSize = 64.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Your Basket is Empty",
                style = HeadlineMd.copy(fontSize = 20.sp),
                color = UsmaniaOnBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Explore the marketplace and add items built on organic values.",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { viewModel.setActiveTab("Home") },
                colors = ButtonDefaults.buttonColors(containerColor = UsmaniaPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Start Shopping", fontWeight = FontWeight.Bold)
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "My Shopping Cart",
                        style = HeadlineLg.copy(fontSize = 26.sp, color = UsmaniaPrimary)
                    )
                }

                // Transactional List
                items(cartItems) { item ->
                    CartItemRow(
                        item = item,
                        onAdd = { viewModel.addToCartEntity(item) },
                        onRemove = { viewModel.subtractFromCartEntity(item) },
                        onDelete = { viewModel.removeFromCart(item.id) }
                    )
                    Divider(color = Color(0xFFE2E2E5), thickness = 1.dp)
                }

                // Promocodes widget
                item {
                    PromoCodeWidget(
                        value = promoInputState,
                        onValueChange = { promoInputState = it },
                        appliedPromo = appliedPromoCode,
                        onApply = {
                            val success = viewModel.applyPromo(promoInputState)
                            if (success) {
                                Toast.makeText(context, "Slick coupon applied: 20% discount!", Toast.LENGTH_SHORT).show()
                                promoInputState = ""
                            } else {
                                Toast.makeText(context, "Invalid promotion code.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onClear = { viewModel.clearPromo() }
                    )
                }

                // Subtotals
                item {
                    CostSummaryCard(
                        itemsTotal = summary.first,
                        deliveryFee = if (summary.first > 0) 2.99 else 0.0,
                        discount = if (appliedPromoCode == "FRESH20") Math.round(summary.first * 0.2 * 100.0) / 100.0 else 0.0,
                        onPlaceOrder = {
                            placedOrderSummary = OrderEntity(
                                id = "USM-SIMULATED",
                                timestamp = System.currentTimeMillis(),
                                totalAmount = summary.second,
                                itemsSummary = cartItems.joinToString(", ") { "${it.name} x${it.quantity}" },
                                status = "CONFIRMED",
                                pointsEarned = (summary.second * 10).toInt()
                            )
                            viewModel.placeOrder()
                            showSuccessOrderDialog = true
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }

            // Absolute overlays / Backdrop Blur checkout confirmation (Level 3 Modal details)
            if (showSuccessOrderDialog) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)) // semi transparent overlay
                        .blur(if (showSuccessOrderDialog) 4.dp else 0.dp) // Blur indicator
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .testTag("checkout_success_sheet"),
                        shape = RoundedCornerShape(24.dp), // XL element 24px roundedness
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text("🎉", fontSize = 54.sp)
                            Text(
                                "Purchase Complete!",
                                style = HeadlineMd.copy(fontSize = 22.sp, color = UsmaniaPrimary)
                            )
                            Text(
                                "Your basket checkout succeeded. We have dispatched Usmania Fresh delivery trackers.",
                                textAlign = TextAlign.Center,
                                fontSize = 14.sp,
                                color = Color.Gray
                            )

                            // Summary receipts block
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF3F3F6))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "Loyalty Reward Program",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF7C5800)
                                )
                                Text(
                                    "This order earned you ${(placedOrderSummary?.pointsEarned ?: 50)} Club points!",
                                    fontSize = 12.sp,
                                    color = Color.Black
                                )
                            }

                            Button(
                                onClick = {
                                    showSuccessOrderDialog = false
                                    viewModel.setActiveTab("Tracker")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = UsmaniaPrimary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Live Track Delivery", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(
    item: CartItemEntity,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val emoji = when (item.id) {
            "p1" -> "🍎"
            "p2" -> "🥬"
            "p3" -> "🥛"
            "p4" -> "🍞"
            "p5" -> "🍓"
            "p6" -> "🥩"
            "p7" -> "🥚"
            "p8" -> "🥑"
            else -> "🍊"
        }

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(android.graphics.Color.parseColor(item.imageName))),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 24.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                Text(
                    item.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = UsmaniaOnBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "$${item.price} / ${item.unit}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rounded horizontal state changer
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF3F3F6))
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                    Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Text(item.quantity.toString(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                IconButton(
                    onClick = onAdd,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(UsmaniaSecondary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
            }
        }
    }
}

@Composable
fun PromoCodeWidget(
    value: String,
    onValueChange: (String) -> Unit,
    appliedPromo: String?,
    onApply: () -> Unit,
    onClear: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E2E5))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Coupon & Promotions", fontWeight = FontWeight.Bold, fontSize = 14.sp)

            if (appliedPromo == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Code FRESH20", fontSize = 13.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = UsmaniaPrimary,
                            unfocusedBorderColor = Color(0xFFD1D5DB)
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                    Button(
                        onClick = onApply,
                        colors = ButtonDefaults.buttonColors(containerColor = UsmaniaPrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Apply")
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFEBF5EE))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = UsmaniaPrimary)
                        Text("Coupon: **$appliedPromo** active (20% Off)", fontSize = 13.sp, color = UsmaniaPrimary, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onClear) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun CostSummaryCard(
    itemsTotal: Double,
    deliveryFee: Double,
    discount: Double,
    onPlaceOrder: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Order Pricing Details", fontWeight = FontWeight.Bold, style = HeadlineMd.copy(fontSize = 16.sp))

            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Item Basket Total", style = BodySm, color = Color.Gray)
                Text("$${itemsTotal}", fontWeight = FontWeight.Bold, style = BodySm)
            }

            if (discount > 0) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Promotion Savings", style = BodySm, color = UsmaniaPrimary)
                    Text("-$${discount}", fontWeight = FontWeight.Bold, style = BodySm, color = UsmaniaPrimary)
                }
            }

            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Usmania Dispatch Fee", style = BodySm, color = Color.Gray)
                Text("$${deliveryFee}", fontWeight = FontWeight.Bold, style = BodySm)
            }

            Divider(color = Color(0xFFE2E2E5))

            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Estimated Total Due", fontWeight = FontWeight.Bold, style = BodyMd)
                val totalDue = Math.round((itemsTotal - discount + deliveryFee) * 100.0) / 100.0
                Text("$${totalDue}", fontWeight = FontWeight.Bold, style = BodyLg, color = UsmaniaPrimary)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onPlaceOrder,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_checkout_button"),
                colors = ButtonDefaults.buttonColors(containerColor = UsmaniaPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Place Order & Earn Loyalty", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun TrackerScreen(viewModel: RetailViewModel) {
    val liveOrder by viewModel.currentTrackingOrder.collectAsStateWithLifecycle(initialValue = null)

    if (liveOrder == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🚚", fontSize = 64.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "No Dispatch Tracking",
                style = HeadlineMd.copy(fontSize = 20.sp),
                color = UsmaniaOnBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "When you place an order, live dispatch timeline updates will post here in real-time.",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { viewModel.setActiveTab("Home") },
                colors = ButtonDefaults.buttonColors(containerColor = UsmaniaPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Explore Products", fontWeight = FontWeight.Bold)
            }
        }
    } else {
        val order = liveOrder!!
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Delivery Dispatch",
                    style = HeadlineLg.copy(fontSize = 26.sp, color = UsmaniaPrimary)
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("ORDER ID", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                            Text(order.id, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = UsmaniaPrimary)
                        }

                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Dispatch Speed", fontSize = 12.sp, color = Color.Gray)
                            Text("Usmania Standard Express", fontWeight = FontWeight.Medium, fontSize = 12.sp)
                        }

                        Divider(color = Color(0xFFE2E2E5))

                        Text("Deliver Products Details", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(order.itemsSummary, fontSize = 13.sp, color = Color.DarkGray)
                        Text("Paid Value: **$${order.totalAmount}**", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Real-Time Timeline", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                        TimelineStage(
                            stageName = "Order Placed & Certified",
                            description = "Success checkout verified",
                            isFinished = true,
                            isActive = order.status == "CONFIRMED"
                        )
                        TimelineStage(
                            stageName = "Carefully Assembling Basket",
                            description = "Our organic experts are packing fresh batches",
                            isFinished = order.status != "CONFIRMED",
                            isActive = order.status == "PACKING"
                        )
                        TimelineStage(
                            stageName = "Out for Delivery Dispatch",
                            description = "Usmania Express rider heading to your coordinate",
                            isFinished = order.status == "OUT_FOR_DELIVERY" || order.status == "DELIVERED",
                            isActive = order.status == "OUT_FOR_DELIVERY"
                        )
                        TimelineStage(
                            stageName = "Successfully Handed Over",
                            description = "Enjoy fresh healthy batches!",
                            isFinished = order.status == "DELIVERED",
                            isActive = order.status == "DELIVERED"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineStage(
    stageName: String,
    description: String,
    isFinished: Boolean,
    isActive: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        if (isActive) UsmaniaSecondary
                        else if (isFinished) UsmaniaPrimary
                        else Color.LightGray
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isFinished && !isActive) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                } else {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color.White))
                }
            }
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(30.dp)
                    .background(if (isFinished) UsmaniaPrimary else Color.LightGray)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stageName,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (isActive) UsmaniaSecondary else if (isFinished) UsmaniaPrimary else Color.Gray
            )
            Text(
                text = description,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun ClubScreen(viewModel: RetailViewModel) {
    val loyaltyPoints by viewModel.loyaltyPoints.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()

    val nextTierPoints = 1000
    val progress = loyaltyPoints.toFloat() / nextTierPoints.toFloat()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Loyalty & Rewards",
                style = HeadlineLg.copy(fontSize = 26.sp, color = UsmaniaPrimary)
            )
        }

        // Tier Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp), // XL element 24px
                colors = CardDefaults.cardColors(containerColor = UsmaniaPrimary)
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Usmania Club Bronze Certificate", fontSize = 12.sp, color = Color.White.copy(0.7f), fontWeight = FontWeight.Bold)
                    Text("Bronze Level Status", style = HeadlineLg.copy(color = Color.White, fontSize = 24.sp))

                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Current Balance:", fontSize = 13.sp, color = Color.White.copy(0.81f))
                        Text("$loyaltyPoints Units Points", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = UsmaniaSecondaryContainer)
                    }

                    LinearProgressIndicator(
                        progress = progress.coerceIn(0f, 1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = UsmaniaSecondary,
                        trackColor = Color.White.copy(alpha = 0.2f)
                    )

                    Text(
                        "Collect ${nextTierPoints - loyaltyPoints} more points to reach premium Silver Silver tier bounds!",
                        fontSize = 12.sp,
                        color = Color.White.copy(0.7f)
                    )
                }
            }
        }

        // Coupon Rewards redeemable Section
        item {
            Text("Reclaimable Coupons", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                RewardCouponCard(
                    title = "FRESH20",
                    subtitle = "20% Discount",
                    isClaimed = true,
                    modifier = Modifier.weight(1f)
                )

                RewardCouponCard(
                    title = "LOYAL50",
                    subtitle = "$5 Off Organic",
                    isClaimed = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Transaction/Order History
        item {
            Text("Purchase Orders Log", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        if (orders.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No order history records.", fontSize = 13.sp, color = Color.Gray)
                }
            }
        } else {
            items(orders) { order ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectOrderForTracking(order.id) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E2E5))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(order.id, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(order.itemsSummary, textDecoration = TextDecoration.None, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.width(200.dp))
                            Text("Earned: +${order.pointsEarned} PTS", color = Color(0xFF7C5800), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "$${order.totalAmount}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = UsmaniaPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        when (order.status) {
                                            "DELIVERED" -> Color(0xFFEBF5EE)
                                            else -> Color(0xFFFEF3C7)
                                        }
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    order.status,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (order.status) {
                                        "DELIVERED" -> UsmaniaPrimary
                                        else -> Color(0xFF7C5800)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun RewardCouponCard(
    title: String,
    subtitle: String,
    isClaimed: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E2E5))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isClaimed) Color(0xFFEBF5EE) else Color(0xFFFFB800).copy(0.15f))
                    .padding(8.dp)
            ) {
                Text(if (isClaimed) "✅" else "🎁", fontSize = 18.sp)
            }
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = UsmaniaPrimary)
            Text(subtitle, fontSize = 11.sp, color = Color.Gray)
            Text(
                if (isClaimed) "Active & Usable" else "Unlocked at 500 PTS",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isClaimed) UsmaniaPrimary else Color.Gray
            )
        }
    }
}
