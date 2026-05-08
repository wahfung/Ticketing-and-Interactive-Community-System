package com.manzhan.controller;

import com.manzhan.entity.Order;
import com.manzhan.entity.User;
import com.manzhan.entity.Exhibition;
import com.manzhan.service.OrderService;
import com.manzhan.service.UserService;
import com.manzhan.service.ExhibitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    private final UserService userService;
    private final ExhibitionService exhibitionService;
    
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Long exhibitionId = Long.valueOf(request.get("exhibitionId").toString());
            int quantity = Integer.parseInt(request.get("quantity").toString());
            
            User user = userService.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
            Exhibition exhibition = exhibitionService.findById(exhibitionId).orElseThrow(() -> new RuntimeException("漫展不存在"));
            
            Order order = orderService.createOrder(user, exhibition, quantity);
            return ResponseEntity.ok(Map.of("success", true, "order", order));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getUserOrders(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.findByUserId(userId));
    }
    
    @PostMapping("/{orderNo}/pay")
    public ResponseEntity<?> payOrder(@PathVariable String orderNo) {
        try {
            Order order = orderService.payOrder(orderNo);
            return ResponseEntity.ok(Map.of("success", true, "order", order));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
