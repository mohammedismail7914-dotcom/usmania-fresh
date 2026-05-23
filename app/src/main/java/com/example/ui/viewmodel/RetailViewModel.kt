package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class RetailViewModel(
    private val cartDao: CartDao,
    private val orderDao: OrderDao
) : ViewModel() {

    // States
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _activeTab = MutableStateFlow("Home") // Home, Cart, Club, Tracker
    val activeTab = _activeTab.asStateFlow()

    private val _appliedPromoCode = MutableStateFlow<String?>(null)
    val appliedPromoCode = _appliedPromoCode.asStateFlow()

    private val _currentTrackingOrderId = MutableStateFlow<String?>(null)
    val currentTrackingOrderId = _currentTrackingOrderId.asStateFlow()

    private val _loyaltyPoints = MutableStateFlow(450)
    val loyaltyPoints = _loyaltyPoints.asStateFlow()

    // Database Flows
    val cartItems: StateFlow<List<CartItemEntity>> = cartDao.getAllCartItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = orderDao.getAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Live order tracking flow
    val currentTrackingOrder: Flow<OrderEntity?> = combine(orders, _currentTrackingOrderId) { orderList, orderId ->
        if (orderId == null) null else orderList.find { it.id == orderId }
    }

    // Calculations
    val cartSummary = cartItems.map { list ->
        val itemAmount = list.sumOf { it.price * it.quantity }
        val roundedItemAmount = Math.round(itemAmount * 100.0) / 100.0
        val deliveryFee = if (roundedItemAmount > 0) 2.99 else 0.0
        val subtotal = roundedItemAmount + deliveryFee
        roundedItemAmount to subtotal
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0 to 0.0)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setActiveTab(tab: String) {
        _activeTab.value = tab
    }

    fun addToCart(product: Product) {
        viewModelScope.launch {
            val existing = cartItems.value.find { it.id == product.id }
            if (existing != null) {
                cartDao.updateCartItem(existing.copy(quantity = existing.quantity + 1))
            } else {
                cartDao.insertCartItem(
                    CartItemEntity(
                        id = product.id,
                        name = product.name,
                        category = product.category,
                        price = product.finalPrice,
                        unit = product.unit,
                        isOrganic = product.isOrganic,
                        imageName = product.colorHex, // Color hex represents visual decoration
                        quantity = 1
                    )
                )
            }
        }
    }

    fun subtractFromCart(product: Product) {
        viewModelScope.launch {
            val existing = cartItems.value.find { it.id == product.id } ?: return@launch
            if (existing.quantity > 1) {
                cartDao.updateCartItem(existing.copy(quantity = existing.quantity - 1))
            } else {
                cartDao.deleteCartItem(existing.id)
            }
        }
    }

    fun subtractFromCartEntity(item: CartItemEntity) {
        viewModelScope.launch {
            if (item.quantity > 1) {
                cartDao.updateCartItem(item.copy(quantity = item.quantity - 1))
            } else {
                cartDao.deleteCartItem(item.id)
            }
        }
    }

    fun addToCartEntity(item: CartItemEntity) {
        viewModelScope.launch {
            cartDao.updateCartItem(item.copy(quantity = item.quantity + 1))
        }
    }

    fun removeFromCart(id: String) {
        viewModelScope.launch {
            cartDao.deleteCartItem(id)
        }
    }

    fun applyPromo(code: String): Boolean {
        return if (code.trim().equals("FRESH20", ignoreCase = true)) {
            _appliedPromoCode.value = "FRESH20"
            true
        } else {
            false
        }
    }

    fun clearPromo() {
        _appliedPromoCode.value = null
    }

    fun selectOrderForTracking(orderId: String) {
        _currentTrackingOrderId.value = orderId
        _activeTab.value = "Tracker"
    }

    fun placeOrder() {
        val currentItems = cartItems.value
        if (currentItems.isEmpty()) return

        val originalSum = currentItems.sumOf { it.price * it.quantity }
        val discount = if (_appliedPromoCode.value == "FRESH20") originalSum * 0.2 else 0.0
        val finalAmount = Math.round((originalSum - discount + 2.99) * 100.0) / 100.0

        val summary = currentItems.joinToString(", ") { "${it.name} x${it.quantity}" }
        val points = (finalAmount * 10).toInt()

        val order = OrderEntity(
            id = "USM-" + UUID.randomUUID().toString().substring(0, 8).uppercase(),
            timestamp = System.currentTimeMillis(),
            totalAmount = finalAmount,
            itemsSummary = summary,
            status = "CONFIRMED",
            pointsEarned = points
        )

        viewModelScope.launch {
            orderDao.insertOrder(order)
            _loyaltyPoints.value += points
            cartDao.clearCart()
            _appliedPromoCode.value = null
            _currentTrackingOrderId.value = order.id
            _activeTab.value = "Tracker"

            // Simulate Live tracker progression!
            simulateDelivery(order.id)
        }
    }

    private fun simulateDelivery(orderId: String) {
        viewModelScope.launch {
            delay(4000)
            orderDao.updateOrderStatus(orderId, "PACKING")
            delay(5000)
            orderDao.updateOrderStatus(orderId, "OUT_FOR_DELIVERY")
            delay(6000)
            orderDao.updateOrderStatus(orderId, "DELIVERED")
        }
    }

    companion object {
        fun provideFactory(cartDao: CartDao, orderDao: OrderDao): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RetailViewModel(cartDao, orderDao) as T
                }
            }
    }
}
