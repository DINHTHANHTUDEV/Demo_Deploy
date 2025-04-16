<template>
  <div class="home-view">
    <!-- 1. Hero Banner Section -->
    <section
      class="hero-banner text-center text-white d-flex align-items-center justify-content-center"
    >
      <div class="hero-content">
        <h1 class="display-4 fw-bold mb-3 animate-fade-in-up">Tinh Hoa Tượng Gỗ Phong Thủy</h1>
        <p class="lead mb-4 animate-fade-in-up animate-delay-1">
          Nơi hội tụ những tác phẩm điêu khắc tinh xảo, mang lại vượng khí và bình an.
        </p>
        <router-link
          :to="{ name: 'productList' }"
          class="btn btn-lg btn-accent animate-fade-in-up animate-delay-2"
        >
          Khám Phá Bộ Sưu Tập
          <i class="bi bi-arrow-right ms-2"></i>
        </router-link>
      </div>
    </section>

    <!-- 2. Featured Categories Section -->
    <section class="featured-categories container py-5">
      <h2 class="text-center mb-4 section-title"><span>Danh Mục Nổi Bật</span></h2>
      <div v-if="loading.categories" class="text-center">
        <div class="spinner-border text-primary"></div>
      </div>
      <div v-else-if="errors.categories" class="alert alert-warning">{{ errors.categories }}</div>
      <div
        v-else-if="categories.length > 0"
        class="row row-cols-2 row-cols-sm-3 row-cols-lg-5 g-3 g-lg-4 justify-content-center"
      >
        <!-- Chỉ hiển thị tối đa 5 danh mục -->
        <div
          v-for="category in categories.slice(0, 5)"
          :key="category.id"
          class="col category-card-wrapper"
        >
          <router-link
            :to="{ name: 'productListByCategory', params: { categorySlug: category.slug } }"
            class="card category-card text-center h-100 shadow-sm text-decoration-none"
          >
            <!-- Sử dụng imageUrl đã được gán trong fetchCategories -->
            <img
              :src="category.imageUrl"
              class="card-img-top category-image"
              :alt="category.name"
              @error="onCatImageError"
              loading="lazy"
            />
            <div class="card-body d-flex align-items-center justify-content-center">
              <h5 class="card-title category-name mb-0">{{ category.name }}</h5>
            </div>
          </router-link>
        </div>
      </div>
      <div v-else class="text-center text-muted">Chưa có danh mục nào.</div>
    </section>

    <!-- 3. New Arrivals Section -->
    <section class="new-arrivals bg-light py-5">
      <div class="container">
        <h2 class="text-center mb-4 section-title"><span>Sản Phẩm Mới Nhất</span></h2>
        <div v-if="loading.products" class="text-center">
          <div class="spinner-border text-primary"></div>
        </div>
        <div v-else-if="errors.products" class="alert alert-warning">{{ errors.products }}</div>
        <div
          v-else-if="products.length > 0"
          class="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-4 g-4"
        >
          <!-- Sử dụng ProductCard đã tối ưu -->
          <ProductCard v-for="product in products" :key="product.id" :product="product" />
        </div>
        <div v-else class="text-center text-muted">Chưa có sản phẩm mới nào.</div>
        <div class="text-center mt-4" v-if="products.length > 0">
          <router-link :to="{ name: 'productList' }" class="btn btn-outline-primary">
            Xem Tất Cả Sản Phẩm
            <i class="bi bi-arrow-right ms-1"></i>
          </router-link>
        </div>
      </div>
    </section>

    <!-- 4. Why Choose Us Section (Optional) -->
    <section class="why-choose-us container py-5">
      <h2 class="text-center mb-4 section-title"><span>Tại sao nên chọn chúng tôi?</span></h2>
      <div class="row text-center g-4">
        <!-- Mục 1: Chất Lượng -->
        <div class="col-md-4">
          <!-- Thêm class feature-item-quality -->
          <div class="feature-item feature-item-quality">
            <div class="feature-content">
              <!-- Thêm div bao bọc nội dung -->
              <i class="bi bi-gem feature-icon text-primary mb-3"></i>
              <h5 class="fw-semibold">Chất Lượng Tuyệt Hảo</h5>
              <p class="text-muted small">
                Sử dụng gỗ quý tự nhiên, chế tác tỉ mỉ bởi nghệ nhân lành nghề.
              </p>
            </div>
          </div>
        </div>
        <!-- Mục 2: Phong Thủy -->
        <div class="col-md-4">
          <!-- Thêm class feature-item-fengshui -->
          <div class="feature-item feature-item-fengshui">
            <div class="feature-content">
              <!-- Thêm div bao bọc nội dung -->
              <i class="bi bi-shield-check feature-icon text-primary mb-3"></i>
              <h5 class="fw-semibold">Ý Nghĩa Phong Thủy</h5>
              <p class="text-muted small">
                Mỗi tác phẩm đều chứa đựng năng lượng tích cực, mang lại may mắn, tài lộc.
              </p>
            </div>
          </div>
        </div>
        <!-- Mục 3: Tư Vấn -->
        <div class="col-md-4">
          <!-- Thêm class feature-item-support -->
          <div class="feature-item feature-item-support">
            <div class="feature-content">
              <!-- Thêm div bao bọc nội dung -->
              <i class="bi bi-headset feature-icon text-primary mb-3"></i>
              <h5 class="fw-semibold">Tư Vấn Tận Tâm</h5>
              <p class="text-muted small">
                Hỗ trợ khách hàng lựa chọn vật phẩm phù hợp với nhu cầu và không gian.
              </p>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { RouterLink } from "vue-router";
import { getAllCategories } from "@/http/modules/public/categoryService.js";
import { getProducts } from "@/http/modules/public/productService.js";
import ProductCard from "@/components/product/ProductCard.vue";
// Import ảnh placeholder phòng trường hợp link ảnh lỗi hoặc không có ảnh gán
import defaultCategoryImage from "@/assets/images/placeholder.png";

// State for loading and errors
const loading = reactive({ categories: false, products: false });
const errors = reactive({ categories: null, products: null });

// Data state
const categories = ref([]);
const products = ref([]);

// Mảng chứa các URL ảnh mặc định cho danh mục
const defaultCategoryImages = [
  "https://phapduyen.com/wp-content/uploads/2018/03/T%C6%B0%E1%BB%A3ng-Ph%E1%BA%ADt-Di-L%E1%BA%B7c-Ng%E1%BB%93i-B%E1%BA%B1ng-%C4%90%E1%BB%93ng-Cao-38-%E2%80%93-50cm-800x800.jpg",
  "https://anthomedecor.vn/wp-content/uploads/2024/09/tuong-quan-cong-3-768x768-1.jpg",
  "https://tuongdong.com.vn/uploads/products/tuong-phat-ba-quan-am-ngoi-dai-sen-ma-vang-24k-td560.jpg",
  "https://naty.vn/wp-content/uploads/2023/07/ty-huu-phong-thuy-8.jpg",
  "https://aiva.com.vn/wp-content/uploads/2023/04/khai-quang-coc-ngam-tien-12.jpg",
  // Thêm các link ảnh khác nếu cần
];

// Fetch Categories và gán ảnh
const fetchCategories = async () => {
  loading.categories = true;
  errors.categories = null;
  try {
    const response = await getAllCategories();
    const fetchedCategories = response.data || [];

    // Gán ảnh tuần tự từ mảng defaultCategoryImages
    fetchedCategories.forEach((category, index) => {
      if (defaultCategoryImages.length > 0) {
        // Sử dụng toán tử modulo (%) để lặp lại ảnh nếu số danh mục nhiều hơn số ảnh có sẵn
        category.imageUrl = defaultCategoryImages[index % defaultCategoryImages.length];
      } else {
        // Nếu không có ảnh nào trong mảng default, dùng ảnh placeholder
        category.imageUrl = defaultCategoryImage;
      }
    });

    categories.value = fetchedCategories; // Cập nhật state với dữ liệu đã gán ảnh
  } catch (err) {
    console.error("HomeView: Error fetching categories:", err);
    errors.categories = "Lỗi tải danh mục.";
  } finally {
    loading.categories = false;
  }
};

// Fetch Newest Products
const fetchNewestProducts = async () => {
  loading.products = true;
  errors.products = null;
  try {
    const params = {
      page: 0,
      size: 8, // Lấy 8 sản phẩm mới nhất
      sort: "createdAt,desc", // Sắp xếp theo ngày tạo mới nhất
    };
    const response = await getProducts(params);
    products.value = response.data?.content || [];
  } catch (err) {
    console.error("HomeView: Error fetching newest products:", err);
    errors.products = "Lỗi tải sản phẩm mới.";
  } finally {
    loading.products = false;
  }
};

// Xử lý lỗi khi ảnh danh mục không tải được
const onCatImageError = (event) => {
  console.warn("Failed to load category image, using placeholder:", event.target.src);
  event.target.src = defaultCategoryImage; // Đặt lại thành ảnh placeholder
};

// Fetch data on mount
onMounted(() => {
  fetchCategories();
  fetchNewestProducts();
});
</script>

<style scoped>
.home-view {
  width: 100%;
}

/* --- Hero Banner --- */
/* --- Hero Banner (Revised for Background Zoom) --- */
.hero-banner {
  position: relative; /* Cần thiết để định vị ::before */
  overflow: hidden; /* RẤT QUAN TRỌNG: Cắt phần ảnh nền bị tràn khi zoom */
  min-height: 70vh;
  padding: 4rem 1.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: white;
  /* background properties đã được chuyển vào ::before */
  cursor: pointer; /* Giữ lại con trỏ nếu muốn */
  border-radius: 0.5rem;
}

/* Pseudo-element ::before chứa ảnh nền */
.hero-banner::before {
  content: ""; /* Bắt buộc phải có */
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 0; /* Nằm dưới nội dung (.hero-content cần z-index > 0) */

  /* Đặt background image và gradient vào đây */
  background: linear-gradient(rgba(0, 0, 0, 0.5), rgba(0, 0, 0, 0.5)),
    url("https://klpt.org/wp-content/uploads/2020/06/Tham-quan-c%E1%BB%ADa-h%C3%A0ng-X%C6%B0%E1%BB%9Fng-T%C6%B0%E1%BB%A3ng-G%E1%BB%97.jpg")
      no-repeat center center;
  background-size: cover;

  /* Thêm transition cho hiệu ứng zoom mượt mà */
  transition: transform 0.4s ease-out, filter 0.4s ease-out; /* Tăng thời gian transition */
}

/* Áp dụng hiệu ứng scale và filter cho ::before khi hover vào .hero-banner */
.hero-banner:hover::before {
  transform: scale(1.1); /* Chỉ phóng to lớp nền ::before */
  filter: brightness(1.1); /* Làm sáng nhẹ nền (tùy chọn) */
}

/* Nội dung banner */
.hero-content {
  position: relative; /* Đảm bảo nó được định vị */
  z-index: 1; /* QUAN TRỌNG: Đặt z-index cao hơn ::before để nổi lên trên */
  max-width: 800px;
  /* Các style khác cho h1, p, button giữ nguyên */
}

.hero-banner h1 {
  white-space: nowrap;
  color: #fff;
  text-shadow: 1px 1px 4px rgba(0, 0, 0, 0.6);
}

.hero-banner p {
  color: rgba(255, 255, 255, 0.9);
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.5);
}

/* Nút bấm trên banner */
.btn-accent {
  /* Ưu tiên dùng biến CSS nếu đã định nghĩa */
  background-color: var(--color-accent, #ffc107); /* Thêm fallback color */
  color: var(--color-primary-dark, #343a40);
  border: none;
  padding: 0.8rem 2rem;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: var(--box-shadow-md, 0 0.5rem 1rem rgba(0, 0, 0, 0.15));
}

.btn-accent:hover {
  background-color: var(--color-accent-hover, #e0a800);
  color: white;
  transform: translateY(-2px);
  box-shadow: var(--box-shadow-lg, 0 1rem 3rem rgba(0, 0, 0, 0.175));
}

/* --- Section Title --- */
.section-title {
  position: relative;
  display: inline-block;
  padding-bottom: 0.5rem;
  margin-bottom: 2.5rem !important;
  font-weight: 700;
  color: var(--color-heading, #343a40); /* Màu tiêu đề */
}

/* Đường gạch chân cách điệu */
.section-title::after {
  content: "";
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background-color: var(--color-accent, #ffc107); /* Dùng màu nhấn */
  border-radius: 2px;
}

/* --- Featured Categories --- */
.category-card-wrapper {
  /* Thêm hiệu ứng nhẹ nhàng cho cả wrapper nếu muốn */
  transition: transform 0.2s ease-out;
}

.category-card-wrapper:hover {
  transform: scale(1.03); /* Phóng to nhẹ khi hover wrapper */
}

.category-card {
  border: none;
  border-radius: var(--border-radius-lg, 0.5rem);
  transition: all 0.3s ease;
  background-color: var(--color-surface, #fff); /* Nền trắng hoặc màu surface */
  overflow: hidden; /* Đảm bảo ảnh bo góc đúng */
}

.category-card:hover {
  /* Hiệu ứng hover đã chuyển lên wrapper */
  /* box-shadow: var(--box-shadow-md, 0 .5rem 1rem rgba(0,0,0,.15)); */
}

.category-card .card-body {
  padding: 1rem; /* Giảm padding lại một chút */
}

.category-name {
  color: var(--color-heading, #343a40);
  font-family: var(--font-family-base, sans-serif);
  font-weight: 600;
  font-size: 1rem; /* Kích thước font nhỏ hơn */
  transition: color 0.2s ease;
}

.category-card:hover .category-name {
  color: var(--color-primary, #6d4c41); /* Đổi màu chữ khi hover */
}

/* Style cho ảnh category */
.category-image {
  /* Tăng chiều cao ảnh */
  object-fit: cover; /* Đảm bảo ảnh che phủ */
  border-bottom: 1px solid var(--color-border-subtle, #eee); /* Thêm đường viền nhẹ */
  transition: transform 0.3s ease; /* Thêm hiệu ứng zoom nhẹ cho ảnh */
}

.category-card:hover .category-image {
  transform: scale(1.05); /* Zoom ảnh khi hover card */
}

/* --- New Arrivals --- */
.new-arrivals {
  background-color: var(--color-secondary, #f8f9fa); /* Nền màu be/xám nhạt */
}

/* --- Why Choose Us --- */
.feature-icon {
  font-size: 3rem;
  display: inline-block;
  line-height: 1;
  color: var(--color-primary, #6d4c41) !important; /* Đảm bảo màu primary */
}

.feature-item {
  padding: 1rem;
}

.feature-item h5 {
  color: var(--color-heading, #343a40);
}

.feature-item p {
  color: var(--color-text-muted, #6c757d);
}

/* --- Animations --- */
.animate-fade-in-up {
  opacity: 0;
  transform: translateY(20px);
  animation: fadeInUp 0.8s ease-out forwards;
}

.animate-delay-1 {
  animation-delay: 0.2s;
}

.animate-delay-2 {
  animation-delay: 0.4s;
}

@keyframes fadeInUp {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* --- Why Choose Us Enhancements --- */
.feature-item {
  padding: 2rem 1.5rem; /* Tăng padding */
  border-radius: var(--border-radius-lg, 0.5rem); /* Bo góc */
  background-color: var(--color-surface, #fff); /* Màu nền dự phòng */
  box-shadow: var(--box-shadow-sm, 0 0.125rem 0.25rem rgba(0, 0, 0, 0.075));
  position: relative; /* Quan trọng để định vị ::before */
  overflow: hidden; /* Đảm bảo ::before không tràn ra ngoài */
  height: 100%; /* Đảm bảo chiều cao bằng nhau nếu cần */
  display: flex; /* Căn giữa nội dung nếu cần */
  flex-direction: column;
  justify-content: center;
  transition: box-shadow 0.3s ease;
}

.feature-item:hover {
  box-shadow: var(--box-shadow-md, 0 0.5rem 1rem rgba(0, 0, 0, 0.15));
}

/* Pseudo-element ::before làm lớp nền ảnh */
.feature-item::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-size: cover; /* Che phủ toàn bộ */
  background-position: center center; /* Căn giữa ảnh */
  opacity: 0.3; /* Độ mờ của ảnh nền - CHỈNH CON SỐ NÀY */
  z-index: 0; /* Nằm dưới nội dung */
  border-radius: inherit; /* Kế thừa bo góc từ parent */
  transition: opacity 0.4s ease; /* Hiệu ứng mờ dần */
}

.feature-item:hover::before {
  opacity: 0.15; /* Tăng nhẹ độ mờ khi hover */
}

/* Nội dung nằm trên lớp nền */
.feature-content {
  position: relative; /* Đảm bảo nằm trên ::before */
  z-index: 1;
}

/* === ĐẶT LINK ẢNH NỀN CỦA BẠN VÀO ĐÂY === */
.feature-item-quality::before {
  /* Ảnh cho mục Chất lượng - Thay bằng link của bạn */
  background-image: url("https://media.istockphoto.com/id/501277671/photo/since-opportunity-didnt-knock-he-decided-to-build-a-door.jpg?s=612x612&w=0&k=20&c=2xGM5620uwHWpQsS52Sb_v1le8ChM3AYIL9OOjSzVSM=");
}

.feature-item-fengshui::before {
  /* Ảnh cho mục Phong Thủy - Thay bằng link của bạn */
  background-image: url("data:image/jpeg;base64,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");
}

.feature-item-support::before {
  /* Ảnh cho mục Tư vấn - Thay bằng link của bạn */
  background-image: url("https://images.unsplash.com/photo-1516321497487-e288fb19713f?ixlib=rb-4.0.3&ixid=MnwxMjA3fDB8MHxzZWFyY2h8Mnx8c3VwcG9ydHxlbnwwfHwwfHw%3D&w=1000&q=80");
}

/* Icon và Text */
.feature-icon {
  font-size: 2.8rem; /* Có thể điều chỉnh lại */
  display: inline-block;
  line-height: 1;
  color: var(--color-primary, #6d4c41) !important;
  margin-bottom: 1rem !important; /* Tăng khoảng cách dưới icon */
}

.feature-item h5 {
  color: var(--color-heading, #343a40);
  margin-bottom: 0.75rem; /* Khoảng cách dưới tiêu đề */
}

.feature-item p {
  color: var(--color-text-muted, #6c757d);
  font-size: 0.875rem; /* Chữ nhỏ hơn chút */
  line-height: 1.6;
}

/* Đảm bảo có import Bootstrap Icons nếu dùng class bi-* */
/* @import url("https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css"); */
</style>
