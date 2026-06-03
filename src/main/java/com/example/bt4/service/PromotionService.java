package com.example.bt4.service;

import com.example.bt4.dto.ApplyPromoRequest;
import com.example.bt4.dto.PromotionRequest;
import com.example.bt4.entity.Order;
import com.example.bt4.entity.Promotion;
import com.example.bt4.exception.BusinessException;
import com.example.bt4.repository.OrderRepository;
import com.example.bt4.repository.PromotionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class PromotionService {

    private final PromotionRepository promotionRepository;
    private final OrderRepository orderRepository;

    /**
     * Tạo mới chương trình khuyến mãi
     */
    public Promotion createPromotion(PromotionRequest request) {
        log.info("Tạo khuyến mãi mới: code={}, discountPercent={}, isActive={}",
                request.getCode(), request.getDiscountPercent(), request.getIsActive());

        Promotion promotion = Promotion.builder()
                .code(request.getCode())
                .discountPercent(request.getDiscountPercent())
                .isActive(request.getIsActive())
                .build();
        Promotion saved = promotionRepository.save(promotion);
        log.info("Tạo khuyến mãi thành công: id={}, code={}", saved.getId(), saved.getCode());
        return saved;
    }

    /**
     * Áp dụng mã giảm giá cho đơn hàng
     * Bẫy dữ liệu:
     * - promoCode = "EXPIRED" -> ném BusinessException (HTTP 400)
     * - promoCode = "CRASH" -> ném NullPointerException (HTTP 500)
     */
    @Transactional
    public Order applyPromotion(ApplyPromoRequest request) {
        log.info("Áp dụng mã giảm giá: orderId={}, promoCode={}", request.getOrderId(), request.getPromoCode());

        // Bẫy dữ liệu: CRASH -> NullPointerException
        if ("CRASH".equals(request.getPromoCode())) {
            log.debug("Kích hoạt bẫy CRASH");
            throw new NullPointerException("Simulated system crash for testing");
        }

        // Bẫy dữ liệu: EXPIRED -> BusinessException
        if ("EXPIRED".equals(request.getPromoCode())) {
            log.debug("Kích hoạt bẫy EXPIRED");
            throw new BusinessException("Mã khuyến mãi EXPIRED đã hết hạn hoặc bị vô hiệu hóa");
        }

        // Kiểm tra đơn hàng tồn tại
        Order order = orderRepository.findById(request.getOrderId()).orElse(null);
        if (order == null) {
            throw new BusinessException("Không tìm thấy đơn hàng với orderId=" + request.getOrderId());
        }

        // Kiểm tra mã khuyến mãi tồn tại
        Promotion promotion = promotionRepository.findByCode(request.getPromoCode()).orElse(null);
        if (promotion == null) {
            throw new BusinessException("Mã khuyến mãi '" + request.getPromoCode() + "' không tồn tại");
        }

        // Kiểm tra trạng thái isActive
        if (!promotion.getIsActive()) {
            throw new BusinessException("Mã khuyến mãi '" + request.getPromoCode() + "' đã bị vô hiệu hóa");
        }

        // Tính toán số tiền được giảm
        double discountAmount = order.getTotalAmount() * promotion.getDiscountPercent() / 100.0;
        double finalAmount = order.getTotalAmount() - discountAmount;

        order.setDiscountAmount(discountAmount);
        order.setFinalAmount(finalAmount);
        Order saved = orderRepository.save(order);

        log.info("Áp dụng mã giảm giá thành công: orderId={}, promoCode={}, discountAmount={}, finalAmount={}",
                saved.getId(), request.getPromoCode(), discountAmount, finalAmount);
        return saved;
    }
}
