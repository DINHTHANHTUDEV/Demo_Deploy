
package com.example.demo.service.impl;

import com.example.demo.dto.cart.AddItemRequestDTO;
import com.example.demo.dto.cart.CartDTO;
import com.example.demo.dto.cart.CartItemDTO;
import com.example.demo.entity.Cart;
import com.example.demo.entity.CartItem;
import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.CartItemRepository;
import com.example.demo.repository.CartRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.CartService; 
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional 
public class CartServiceImpl implements CartService {

    private static final Logger logger = LoggerFactory.getLogger(CartServiceImpl.class);

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    
    @Override
    public Cart getOrCreateCart(String username, String cartSessionId) {
        Integer userId = null;
        User user = null;

        if (username != null) {
            user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
            userId = user.getId();
        }

        Optional<Cart> existingCart;
        if (userId != null) {
            existingCart = cartRepository.findByUserId(userId);
        } else if (cartSessionId != null && !cartSessionId.isBlank()) {
            existingCart = cartRepository.findBySessionId(cartSessionId);
        } else {
            
            
            
            if (username == null) {
                logger.warn("Guest access attempt without a valid Cart Session ID.");
                throw new BadRequestException("Cart Session ID is required for guest cart access.");
            }
            
            existingCart = Optional.empty();
        }


        if (existingCart.isPresent()) {
            Cart cart = existingCart.get();
            
            if (user != null && cart.getUser() == null && cart.getSessionId() != null) {
                logger.info("Associating guest cart ID {} with user ID {}", cart.getId(), userId);
                cart.setUser(user);
                cart.setSessionId(null); 
                return cartRepository.save(cart);
            }
            if (user == null && cart.getUser() != null) {
                
                
                logger.warn("Cart ID {} still associated with user ID {} but accessed by guest.", cart.getId(), cart.getUser().getId());
                
            }
            logger.debug("Found existing cart ID: {}", cart.getId());
            return cart;
        } else {
            
            logger.info("Creating new cart for user: {} / session: {}", username, cartSessionId);
            Cart newCart = new Cart();
            newCart.setUser(user); 
            newCart.setSessionId(userId == null ? cartSessionId : null); 
            return cartRepository.save(newCart);
        }
    }

    
    @Override
    @Transactional(readOnly = true)
    public CartDTO getCartDto(String username, String cartSessionId) {
        Cart cart = getOrCreateCart(username, cartSessionId);
        CartDTO cartDTO = new CartDTO(cart.getId());

        List<CartItemDTO> itemDTOs = cart.getCartItems().stream()
                .map(this::mapToCartItemDTO) 
                .collect(Collectors.toList());

        cartDTO.setItems(itemDTOs);
        cartDTO.calculateTotals(); 

        return cartDTO;
    }

    
    @Override
    public CartDTO addItemToCart(String username, String cartSessionId, AddItemRequestDTO request) {
        Cart cart = getOrCreateCart(username, cartSessionId);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", request.getProductId()));

        
        if (product.getIsActive() == null || !product.getIsActive()) {
            throw new BadRequestException("Product '" + product.getName() + "' is currently unavailable.");
        }

        int quantityToAdd = request.getQuantity();
        Optional<CartItem> existingItemOpt = cartItemRepository.findByCartAndProduct(cart, product);

        CartItem cartItem;
        if (existingItemOpt.isPresent()) {
            cartItem = existingItemOpt.get();
            int newQuantity = cartItem.getQuantity() + quantityToAdd;
            logger.debug("Product ID {} already in cart ID {}. Updating quantity from {} to {}", request.getProductId(), cart.getId(), cartItem.getQuantity(), newQuantity);
            
            if (product.getStock() == null || product.getStock() < newQuantity) {
                throw new BadRequestException(String.format(
                        "sản phẩm '%s' đã hết hàng.",
                        product.getName()
                ));

            }
            cartItem.setQuantity(newQuantity);
            cartItemRepository.save(cartItem); 
        } else {
            
            if (product.getStock() == null || product.getStock() < quantityToAdd) {
                throw new BadRequestException("Insufficient stock for product '" + product.getName() + "'. Available: " + (product.getStock() != null ? product.getStock() : 0));
            }
            logger.debug("Adding new product ID {} with quantity {} to cart ID {}.", request.getProductId(), quantityToAdd, cart.getId());
            cartItem = new CartItem();
            cartItem.setCart(cart); 
            cartItem.setProduct(product);
            cartItem.setQuantity(quantityToAdd);
            cart.getCartItems().add(cartItem); 
            cartItemRepository.save(cartItem); 
            
            
        }

        return getCartDto(username, cartSessionId); 
    }

    
    @Override
    public CartDTO updateItemQuantity(String username, String cartSessionId, Integer productId, int newQuantity) {
        if (newQuantity <= 0) {
            return removeItemFromCart(username, cartSessionId, productId); 
        }

        Cart cart = getOrCreateCart(username, cartSessionId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        if (product.getIsActive() == null || !product.getIsActive()) {
            throw new BadRequestException("Product '" + product.getName() + "' is currently unavailable.");
        }
        CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "ID " + productId + " in Cart", cart.getId()));

        
        if (product.getStock() == null || product.getStock() < newQuantity) {
            throw new BadRequestException("Insufficient stock for product '" + product.getName() + "'. Available: " + (product.getStock() != null ? product.getStock() : 0));
        }

        logger.debug("Updating quantity for product ID {} in cart ID {} to {}", productId, cart.getId(), newQuantity);
        cartItem.setQuantity(newQuantity);
        cartItemRepository.save(cartItem);

        return getCartDto(username, cartSessionId);
    }

    
    @Override
    public CartDTO removeItemFromCart(String username, String cartSessionId, Integer productId) {
        Cart cart = getOrCreateCart(username, cartSessionId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId)); 

        Optional<CartItem> cartItemOpt = cartItemRepository.findByCartAndProduct(cart, product);

        if (cartItemOpt.isPresent()) {
            CartItem cartItem = cartItemOpt.get();
            logger.info("Removing product ID {} from cart ID {}", productId, cart.getId());
            cart.getCartItems().remove(cartItem); 
            cartItemRepository.delete(cartItem); 
            
        } else {
            logger.warn("Product ID {} not found in cart ID {} for removal.", productId, cart.getId());
            
        }

        return getCartDto(username, cartSessionId);
    }

    
    @Override
    public CartDTO clearCart(String username, String cartSessionId) {
        Cart cart = getOrCreateCart(username, cartSessionId);
        logger.info("Clearing all items from cart ID: {}", cart.getId());
        if (!cart.getCartItems().isEmpty()) {
            cart.getCartItems().clear(); 
            cartItemRepository.deleteByCart(cart); 
            
        }
        
        CartDTO emptyCartDTO = new CartDTO(cart.getId());
        emptyCartDTO.calculateTotals();
        return emptyCartDTO;
    }

    
    @Override
    public CartDTO mergeGuestCartToUserCart(String guestCartSessionId, String username) {
        if (guestCartSessionId == null || guestCartSessionId.isBlank() || username == null) {
            logger.warn("Cannot merge cart with null/blank sessionId or null username.");
            return getCartDto(username, null); 
        }

        logger.info("Attempting to merge guest cart (session: {}) into user cart (username: {})", guestCartSessionId, username);

        Optional<Cart> guestCartOpt = cartRepository.findBySessionId(guestCartSessionId);
        if (guestCartOpt.isEmpty()) {
            logger.info("No guest cart found for session ID: {}. No merge needed.", guestCartSessionId);
            return getCartDto(username, null); 
        }

        Cart guestCart = guestCartOpt.get();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        Cart userCart = getOrCreateCart(username, null); 

        
        if (guestCart.getId().equals(userCart.getId())) {
            logger.warn("Guest cart and user cart are the same (ID: {}). Skipping merge, ensuring user association.", userCart.getId());
            if (userCart.getUser() == null) {
                userCart.setUser(user);
                userCart.setSessionId(null);
                cartRepository.save(userCart);
            }
            return getCartDto(username, null);
        }

        logger.info("Merging items from guest cart ID {} to user cart ID {}", guestCart.getId(), userCart.getId());

        
        List<CartItem> itemsToMerge = new java.util.ArrayList<>(guestCart.getCartItems());
        guestCart.getCartItems().clear(); 

        for (CartItem guestItem : itemsToMerge) {
            Product product = guestItem.getProduct();
            
            if (product == null || product.getIsActive() == null || !product.getIsActive()) {
                logger.warn("Skipping merge for item with product ID {} (product not found or inactive).", guestItem.getProduct() != null ? guestItem.getProduct().getId() : "unknown");
                
                cartItemRepository.delete(guestItem);
                continue;
            }

            Optional<CartItem> userItemOpt = cartItemRepository.findByCartAndProduct(userCart, product);
            int quantityToMerge = guestItem.getQuantity();

            if (userItemOpt.isPresent()) {
                
                CartItem userItem = userItemOpt.get();
                int combinedQuantity = userItem.getQuantity() + quantityToMerge;
                logger.debug("Product ID {} exists in user cart. Merging quantity: {} + {} = {}", product.getId(), userItem.getQuantity(), quantityToMerge, combinedQuantity);
                
                if (product.getStock() == null || product.getStock() < combinedQuantity) {
                    logger.warn("Insufficient stock after merging for product ID {}. Available: {}. Setting quantity to max available.", product.getId(), product.getStock());
                    userItem.setQuantity(product.getStock() != null ? product.getStock() : 0); 
                } else {
                    userItem.setQuantity(combinedQuantity);
                }
                cartItemRepository.save(userItem); 
                cartItemRepository.delete(guestItem); 

            } else {
                logger.debug("Product ID {} does not exist in user cart. Moving item from guest cart.", product.getId());
                
                
                if (product.getStock() == null || product.getStock() < quantityToMerge) {
                    logger.warn("Insufficient stock for product ID {} from guest cart. Available: {}. Skipping item.", product.getId(), product.getStock());
                    cartItemRepository.delete(guestItem); 
                    continue;
                }
                guestItem.setCart(userCart); 
                userCart.getCartItems().add(guestItem); 
                cartItemRepository.save(guestItem); 
            }
        }

        
        cartRepository.save(userCart);

        
        try {
            logger.info("Deleting guest cart ID: {}", guestCart.getId());
            cartRepository.delete(guestCart);
        } catch (Exception e) {
            
            logger.error("Error deleting guest cart ID: {}", guestCart.getId(), e);
        }

        return getCartDto(username, null); 
    }


    

    
    private CartItemDTO mapToCartItemDTO(CartItem item) {
        Product product = item.getProduct();
        if (product == null) {
            logger.error("CartItem ID {} refers to a non-existent Product. This item should be removed.", item.getId());
            
            
            return null; 
        }
        BigDecimal price = product.getPrice() != null ? product.getPrice() : BigDecimal.ZERO;
        BigDecimal lineTotal = price.multiply(BigDecimal.valueOf(item.getQuantity()));
        return new CartItemDTO(
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getImageUrl(),
                item.getQuantity(),
                price, 
                lineTotal
        );
    }

    @Override
    @Transactional(readOnly = true) 
    public BigDecimal calculateSubtotalForCart(String username, String cartSessionId) {
        logger.debug("Calculating subtotal for user: '{}', session: '{}'", username, cartSessionId);
        Cart cart = getOrCreateCart(username, cartSessionId); 
        BigDecimal total = BigDecimal.ZERO;

        if (cart.getCartItems() == null || cart.getCartItems().isEmpty()) {
            logger.debug("Cart ID {} is empty, subtotal is ZERO.", cart.getId());
            return total; 
        }

        
        
        List<CartItem> currentItems = new java.util.ArrayList<>(cart.getCartItems());
        List<Integer> productIds = currentItems.stream()
                .map(item -> item.getProduct().getId())
                .collect(Collectors.toList());

        
        Map<Integer, Product> productMap = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        for (CartItem item : currentItems) {
            Product product = productMap.get(item.getProduct().getId());
            
            if (product != null && product.getIsActive() != null && product.getIsActive()) {
                BigDecimal currentPrice = product.getPrice(); 
                if (currentPrice != null && item.getQuantity() != null && item.getQuantity() > 0) {
                    BigDecimal lineTotal = currentPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
                    total = total.add(lineTotal);
                    logger.trace("Item Product ID: {}, Qty: {}, Price: {}, LineTotal: {}, Current Cart Total: {}",
                            product.getId(), item.getQuantity(), currentPrice, lineTotal, total);
                } else {
                    logger.warn("Invalid price or quantity for CartItem ID {} (Product ID {}). Price: {}, Qty: {}. Skipping.",
                            item.getId(), product.getId(), currentPrice, item.getQuantity());
                }
            } else {
                logger.warn("Product ID {} not found, inactive, or has no price for CartItem ID {}. Excluding from subtotal.",
                        (product != null ? product.getId() : "unknown"), item.getId());
                
            }
        }
        logger.debug("Calculated subtotal for Cart ID {}: {}", cart.getId(), total);
        return total;
    }
}
