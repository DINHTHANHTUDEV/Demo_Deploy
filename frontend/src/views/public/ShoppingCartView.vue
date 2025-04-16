<template>
  <div class="shopping-cart-view container mt-4 mb-5">
    <h1 class="text-center mb-4">Giỏ Hàng Của Bạn</h1>

    <!-- === TRẠNG THÁI LOADING BAN ĐẦU === -->
    <!-- Chỉ hiển thị khi đang load lần đầu VÀ chưa có cartId VÀ giỏ trống -->
    <div
      v-if="cartStore.isLoading && !cartStore.cartId && cartStore.items.length === 0"
      class="text-center my-5 py-5"
    >
      <div class="spinner-border text-primary" style="width: 3rem; height: 3rem" role="status">
        <span class="visually-hidden">Đang tải giỏ hàng...</span>
      </div>
      <p class="mt-3 text-muted">Đang tải giỏ hàng của bạn...</p>
    </div>

    <!-- === TRẠNG THÁI LỖI BAN ĐẦU === -->
    <!-- Chỉ hiển thị khi có lỗi VÀ chưa có cartId VÀ giỏ trống -->
    <div
      v-else-if="cartStore.error && !cartStore.cartId && cartStore.items.length === 0"
      class="alert alert-warning text-center py-4"
    >
      <i class="bi bi-exclamation-triangle fs-2 d-block mb-2"></i>
      <p class="mb-1">Không thể tải giỏ hàng:</p>
      <p class="mb-0 small">{{ cartStore.error }}</p>
      <button @click="retryFetchCart" class="btn btn-sm btn-outline-secondary mt-2">Thử lại</button>
    </div>

    <!-- === TRẠNG THÁI GIỎ HÀNG TRỐNG === -->
    <!-- Hiển thị khi không loading, không lỗi ban đầu VÀ không có items -->
    <div
      v-else-if="!cartStore.isLoading && cartStore.items.length === 0"
      class="alert alert-info text-center py-5"
    >
      <i class="bi bi-cart-x fs-1 d-block mb-3 text-secondary"></i>
      <h4>Giỏ hàng của bạn hiện đang trống.</h4>
      <router-link :to="{ name: 'productList' }" class="btn btn-outline-primary mt-3">
        <i class="bi bi-arrow-left"></i> Tiếp tục mua sắm
      </router-link>
    </div>

    <!-- === NỘI DUNG GIỎ HÀNG === -->
    <!-- Hiển thị khi có items (bất kể trạng thái loading/error sau đó) -->
    <div v-else>
      <!-- Hiển thị lỗi nếu có lỗi xảy ra TRONG QUÁ TRÌNH update/remove -->
      <div v-if="cartStore.error && cartStore.cartId" class="alert alert-danger small p-2 mb-3">
        <i class="bi bi-exclamation-circle me-1"></i> Hết hàng.
      </div>

      <div class="row g-4">
        <!-- Cột Danh sách sản phẩm -->
        <div class="col-lg-8 mb-4 mb-lg-0">
          <div class="card shadow-sm">
            <div class="card-header bg-light d-flex justify-content-between align-items-center">
              <h5 class="mb-0">Sản phẩm trong giỏ ({{ cartStore.totalItemsCount }} sản phẩm)</h5>
              <!-- Nút xóa hết giỏ hàng -->
              <button
                class="btn btn-outline-danger btn-sm"
                @click="clearCart"
                :disabled="cartStore.isLoading && removingItemId === 'all'"
              >
                <span
                  v-if="cartStore.isLoading && removingItemId === 'all'"
                  class="spinner-border spinner-border-sm me-1"
                  role="status"
                  aria-hidden="true"
                ></span>
                <i v-else class="bi bi-x-lg"></i> Xóa hết
              </button>
            </div>
            <div class="card-body p-0">
              <ul class="list-group list-group-flush">
                <!-- Lặp qua các item trong giỏ -->
                <li
                  v-for="item in cartStore.items"
                  :key="item.productId"
                  class="list-group-item px-3 py-3"
                >
                  <div class="row align-items-center">
                    <!-- Ảnh -->
                    <div class="col-3 col-md-2 col-lg-1">
                      <img
                        :src="item.imageUrl || defaultImage"
                        :alt="item.productName"
                        class="img-fluid rounded cart-item-image"
                        @error="onImageError"
                      />
                    </div>
                    <!-- Tên & Đơn giá & Nút xóa (Mobile) -->
                    <div class="col-9 col-md-5 col-lg-6">
                      <router-link
                        :to="{
                          name: 'productDetail',
                          params: { slug: item.slug || item.productId },
                        }"
                        class="text-decoration-none text-dark fw-medium mb-1 d-block line-clamp-2"
                        >{{ item.productName }}</router-link
                      >
                      <small class="text-muted d-block"
                        >Đơn giá: {{ formatCurrency(item.price) }}</small
                      >
                      <!-- Nút xóa chỉ hiện trên mobile -->
                      <button
                        class="btn btn-link text-danger btn-sm p-0 mt-1 d-md-none"
                        @click="removeFromCart(item.productId)"
                        :disabled="removingItemId === item.productId || cartStore.isLoading"
                      >
                        <span
                          v-if="removingItemId === item.productId"
                          class="spinner-border spinner-border-sm"
                        ></span>
                        <i v-else class="bi bi-trash"></i> Xóa
                      </button>
                    </div>
                    <!-- Số lượng -->
                    <div class="col-6 col-md-3 col-lg-2 mt-2 mt-md-0">
                      <div class="input-group input-group-sm quantity-control">
                        <button
                          class="btn btn-outline-secondary px-2"
                          type="button"
                          @click="updateQuantity(item.productId, item.quantity - 1)"
                          :disabled="
                            item.quantity <= 1 ||
                            updatingItemId === item.productId ||
                            cartStore.isLoading
                          "
                        >
                          -
                        </button>
                        <input
                          type="number"
                          class="form-control text-center px-1 no-spinners"
                          :value="item.quantity"
                          @change="handleQuantityChange($event, item.productId)"
                          min="1"
                          :disabled="updatingItemId === item.productId || cartStore.isLoading"
                          aria-label="Số lượng"
                        />
                        <button
                          class="btn btn-outline-secondary px-2"
                          type="button"
                          @click="updateQuantity(item.productId, item.quantity + 1)"
                          :disabled="updatingItemId === item.productId || cartStore.isLoading"
                        >
                          +
                        </button>
                        <!-- Spinner chỉ hiện khi đang update item này -->
                        <span
                          v-if="updatingItemId === item.productId"
                          class="spinner-border spinner-border-sm ms-1 align-self-center"
                          role="status"
                          aria-hidden="true"
                        ></span>
                      </div>
                    </div>
                    <!-- Thành tiền & Nút xóa (Desktop) -->
                    <div class="col-6 col-md-2 col-lg-3 text-end mt-2 mt-md-0">
                      <span class="fw-bold d-block mb-1">{{
                        formatCurrency(item.price * item.quantity)
                      }}</span>
                      <!-- Nút xóa chỉ hiện trên Desktop -->
                      <button
                        class="btn btn-link text-danger btn-sm p-0 d-none d-md-inline-block"
                        @click="removeFromCart(item.productId)"
                        :disabled="removingItemId === item.productId || cartStore.isLoading"
                        title="Xóa sản phẩm"
                      >
                        <span
                          v-if="removingItemId === item.productId"
                          class="spinner-border spinner-border-sm"
                        ></span>
                        <i v-else class="bi bi-trash"></i>
                      </button>
                    </div>
                  </div>
                </li>
              </ul>
            </div>
          </div>
        </div>

        <!-- Cột Tóm tắt & Khuyến mãi -->
        <div class="col-lg-4">
          <div class="card shadow-sm sticky-top" style="top: 80px">
            <div class="card-header bg-light"><h5 class="mb-0">Tóm Tắt Đơn Hàng</h5></div>
            <div class="card-body">
              <!-- Mã khuyến mãi -->
              <div class="mb-3">
                <label for="promotionCode" class="form-label">Mã khuyến mãi</label>
                <div class="input-group">
                  <input
                    type="text"
                    class="form-control"
                    id="promotionCode"
                    placeholder="Nhập mã"
                    v-model.trim="promotionCodeInput"
                    :disabled="applyingPromotion || !!appliedPromotion || cartStore.isLoading"
                  />
                  <button
                    class="btn btn-secondary"
                    type="button"
                    @click="handleApplyPromotion"
                    :disabled="
                      applyingPromotion ||
                      !promotionCodeInput ||
                      !!appliedPromotion ||
                      cartStore.isLoading
                    "
                  >
                    <span
                      v-if="applyingPromotion"
                      class="spinner-border spinner-border-sm me-1"
                      role="status"
                      aria-hidden="true"
                    ></span>
                    {{ applyingPromotion ? "Đang..." : "Áp dụng" }}
                  </button>
                </div>
                <!-- Thông báo lỗi/thành công KM -->
                <div v-if="promotionError" class="text-danger small mt-2">{{ promotionError }}</div>
                <div
                  v-if="appliedPromotion && appliedPromotion.success"
                  class="text-success small mt-2"
                >
                  <i class="bi bi-check-circle-fill"></i> {{ appliedPromotion.message }}
                  <button
                    @click="removePromotion"
                    class="btn btn-link btn-sm text-danger p-0 ms-1"
                    :disabled="cartStore.isLoading"
                  >
                    (Gỡ bỏ)
                  </button>
                </div>
              </div>
              <hr />
              <!-- Chi tiết Tổng tiền -->
              <ul class="list-group list-group-flush mb-3">
                <li class="list-group-item d-flex justify-content-between align-items-center px-0">
                  <span>Tạm tính:</span>
                  <!-- Sử dụng getter subtotal từ cartStore -->
                  <span>{{ formatCurrency(cartStore.subtotal) }}</span>
                </li>
                <li
                  v-if="appliedPromotion && appliedPromotion.success && discountAmount > 0"
                  class="list-group-item d-flex justify-content-between align-items-center px-0 text-success"
                >
                  <span>Giảm giá ({{ appliedPromotion.appliedCode }}):</span>
                  <span>- {{ formatCurrency(discountAmount) }}</span>
                </li>
                <li
                  class="list-group-item d-flex justify-content-between align-items-center px-0 fw-bold fs-5 border-top pt-2"
                >
                  <span>Tổng cộng:</span>
                  <!-- Tính finalTotal dựa trên cartStore.subtotal và discount -->
                  <span>{{ formatCurrency(finalTotal) }}</span>
                </li>
              </ul>
              <!-- Nút Thanh toán -->
              <div class="d-grid">
                <button
                  class="btn btn-primary btn-lg"
                  @click="goToCheckout"
                  :disabled="cartStore.items.length === 0 || cartStore.isLoading"
                >
                  <i class="bi bi-credit-card me-2"></i> Tiến hành Thanh toán
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from "vue";
import { useRouter, RouterLink } from "vue-router";
import { useCartStore } from "@/store/cart.js";
import { applyPromotionCode } from "@/http/modules/public/promotionService.js"; // Service gọi API khuyến mãi
import defaultImage from "@/assets/images/placeholder.png"; // Ảnh mặc định

const router = useRouter();
const cartStore = useCartStore();

// State cho loading cục bộ (cho spinner trên nút/item cụ thể)
const updatingItemId = ref(null); // productId đang được cập nhật số lượng
const removingItemId = ref(null); // productId đang được xóa, hoặc 'all' khi xóa hết
const applyingPromotion = ref(false); // Đang gọi API áp dụng KM

// State cho Khuyến mãi
const promotionCodeInput = ref(""); // Mã người dùng nhập
const promotionError = ref(null); // Lỗi khi áp dụng KM
const appliedPromotion = ref(null); // Thông tin KM đã áp dụng thành công { success, message, discountAmount, appliedCode, promotionId? }

// --- Computed Properties ---

// Tính toán số tiền được giảm giá từ KM đã áp dụng
const discountAmount = computed(() =>
  appliedPromotion.value && appliedPromotion.value.success
    ? appliedPromotion.value.discountAmount || 0
    : 0
);

// Tính tổng tiền cuối cùng sau khi đã trừ KM
const finalTotal = computed(() => {
  const total = cartStore.subtotal - discountAmount.value;
  return total > 0 ? total : 0; // Đảm bảo tổng tiền không bao giờ âm
});

// --- Hàm xử lý Giỏ hàng (Tương tác với Cart Store) ---

// Cập nhật số lượng sản phẩm
const updateQuantity = async (productId, newQuantity) => {
  // Chỉ cho phép cập nhật nếu không có thao tác nào khác đang diễn ra trên item này
  if (updatingItemId.value || cartStore.isLoading) return;
  // Đảm bảo số lượng mới hợp lệ (mặc dù input đã có min="1")
  if (newQuantity < 1) return;

  updatingItemId.value = productId;
  try {
    await cartStore.updateQuantity(productId, newQuantity);
    // Sau khi cập nhật giỏ hàng thành công, xóa promotion cũ đi vì giá trị có thể không còn đúng
    // Người dùng cần áp dụng lại nếu muốn
    removePromotion();
  } catch (error) {
    console.error("ShoppingCartView: Failed to update quantity", error);
    // Lỗi đã được set trong store.error, template sẽ hiển thị
  } finally {
    updatingItemId.value = null;
  }
};

// Xử lý khi người dùng thay đổi số lượng bằng cách nhập trực tiếp
const handleQuantityChange = (event, productId) => {
  const newQuantity = parseInt(event.target.value, 10);
  // Nếu nhập số hợp lệ và >= 1 thì gọi updateQuantity
  if (!isNaN(newQuantity) && newQuantity >= 1) {
    updateQuantity(productId, newQuantity);
  } else {
    // Nếu nhập không hợp lệ, reset về giá trị cũ trong store
    const currentItem = cartStore.items.find((item) => item.productId === productId);
    event.target.value = currentItem ? currentItem.quantity : 1; // Reset input value
  }
};

// Xóa một sản phẩm khỏi giỏ hàng
const removeFromCart = async (productId) => {
  // Chỉ cho phép xóa nếu không có thao tác nào khác đang diễn ra trên item này
  if (removingItemId.value || cartStore.isLoading) return;

  removingItemId.value = productId;
  try {
    await cartStore.removeItem(productId);
    // Sau khi cập nhật giỏ hàng thành công, xóa promotion cũ
    removePromotion();
  } catch (error) {
    console.error("ShoppingCartView: Failed to remove item", error);
  } finally {
    removingItemId.value = null;
  }
};

// Xóa toàn bộ giỏ hàng
const clearCart = async () => {
  // Chỉ cho phép xóa nếu không có thao tác nào khác đang diễn ra
  if (removingItemId.value || cartStore.isLoading) return;
  if (confirm("Bạn có chắc muốn xóa toàn bộ sản phẩm khỏi giỏ hàng?")) {
    removingItemId.value = "all"; // Đánh dấu đang xóa tất cả
    try {
      await cartStore.clearCart();
      removePromotion(); // Xóa luôn KM khi xóa hết giỏ
    } catch (error) {
      console.error("ShoppingCartView: Failed to clear cart", error);
    } finally {
      removingItemId.value = null;
    }
  }
};

// --- Hàm xử lý Khuyến mãi ---

// Áp dụng mã khuyến mãi
const handleApplyPromotion = async () => {
  const code = promotionCodeInput.value.trim();
  if (!code) {
    promotionError.value = "Vui lòng nhập mã khuyến mãi.";
    return;
  }
  // Không cho áp dụng nếu giỏ trống hoặc đang có thao tác khác
  if (cartStore.items.length === 0 || applyingPromotion.value || cartStore.isLoading) {
    return;
  }

  applyingPromotion.value = true;
  promotionError.value = null;
  appliedPromotion.value = null; // Xóa KM cũ trước khi áp dụng mã mới

  try {
    // Gọi API service để kiểm tra và áp dụng mã
    // Backend sẽ tự kiểm tra điều kiện (subtotal, user tier, etc.) dựa trên giỏ hàng hiện tại của user
    const response = await applyPromotionCode(code);

    if (response.data && response.data.success) {
      // Áp dụng thành công, lưu thông tin trả về từ backend
      appliedPromotion.value = {
        success: true,
        message: response.data.message || `Đã áp dụng mã ${code}`,
        discountAmount: response.data.discountAmount || 0,
        appliedCode: response.data.appliedCode || code,
        // promotionId: response.data.promotionId // Nếu backend trả về
      };
      promotionCodeInput.value = ""; // Xóa input sau khi áp dụng thành công
      // Lưu vào session để có thể khôi phục hoặc dùng ở checkout
      savePromotionToSession(appliedPromotion.value);
    } else {
      // Lỗi từ backend (mã sai, không đủ điều kiện, hết hạn...)
      promotionError.value =
        response.data?.message || "Mã khuyến mãi không hợp lệ hoặc không thể áp dụng.";
      removePromotionFromSession(); // Xóa khỏi session nếu áp dụng thất bại
    }
  } catch (err) {
    console.error("Error applying promotion:", err);
    if (err.response && err.response.data && err.response.data.message) {
      promotionError.value = err.response.data.message;
    } else {
      promotionError.value = "Đã có lỗi xảy ra khi áp dụng mã khuyến mãi. Vui lòng thử lại.";
    }
    removePromotionFromSession(); // Xóa khỏi session nếu có lỗi mạng/server
  } finally {
    applyingPromotion.value = false;
  }
};

// Gỡ bỏ mã khuyến mãi đã áp dụng
const removePromotion = () => {
  appliedPromotion.value = null;
  promotionError.value = null; // Xóa cả lỗi nếu có
  promotionCodeInput.value = ""; // Có thể xóa input luôn
  removePromotionFromSession(); // Xóa khỏi session storage
  // Không cần gọi API backend khi gỡ bỏ, vì khi checkout sẽ không gửi mã KM lên
};

// --- Hàm tiện ích ---

// Định dạng tiền tệ
const formatCurrency = (value) => {
  if (value === null || value === undefined || typeof value !== "number") return "";
  return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(value);
};

// Xử lý ảnh lỗi
const onImageError = (event) => {
  event.target.src = defaultImage;
};

// Lưu thông tin KM vào session storage
const savePromotionToSession = (promoData) => {
  if (promoData && promoData.success) {
    sessionStorage.setItem(
      "appliedPromo",
      JSON.stringify({
        code: promoData.appliedCode,
        discount: promoData.discountAmount,
        message: promoData.message, // Lưu cả message để hiển thị lại
        // id: promoData.promotionId
      })
    );
  } else {
    removePromotionFromSession();
  }
};

// Xóa thông tin KM khỏi session storage
const removePromotionFromSession = () => {
  sessionStorage.removeItem("appliedPromo");
};

// Khôi phục KM từ session storage khi component mount
const restorePromotionFromSession = () => {
  try {
    const savedPromo = sessionStorage.getItem("appliedPromo");
    if (savedPromo) {
      const promoData = JSON.parse(savedPromo);
      // Kiểm tra sơ bộ dữ liệu hợp lệ
      if (promoData.code && typeof promoData.discount === "number") {
        // Giả định mã vẫn hợp lệ để hiển thị lại, nhưng cần xác thực lại khi checkout
        appliedPromotion.value = {
          success: true,
          message: promoData.message || `Đã áp dụng mã ${promoData.code}`,
          discountAmount: promoData.discount,
          appliedCode: promoData.code,
          // promotionId: promoData.id
        };
        console.log("Restored applied promo from session:", appliedPromotion.value);
        // Không cần gọi removePromotionIfNeeded ở đây nữa
      } else {
        // Dữ liệu lưu không hợp lệ, xóa đi
        removePromotionFromSession();
      }
    }
  } catch (e) {
    console.error("Could not parse promo from sessionStorage on mount:", e);
    removePromotionFromSession(); // Xóa nếu parse lỗi
  }
};

// --- Chuyển hướng sang Checkout ---
const goToCheckout = () => {
  // Kiểm tra lại giỏ hàng không trống
  if (cartStore.items.length === 0) {
    alert("Giỏ hàng trống, không thể thanh toán.");
    return;
  }
  // Lưu/Xóa KM vào session trước khi chuyển trang
  savePromotionToSession(appliedPromotion.value);

  // Chuyển đến trang checkout
  router.push({ name: "checkout" });
};

// --- Retry Fetch Cart ---
const retryFetchCart = () => {
  cartStore.fetchCart().catch((err) => {
    console.error("ShoppingCartView: Retry cart fetch failed", err);
  });
};

// --- Lifecycle Hook ---
onMounted(() => {
  // Chỉ fetch cart nếu chưa có cartId (chưa load lần nào) và không đang loading
  if (!cartStore.cartId && !cartStore.isLoading) {
    console.log("ShoppingCartView: Initial cart fetch triggered on mount.");
    cartStore
      .fetchCart()
      .catch((err) => console.error("ShoppingCartView: Initial cart fetch failed", err));
  }
  // Khôi phục trạng thái KM từ session storage
  restorePromotionFromSession();
});

// --- Watcher ---
// Nếu giỏ hàng bị xóa hết (ví dụ từ tab khác hoặc clearCart), gỡ bỏ KM
watch(
  () => cartStore.items.length,
  (newLength) => {
    if (newLength === 0 && appliedPromotion.value) {
      console.log("Cart became empty, removing applied promotion.");
      removePromotion();
    }
  }
);

// Nếu subtotal thay đổi (ví dụ sau khi update số lượng), xóa KM cũ
// Bỏ watcher này vì đã tích hợp removePromotion() vào các hàm update/remove/clear
// watch(() => cartStore.subtotal, (newSubtotal, oldSubtotal) => {
//     if (newSubtotal !== oldSubtotal && appliedPromotion.value) {
//         console.log("Subtotal changed, removing applied promotion.");
//         removePromotion();
//     }
// });
</script>

<style scoped>
.shopping-cart-view {
  min-height: 70vh; /* Đảm bảo đủ chiều cao */
}

.cart-item-image {
  max-width: 60px; /* Kích thước ảnh item */
  height: 60px; /* Giữ tỷ lệ vuông */
  object-fit: cover;
}

.quantity-control input.no-spinners {
  /* Loại bỏ mũi tên lên xuống của trình duyệt */
  -moz-appearance: textfield;
}

.quantity-control input.no-spinners::-webkit-outer-spin-button,
.quantity-control input.no-spinners::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.quantity-control input {
  max-width: 50px !important;
  min-width: 40px;
  text-align: center;
}

.quantity-control .btn {
  padding: 0.25rem 0.5rem; /* Giảm padding nút +/- */
  line-height: 1; /* Đảm bảo nút không quá cao */
}

.quantity-control .spinner-border-sm {
  width: 0.8rem;
  height: 0.8rem;
}

/* Sticky summary card cho màn hình lớn */
@media (min-width: 992px) {
  .sticky-top {
    position: sticky;
    top: 80px; /* Khoảng cách từ đỉnh viewport, điều chỉnh nếu header có chiều cao khác */
    z-index: 1019; /* Đảm bảo nằm dưới navbar nếu navbar cũng sticky */
  }
}

/* Nút xóa dạng link */
.btn-link.text-danger {
  text-decoration: none; /* Bỏ gạch chân */
  vertical-align: middle; /* Căn giữa với text/spinner */
}
.btn-link.text-danger:hover {
  text-decoration: underline; /* Thêm gạch chân khi hover */
}

.btn-link.text-danger .spinner-border-sm {
  width: 0.8rem;
  height: 0.8rem;
  vertical-align: text-bottom; /* Căn spinner thẳng hàng hơn */
}

/* Giới hạn tên sản phẩm 2 dòng */
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* Style cho nút xóa trên mobile */
.d-md-none.btn-link {
  line-height: 1; /* Giảm chiều cao dòng */
}
</style>
