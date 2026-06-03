package com.example.bt4.controller;

import com.example.bt4.dto.ApplyPromoRequest;
import com.example.bt4.dto.PromotionRequest;
import com.example.bt4.entity.Order;
import com.example.bt4.entity.Promotion;
import com.example.bt4.repository.OrderRepository;
import com.example.bt4.service.PromotionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promo")
@Slf4j
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;
    private final OrderRepository orderRepository;

    /**
     * POST /api/promo - Tạo mới chương trình khuyến mãi
     */
    @PostMapping
    public ResponseEntity<Promotion> createPromotion(@Valid @RequestBody PromotionRequest request) {
        log.info("Request POST /api/promo: code={}", request.getCode());
        Promotion promo = promotionService.createPromotion(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(promo);
    }

    /**
     * POST /api/promo/apply - Áp dụng mã giảm giá cho đơn hàng
     */
    @PostMapping("/apply")
    public ResponseEntity<Order> applyPromotion(@Valid @RequestBody ApplyPromoRequest request) {
        log.info("Request POST /api/promo/apply: orderId={}, promoCode={}", request.getOrderId(), request.getPromoCode());
        Order order = promotionService.applyPromotion(request);
        return ResponseEntity.ok(order);
    }

    /**
     * POST /api/promo/orders - Tạo đơn hàng test (helper)
     */
    @PostMapping("/orders")
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        log.info("Request POST /api/promo/orders: totalAmount={}", order.getTotalAmount());
        order.setFinalAmount(order.getTotalAmount());
        order.setDiscountAmount(0.0);
        Order saved = orderRepository.save(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
