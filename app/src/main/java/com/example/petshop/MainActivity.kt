package com.example.petshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.petshop.feature.auth.ForgotPasswordDialog
import com.example.petshop.feature.auth.LoginScreen
import com.example.petshop.feature.auth.RegisterScreen
import com.example.petshop.feature.brand.OfficialBrandsScreen
import com.example.petshop.feature.category.CategoryProductListScreen
import com.example.petshop.feature.category.CategoryScreen
import com.example.petshop.feature.flashsale.FlashSaleScreen
import com.example.petshop.feature.home.HomeScreen
import com.example.petshop.feature.onboarding.OnboardingScreen
import com.example.petshop.feature.splash.SplashScreen
import com.example.petshop.feature.voucher.VoucherCenterScreen
import com.example.petshop.feature.cart.CartScreen
import com.example.petshop.feature.cart.VoucherPetPointsScreen
import com.example.petshop.feature.checkout.OrderSuccessScreen
import com.example.petshop.feature.checkout.PaymentMethodScreen
import com.example.petshop.feature.checkout.ShippingAddressScreen
import com.example.petshop.feature.product.ProductDetailScreen
import com.example.petshop.feature.cart.CartViewModel
import com.example.petshop.feature.checkout.CheckoutViewModel
import com.example.petshop.feature.search.CameraScanScreen
import com.example.petshop.ui.components.QuickAddVariantBottomSheet
import com.google.firebase.auth.FirebaseAuth
import com.example.petshop.feature.search.ImageSearchResultScreen
import com.example.petshop.feature.search.SearchHistoryScreen
import com.example.petshop.feature.ai.AiChatScreen
import com.example.petshop.feature.wishlist.WishlistScreen
import com.example.petshop.feature.wishlist.WishlistViewModel
import androidx.compose.runtime.collectAsState
import com.example.petshop.feature.profile.CaNhanScreen
import com.example.petshop.feature.profile.ChinhSuaHoSoScreen
import com.example.petshop.feature.profile.SoDiaChiScreen
import com.example.petshop.feature.profile.ThemDiaChiScreen
import com.example.petshop.feature.profile.SuaDiaChiScreen
import com.example.petshop.feature.profile.DoiMatKhauScreen
import com.example.petshop.feature.profile.ChiTietBossScreen
import com.example.petshop.feature.profile.ChinhSuaBossScreen
import com.example.petshop.feature.profile.DanhSachBossScreen
import com.example.petshop.feature.profile.ThemBossScreen
import com.example.petshop.feature.profile.ViPetPointsScreen
import com.example.petshop.feature.profile.LichSuPetPointsScreen
import com.example.petshop.feature.profile.TrungTamTroGiupScreen
import com.example.petshop.feature.profile.CaiDatThongBaoScreen
import com.example.petshop.feature.profile.NgonNguGiaoDienScreen
import com.example.petshop.feature.profile.BaoTriScreen
import com.example.petshop.feature.profile.NgoaiTuyenScreen
import com.example.petshop.feature.profile.ThongBaoScreen
import com.example.petshop.feature.profile.PhuongThucThanhToanScreen
import com.example.petshop.feature.ai.AiAssistantHubScreen
import com.example.petshop.feature.ai.ExpertConsultationChatScreen
import com.example.petshop.feature.order.AllOrdersScreen
import com.example.petshop.feature.order.PendingOrdersScreen
import com.example.petshop.feature.order.PreparingOrdersScreen
import com.example.petshop.feature.order.ShippingOrdersScreen
import com.example.petshop.feature.order.DeliveredOrdersScreen
import com.example.petshop.feature.order.ReviewsScreen
import com.example.petshop.feature.order.ReturnsScreen
import com.example.petshop.feature.order.CancelledOrdersScreen
import com.example.petshop.ui.theme.PetShopTheme



sealed class AppScreen {
    object Splash : AppScreen()
    object Onboarding : AppScreen()
    object Login : AppScreen()
    object Register : AppScreen()
    object Home : AppScreen()
    object FlashSale : AppScreen()
    object Voucher : AppScreen()
    object Brand : AppScreen()
    object Category : AppScreen()
    object CategoryProductList : AppScreen()
    object SearchHistory : AppScreen()
    object CameraScan : AppScreen()
    object ImageSearchResult : AppScreen()
    object ProductDetail : AppScreen()
    object Cart : AppScreen()
    object VoucherPetPoints : AppScreen()
    object ShippingAddress : AppScreen()
    object PaymentMethod : AppScreen()
    object OrderSuccess : AppScreen()
    object CaNhan : AppScreen()
    object Assistant : AppScreen()
    data class SupportChat(val initialQuery: String = "") : AppScreen()
    object Wishlist : AppScreen()
    object AiChat : AppScreen()
    object ChinhSuaHoSo : AppScreen()
    object SoDiaChi : AppScreen()
    object ThemDiaChi : AppScreen()
    data class SuaDiaChi(val addressId: String) : AppScreen()
    object DoiMatKhau : AppScreen()
    object ChiTietBoss : AppScreen()
    object ChinhSuaBoss : AppScreen()
    object DanhSachBoss : AppScreen()
    object ThemBoss : AppScreen()
    object ViPetPoints : AppScreen()
    object LichSuPetPoints : AppScreen()
    object TrungTamTroGiup : AppScreen()
    object CaiDatThongBao : AppScreen()
    object NgonNguGiaoDien : AppScreen()
    object BaoTri : AppScreen()
    object NgoaiTuyen : AppScreen()
    object ThongBao : AppScreen()
    object PhuongThucThanhToan : AppScreen()
    object AllOrders : AppScreen()
    object PendingOrders : AppScreen()
    object PreparingOrders : AppScreen()
    object ShippingOrders : AppScreen()
    object DeliveredOrders : AppScreen()
    object ReviewsOrders : AppScreen()
    object ReturnsOrders : AppScreen()
    object CancelledOrders : AppScreen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PetShopTheme {
                var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Splash) }
                var showForgotPasswordDialog by remember { mutableStateOf(false) }
                var activeCategoryTitle by remember { mutableStateOf("Đồ Dùng & Thức Ăn Cho Chó") }
                var activeSearchQuery by remember { mutableStateOf("hạt cho chó") }
                var selectedProduct by remember { mutableStateOf<com.example.petshop.data.model.Product?>(null) }
                var quickAddProduct by remember { mutableStateOf<com.example.petshop.data.model.Product?>(null) }
                var productDetailOrigin by remember { mutableStateOf<AppScreen>(AppScreen.Home) }
                var categoryProductListOrigin by remember { mutableStateOf<AppScreen>(AppScreen.Home) }
                var addressReturnScreen by remember { mutableStateOf<AppScreen>(AppScreen.SoDiaChi) }
                val cartViewModel: CartViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                val checkoutViewModel: CheckoutViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                val wishlistViewModel: WishlistViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                val favoritedIds by wishlistViewModel.danhSachMaYeuThich.collectAsState()
                var aiChatInitialPrompt by remember { mutableStateOf("") }
                var selectedPetId by remember { mutableStateOf("") }

                val checkAuthAndProceed: (() -> Unit) -> Unit = { action ->
                    if (FirebaseAuth.getInstance().currentUser == null) {
                        currentScreen = AppScreen.Login
                    } else {
                        action()
                    }
                }

                val navigateToOrderTab: (String) -> Unit = { tabName ->
                    when (tabName) {
                        "Tất cả" -> currentScreen = AppScreen.AllOrders
                        "Chờ xác nhận", "Chờ duyệt" -> currentScreen = AppScreen.PendingOrders
                        "Chờ lấy hàng", "Đang chuẩn bị" -> currentScreen = AppScreen.PreparingOrders
                        "Chờ giao hàng", "Đang giao" -> currentScreen = AppScreen.ShippingOrders
                        "Đã giao" -> currentScreen = AppScreen.DeliveredOrders
                        "Đánh giá" -> currentScreen = AppScreen.ReviewsOrders
                        "Trả hàng" -> currentScreen = AppScreen.ReturnsOrders
                        "Đã hủy" -> currentScreen = AppScreen.CancelledOrders
                        else -> currentScreen = AppScreen.AllOrders
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            is AppScreen.Splash -> {
                                SplashScreen(
                                    onNavigateToOnboarding = {
                                        currentScreen = AppScreen.Onboarding
                                    }
                                )
                            }
                            is AppScreen.Onboarding -> {
                                OnboardingScreen(
                                    onFinishOnboarding = {
                                        currentScreen = AppScreen.Home
                                    },
                                    onNavigateToLogin = {
                                        currentScreen = AppScreen.Login
                                    }
                                )
                            }
                            is AppScreen.Login -> {
                                LoginScreen(
                                    onNavigateToRegister = {
                                        currentScreen = AppScreen.Register
                                    },
                                    onNavigateToHome = {
                                        currentScreen = AppScreen.Home
                                    },
                                    onForgotPassword = {
                                        showForgotPasswordDialog = true
                                    }
                                )
                            }
                            is AppScreen.Register -> {
                                RegisterScreen(
                                    onNavigateToLogin = {
                                        currentScreen = AppScreen.Login
                                    },
                                    onNavigateToHome = {
                                        currentScreen = AppScreen.Home
                                    },
                                    onBack = {
                                        currentScreen = AppScreen.Login
                                    }
                                )
                            }
                            is AppScreen.Home -> {
                                HomeScreen(
                                    onNavigateToFlashSale = {
                                        currentScreen = AppScreen.FlashSale
                                    },
                                    onNavigateToVoucher = {
                                        checkAuthAndProceed { currentScreen = AppScreen.Voucher }
                                    },
                                    onNavigateToCategory = {
                                        currentScreen = AppScreen.Category
                                    },
                                    onNavigateToBrand = {
                                        currentScreen = AppScreen.Brand
                                    },
                                    onNavigateToAssistant = {
                                        currentScreen = AppScreen.Assistant
                                    },
                                    onNavigateToCart = {
                                        checkAuthAndProceed { currentScreen = AppScreen.Cart }
                                    },
                                    onNavigateToProfile = {
                                        currentScreen = AppScreen.CaNhan
                                    },
                                    onNavigateToProductDetail = { prod ->
                                        selectedProduct = prod
                                        productDetailOrigin = AppScreen.Home
                                        currentScreen = AppScreen.ProductDetail
                                    },
                                    onNavigateToSearchHistory = {
                                        currentScreen = AppScreen.SearchHistory
                                    },
                                    onNavigateToCameraScan = {
                                        currentScreen = AppScreen.CameraScan
                                    },
                                    onNavigateToCategoryProductList = { categoryTitle ->
                                        activeCategoryTitle = categoryTitle
                                        categoryProductListOrigin = AppScreen.Home
                                        currentScreen = AppScreen.CategoryProductList
                                    },
                                    onNavigateToWishlist = {
                                        currentScreen = AppScreen.Wishlist
                                    },
                                    onAddToCart = { prod ->
                                        quickAddProduct = prod
                                    },
                                    danhSachMaYeuThich = favoritedIds,
                                    onFavoriteToggle = { prod ->
                                        wishlistViewModel.batTatYeuThich(prod.id)
                                    }
                                )
                            }
                            is AppScreen.FlashSale -> {
                                FlashSaleScreen(
                                    onBack = {
                                        currentScreen = AppScreen.Home
                                    },
                                    onProductClick = { prod ->
                                        selectedProduct = prod
                                        productDetailOrigin = AppScreen.FlashSale
                                        currentScreen = AppScreen.ProductDetail
                                    },
                                    onAddToCart = { prod ->
                                        quickAddProduct = prod
                                    }
                                )
                            }
                            is AppScreen.Voucher -> {
                                VoucherCenterScreen(
                                    onBack = {
                                        currentScreen = AppScreen.Home
                                    }
                                )
                            }
                            is AppScreen.Brand -> {
                                OfficialBrandsScreen(
                                    onBack = {
                                        currentScreen = AppScreen.Home
                                    }
                                )
                            }
                            is AppScreen.Category -> {
                                CategoryScreen(
                                    onNavigateToHome = {
                                        currentScreen = AppScreen.Home
                                    },
                                    onNavigateToCart = {
                                        checkAuthAndProceed { currentScreen = AppScreen.Cart }
                                    },
                                    onNavigateToCategoryProductList = { categoryTitle ->
                                        activeCategoryTitle = categoryTitle
                                        categoryProductListOrigin = AppScreen.Category
                                        currentScreen = AppScreen.CategoryProductList
                                    },
                                    onNavigateToProfile = {
                                        checkAuthAndProceed { currentScreen = AppScreen.CaNhan }
                                    },
                                    onNavigateToAssistant = {
                                        currentScreen = AppScreen.Assistant
                                    }
                                )
                            }
                            is AppScreen.CategoryProductList -> {
                                CategoryProductListScreen(
                                    categoryTitle = activeCategoryTitle,
                                    onBack = {
                                        currentScreen = categoryProductListOrigin
                                    },
                                    onProductClick = { prod ->
                                        selectedProduct = prod
                                        productDetailOrigin = AppScreen.CategoryProductList
                                        currentScreen = AppScreen.ProductDetail
                                    },
                                    onAddToCart = { prod ->
                                        quickAddProduct = prod
                                    }
                                )
                            }
                            is AppScreen.SearchHistory -> {
                                SearchHistoryScreen(
                                    onBack = { currentScreen = AppScreen.Home },
                                    onNavigateToCameraScan = { currentScreen = AppScreen.CameraScan },
                                    onProductClick = { prod ->
                                        selectedProduct = prod
                                        productDetailOrigin = AppScreen.SearchHistory
                                        currentScreen = AppScreen.ProductDetail
                                    },
                                    onAddToCart = { prod ->
                                        quickAddProduct = prod
                                    }
                                )
                            }
                            is AppScreen.CameraScan -> {
                                CameraScanScreen(
                                    onBack = { currentScreen = AppScreen.SearchHistory },
                                    onClose = { currentScreen = AppScreen.Home },
                                    onNavigateToHistory = { currentScreen = AppScreen.SearchHistory },
                                    onCapture = { currentScreen = AppScreen.ImageSearchResult }
                                )
                            }
                            is AppScreen.ImageSearchResult -> {
                                ImageSearchResultScreen(
                                    searchQuery = activeSearchQuery,
                                    onBack = { currentScreen = AppScreen.SearchHistory },
                                    onNavigateToCameraScan = { currentScreen = AppScreen.CameraScan },
                                    onNavigateToCart = { checkAuthAndProceed { currentScreen = AppScreen.Cart } },
                                    onNavigateToProfile = { checkAuthAndProceed { currentScreen = AppScreen.CaNhan } },
                                    onProductClick = { prod ->
                                        selectedProduct = prod
                                        productDetailOrigin = AppScreen.ImageSearchResult
                                        currentScreen = AppScreen.ProductDetail
                                    },
                                    onAddToCart = { prod ->
                                        cartViewModel.addToCart(prod)
                                        android.widget.Toast.makeText(this@MainActivity, "Đã thêm vào giỏ hàng", android.widget.Toast.LENGTH_SHORT).show()
                                    },
                                    danhSachMaYeuThich = favoritedIds,
                                    onFavoriteToggle = { prod ->
                                        wishlistViewModel.batTatYeuThich(prod.id)
                                    }
                                )
                            }
                            is AppScreen.ProductDetail -> {
                                ProductDetailScreen(
                                    product = selectedProduct,
                                    isFavorite = selectedProduct != null && favoritedIds.contains(selectedProduct!!.id),
                                    onFavoriteToggle = {
                                        if (selectedProduct != null) {
                                            wishlistViewModel.batTatYeuThich(selectedProduct!!.id)
                                        }
                                    },
                                    onBack = {
                                        currentScreen = productDetailOrigin
                                    },
                                    onNavigateToCart = {
                                        checkAuthAndProceed { currentScreen = AppScreen.Cart }
                                    },
                                    onAddToCart = { prod, qty, variant ->
                                        checkAuthAndProceed {
                                            cartViewModel.addToCart(prod, qty, variant)
                                        }
                                    },
                                    onBuyNow = { prod, qty, variant ->
                                        checkAuthAndProceed {
                                            cartViewModel.addToCart(prod, qty, variant)
                                            checkoutViewModel.setDirectBuyNow(prod, qty, variant)
                                            currentScreen = AppScreen.ShippingAddress
                                        }
                                    }
                                )
                            }
                            is AppScreen.Cart -> {
                                CartScreen(
                                    onBack = { currentScreen = AppScreen.Home },
                                    onNavigateToVoucherSelect = { currentScreen = AppScreen.VoucherPetPoints },
                                    onNavigateToCheckout = { selectedItems ->
                                        checkoutViewModel.setCartCheckout(selectedItems)
                                        checkoutViewModel.selectedVoucherDiscount = cartViewModel.selectedVoucherDiscount
                                        checkoutViewModel.selectedVoucherMinOrder = cartViewModel.selectedVoucherMinOrder
                                        checkoutViewModel.isUsePoints = cartViewModel.isUsePoints
                                        currentScreen = AppScreen.ShippingAddress
                                    },
                                    viewModel = cartViewModel,
                                    checkoutViewModel = checkoutViewModel
                                )
                            }
                            is AppScreen.VoucherPetPoints -> {
                                VoucherPetPointsScreen(
                                    onBack = { currentScreen = AppScreen.Cart },
                                    onConfirm = {
                                        checkoutViewModel.selectedVoucherDiscount = cartViewModel.selectedVoucherDiscount
                                        checkoutViewModel.selectedVoucherMinOrder = cartViewModel.selectedVoucherMinOrder
                                        checkoutViewModel.isUsePoints = cartViewModel.isUsePoints
                                        currentScreen = AppScreen.Cart
                                    },
                                    cartViewModel = cartViewModel,
                                    checkoutViewModel = checkoutViewModel
                                )
                            }
                            is AppScreen.ShippingAddress -> {
                                ShippingAddressScreen(
                                    onBack = { currentScreen = AppScreen.Cart },
                                    onContinueToPayment = { currentScreen = AppScreen.PaymentMethod },
                                    onNavigateToAddAddress = {
                                        addressReturnScreen = AppScreen.ShippingAddress
                                        currentScreen = AppScreen.ThemDiaChi
                                    },
                                    onNavigateToEditAddress = { id ->
                                        addressReturnScreen = AppScreen.ShippingAddress
                                        currentScreen = AppScreen.SuaDiaChi(id)
                                    }
                                )
                            }
                            is AppScreen.PaymentMethod -> {
                                val context = androidx.compose.ui.platform.LocalContext.current
                                PaymentMethodScreen(
                                    onBack = { currentScreen = AppScreen.ShippingAddress },
                                    onPlaceOrder = {
                                        checkoutViewModel.placeOrder(
                                            onSuccess = { _ ->
                                                currentScreen = AppScreen.OrderSuccess
                                            },
                                            onError = { err ->
                                                android.widget.Toast.makeText(context, "Lỗi đặt hàng: $err", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                                )
                            }
                            is AppScreen.OrderSuccess -> {
                                OrderSuccessScreen(
                                    onBack = { currentScreen = AppScreen.Home },
                                    onNavigateToHome = { currentScreen = AppScreen.Home },
                                    onNavigateToProfile = { currentScreen = AppScreen.CaNhan },
                                    onTrackOrder = { currentScreen = AppScreen.PendingOrders },
                                    viewModel = checkoutViewModel
                                )
                            }
                            is AppScreen.CaNhan -> {
                                CaNhanScreen(
                                    onNavigateToEditProfile = {
                                        currentScreen = AppScreen.ChinhSuaHoSo
                                    },
                                    onNavigateToAddressBook = {
                                        currentScreen = AppScreen.SoDiaChi
                                    },
                                    onNavigateToChangePassword = {
                                        currentScreen = AppScreen.DoiMatKhau
                                    },
                                    onNavigateToPetDetail = {
                                        currentScreen = AppScreen.ChiTietBoss
                                    },
                                    onNavigateToPetList = {
                                        currentScreen = AppScreen.DanhSachBoss
                                    },
                                    onNavigateToPetPoints = {
                                        currentScreen = AppScreen.ViPetPoints
                                    },
                                    onNavigateToHelpCenter = {
                                        currentScreen = AppScreen.TrungTamTroGiup
                                    },
                                    onNavigateToNotificationSettings = {
                                        currentScreen = AppScreen.CaiDatThongBao
                                    },
                                    onNavigateToLanguageAppearance = {
                                        currentScreen = AppScreen.NgonNguGiaoDien
                                    },
                                    onNavigateToNotifications = {
                                        currentScreen = AppScreen.ThongBao
                                    },
                                    onNavigateToPaymentMethods = {
                                        currentScreen = AppScreen.PhuongThucThanhToan
                                    },
                                    onNavigateToAllOrders = {
                                        currentScreen = AppScreen.AllOrders
                                    },
                                    onNavigateToPendingOrders = {
                                        currentScreen = AppScreen.PendingOrders
                                    },
                                    onNavigateToPreparingOrders = {
                                        currentScreen = AppScreen.PreparingOrders
                                    },
                                    onNavigateToShippingOrders = {
                                        currentScreen = AppScreen.ShippingOrders
                                    },
                                    onNavigateToReviews = {
                                        currentScreen = AppScreen.ReviewsOrders
                                    },
                                    onNavigateToReturns = {
                                        currentScreen = AppScreen.ReturnsOrders
                                    },
                                    onNavigateToHome = {
                                        currentScreen = AppScreen.Home
                                    },
                                    onNavigateToCategory = {
                                        currentScreen = AppScreen.Category
                                    },
                                    onNavigateToAssistant = {
                                        currentScreen = AppScreen.Assistant
                                    },
                                    onLogout = {
                                        currentScreen = AppScreen.Login
                                    },
                                    onNavigateToLogin = {
                                        currentScreen = AppScreen.Login
                                    },
                                    onNavigateToRegister = {
                                        currentScreen = AppScreen.Register
                                    }
                                )
                            }
                            is AppScreen.Assistant -> {
                                AiAssistantHubScreen(
                                    onBack = { currentScreen = AppScreen.Home },
                                    onNavigateToHome = { currentScreen = AppScreen.Home },
                                    onNavigateToCategory = { currentScreen = AppScreen.Category },
                                    onNavigateToChat = { prompt ->
                                        aiChatInitialPrompt = prompt
                                        currentScreen = AppScreen.AiChat
                                    },
                                    onNavigateToProfile = { checkAuthAndProceed { currentScreen = AppScreen.CaNhan } },
                                    onNavigateToNotification = { currentScreen = AppScreen.ThongBao }
                                )
                            }
                            is AppScreen.AiChat -> {
                                AiChatScreen(
                                    initialPrompt = aiChatInitialPrompt,
                                    onBack = { currentScreen = AppScreen.Assistant },
                                    onNavigateToProductDetail = { prodId ->
                                        val foundProd = com.example.petshop.data.model.sampleProducts.find { it.id == prodId }
                                        if (foundProd != null) {
                                            selectedProduct = foundProd
                                            productDetailOrigin = AppScreen.AiChat
                                            currentScreen = AppScreen.ProductDetail
                                        }
                                    },
                                    onAddToCart = { prodId ->
                                        val foundProd = com.example.petshop.data.model.sampleProducts.find { it.id == prodId }
                                        if (foundProd != null) {
                                            cartViewModel.addToCart(foundProd)
                                        }
                                    }
                                )
                            }
                            is AppScreen.Wishlist -> {
                                WishlistScreen(
                                    onBack = { currentScreen = AppScreen.Home },
                                    onNavigateToCart = { currentScreen = AppScreen.Cart },
                                    onNavigateToSearch = { currentScreen = AppScreen.SearchHistory },
                                    onNavigateToProfile = { checkAuthAndProceed { currentScreen = AppScreen.CaNhan } },
                                    onNavigateToProductDetail = { prod ->
                                        selectedProduct = prod
                                        productDetailOrigin = AppScreen.Wishlist
                                        currentScreen = AppScreen.ProductDetail
                                    },
                                    onAddToCart = { prod ->
                                        cartViewModel.addToCart(prod)
                                    },
                                    wishlistViewModel = wishlistViewModel
                                )
                            }
                            is AppScreen.AllOrders -> {
                                AllOrdersScreen(
                                    onBack = { currentScreen = AppScreen.CaNhan },
                                    onNavigateToTab = navigateToOrderTab,
                                    onNavigateToChat = { currentScreen = AppScreen.SupportChat("") }
                                )
                            }
                            is AppScreen.PendingOrders -> {
                                PendingOrdersScreen(
                                    onBack = { currentScreen = AppScreen.CaNhan },
                                    onNavigateToTab = navigateToOrderTab
                                )
                            }
                            is AppScreen.PreparingOrders -> {
                                PreparingOrdersScreen(
                                    onBack = { currentScreen = AppScreen.CaNhan },
                                    onNavigateToTab = navigateToOrderTab,
                                    onNavigateToChat = { currentScreen = AppScreen.SupportChat("") }
                                )
                            }
                            is AppScreen.ShippingOrders -> {
                                ShippingOrdersScreen(
                                    onBack = { currentScreen = AppScreen.CaNhan },
                                    onNavigateToTab = navigateToOrderTab
                                )
                            }
                            is AppScreen.DeliveredOrders -> {
                                DeliveredOrdersScreen(
                                    onBack = { currentScreen = AppScreen.CaNhan },
                                    onNavigateToTab = navigateToOrderTab
                                )
                            }
                            is AppScreen.ReviewsOrders -> {
                                ReviewsScreen(
                                    onBack = { currentScreen = AppScreen.CaNhan },
                                    onNavigateToTab = navigateToOrderTab
                                )
                            }
                            is AppScreen.ReturnsOrders -> {
                                ReturnsScreen(
                                    onBack = { currentScreen = AppScreen.CaNhan },
                                    onNavigateToTab = navigateToOrderTab
                                )
                            }
                            is AppScreen.CancelledOrders -> {
                                CancelledOrdersScreen(
                                    onBack = { currentScreen = AppScreen.CaNhan },
                                    onNavigateToTab = navigateToOrderTab
                                )
                            }
                            is AppScreen.ChinhSuaHoSo -> {
                                ChinhSuaHoSoScreen(
                                    onBack = {
                                        currentScreen = AppScreen.CaNhan
                                    },
                                    onSaveSuccess = {
                                        currentScreen = AppScreen.CaNhan
                                    }
                                )
                            }
                            is AppScreen.SoDiaChi -> {
                                SoDiaChiScreen(
                                    onBack = {
                                        currentScreen = AppScreen.CaNhan
                                    },
                                    onNavigateToAddAddress = {
                                        addressReturnScreen = AppScreen.SoDiaChi
                                        currentScreen = AppScreen.ThemDiaChi
                                    },
                                    onNavigateToEditAddress = { id ->
                                        addressReturnScreen = AppScreen.SoDiaChi
                                        currentScreen = AppScreen.SuaDiaChi(id)
                                    }
                                )
                            }
                            is AppScreen.ThemDiaChi -> {
                                ThemDiaChiScreen(
                                    onBack = {
                                        currentScreen = addressReturnScreen
                                    },
                                    onAddressAdded = {
                                        currentScreen = addressReturnScreen
                                    }
                                )
                            }
                            is AppScreen.SuaDiaChi -> {
                                SuaDiaChiScreen(
                                    addressId = (currentScreen as AppScreen.SuaDiaChi).addressId,
                                    onBack = {
                                        currentScreen = addressReturnScreen
                                    },
                                    onAddressUpdated = {
                                        currentScreen = addressReturnScreen
                                    }
                                )
                            }
                            is AppScreen.DoiMatKhau -> {
                                DoiMatKhauScreen(
                                    onBack = {
                                        currentScreen = AppScreen.CaNhan
                                    },
                                    onPasswordUpdated = {
                                        currentScreen = AppScreen.CaNhan
                                    }
                                )
                            }
                            is AppScreen.ChinhSuaBoss -> {
                                ChinhSuaBossScreen(
                                    petId = selectedPetId,
                                    onBack = {
                                        currentScreen = AppScreen.ChiTietBoss
                                    },
                                    onSaveSuccess = {
                                        currentScreen = AppScreen.DanhSachBoss
                                    }
                                )
                            }
                            is AppScreen.ChiTietBoss -> {
                                ChiTietBossScreen(
                                    petId = selectedPetId,
                                    onBack = {
                                        currentScreen = AppScreen.DanhSachBoss
                                    },
                                    onNavigateToEdit = {
                                        currentScreen = AppScreen.ChinhSuaBoss
                                    }
                                )
                            }
                            is AppScreen.DanhSachBoss -> {
                                DanhSachBossScreen(
                                    onBack = {
                                        currentScreen = AppScreen.CaNhan
                                    },
                                    onNavigateToAddPet = {
                                        currentScreen = AppScreen.ThemBoss
                                    },
                                    onNavigateToPetDetail = { petId ->
                                        selectedPetId = petId
                                        currentScreen = AppScreen.ChiTietBoss
                                    }
                                )
                            }
                            is AppScreen.ThemBoss -> {
                                ThemBossScreen(
                                    onBack = {
                                        currentScreen = AppScreen.DanhSachBoss
                                    },
                                    onPetAdded = {
                                        currentScreen = AppScreen.DanhSachBoss
                                    }
                                )
                            }
                            is AppScreen.ViPetPoints -> {
                                ViPetPointsScreen(
                                    onBack = {
                                        currentScreen = AppScreen.CaNhan
                                    },
                                    onNavigateToHistory = {
                                        currentScreen = AppScreen.LichSuPetPoints
                                    }
                                )
                            }
                            is AppScreen.LichSuPetPoints -> {
                                LichSuPetPointsScreen(
                                    onBack = {
                                        currentScreen = AppScreen.ViPetPoints
                                    }
                                )
                            }
                            is AppScreen.CaiDatThongBao -> {
                                CaiDatThongBaoScreen(
                                    onBack = {
                                        currentScreen = AppScreen.CaNhan
                                    }
                                )
                            }
                            is AppScreen.NgonNguGiaoDien -> {
                                NgonNguGiaoDienScreen(
                                    onBack = {
                                        currentScreen = AppScreen.CaNhan
                                    },
                                    onSaveSuccess = {
                                        currentScreen = AppScreen.CaNhan
                                    }
                                )
                            }
                            is AppScreen.TrungTamTroGiup -> {
                                TrungTamTroGiupScreen(
                                    onBack = {
                                        currentScreen = AppScreen.CaNhan
                                    },
                                    onNavigateToChat = {
                                        currentScreen = AppScreen.SupportChat("")
                                    },
                                    onStartChatWithQuery = { query ->
                                        currentScreen = AppScreen.SupportChat(query)
                                    }
                                )
                            }
                            is AppScreen.SupportChat -> {
                                ExpertConsultationChatScreen(
                                    onBack = { currentScreen = AppScreen.TrungTamTroGiup },
                                    initialQuery = (currentScreen as AppScreen.SupportChat).initialQuery,
                                    onNavigateToCart = { checkAuthAndProceed { currentScreen = AppScreen.Cart } },
                                    onNavigateToReturns = { currentScreen = AppScreen.ReturnsOrders }
                                )
                            }
                            is AppScreen.BaoTri -> {
                                BaoTriScreen(
                                    onRetry = {
                                        currentScreen = AppScreen.CaNhan
                                    }
                                )
                            }
                            is AppScreen.NgoaiTuyen -> {
                                NgoaiTuyenScreen(
                                    onRetry = {
                                        currentScreen = AppScreen.Home
                                    },
                                    onViewOfflineCart = {
                                        currentScreen = AppScreen.Cart
                                    }
                                )
                            }
                            is AppScreen.ThongBao -> {
                                ThongBaoScreen(
                                    onBack = {
                                        currentScreen = AppScreen.CaNhan
                                    }
                                )
                            }
                            is AppScreen.PhuongThucThanhToan -> {
                                PhuongThucThanhToanScreen(
                                    onBack = {
                                        currentScreen = AppScreen.CaNhan
                                    }
                                )
                            }
                        }

                        if (showForgotPasswordDialog) {
                            ForgotPasswordDialog(
                                onDismiss = { showForgotPasswordDialog = false },
                                onSubmit = { email ->
                                    // Password recovery
                                }
                            )
                        }

                        if (quickAddProduct != null) {
                            val ctx = androidx.compose.ui.platform.LocalContext.current
                            QuickAddVariantBottomSheet(
                                product = quickAddProduct!!,
                                onDismiss = { quickAddProduct = null },
                                onConfirm = { prod, qty, variant ->
                                    checkAuthAndProceed {
                                        cartViewModel.addToCart(prod, qty, variant)
                                        quickAddProduct = null
                                        android.widget.Toast.makeText(ctx, "✅ Đã thêm '${prod.title}' vào giỏ hàng", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
