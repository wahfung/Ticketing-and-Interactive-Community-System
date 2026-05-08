package com.manzhan.service;

import com.manzhan.entity.Order;
import com.manzhan.entity.User;
import com.manzhan.entity.Exhibition;
import com.manzhan.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final ExhibitionService exhibitionService;
    
    @Transactional
    public Order createOrder(User user, Exhibition exhibition, int quantity) {
        if (!exhibitionService.hasAvailableTickets(exhibition.getId(), quantity)) {
            throw new RuntimeException("票数不足");
        }
        Order order = new Order();
        order.setUser(user);
        order.setExhibition(exhibition);
        order.setQuantity(quantity);
        order.setTotalAmount(exhibition.getPrice().multiply(BigDecimal.valueOf(quantity)));
        Order saved = orderRepository.save(order);
        exhibitionService.updateSoldTickets(exhibition.getId(), quantity);
        return saved;
    }
    
    public List<Order> findByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    public Optional<Order> findByOrderNo(String orderNo) {
        return orderRepository.findByOrderNo(orderNo);
    }
    
    @Transactional
    public Order payOrder(String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo)
            .orElseThrow(() -> new RuntimeException("订单不存在"));
        order.setStatus("paid");
        order.setPaidAt(LocalDateTime.now());
        return orderRepository.save(order);
    }
}
