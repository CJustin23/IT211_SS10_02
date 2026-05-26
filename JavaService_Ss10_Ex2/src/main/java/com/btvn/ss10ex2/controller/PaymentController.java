package com.btvn.ss10ex2.controller;

import com.btvn.ss10ex2.model.dto.ApiDataResponse;
import com.btvn.ss10ex2.model.entity.Order;
import com.btvn.ss10ex2.model.entity.UserAccount;
import com.btvn.ss10ex2.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/accounts")
    public ResponseEntity<ApiDataResponse<UserAccount>> createAccount(@RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        Double balance = Double.valueOf(body.get("balance").toString());

        UserAccount account = paymentService.createAccount(userId, balance);

        ApiDataResponse<UserAccount> response = ApiDataResponse.<UserAccount>builder()
                .success(true)
                .message("Khởi tạo tài khoản thanh toán thành công.")
                .data(account)
                .httpStatus(HttpStatus.CREATED)
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/orders")
    public ResponseEntity<ApiDataResponse<Order>> createOrder(@RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        Double totalAmount = Double.valueOf(body.get("totalAmount").toString());

        Order order = paymentService.createOrder(userId, totalAmount);

        ApiDataResponse<Order> response = ApiDataResponse.<Order>builder()
                .success(true)
                .message("Tạo đơn hàng mới ở trạng thái PENDING thành công.")
                .data(order)
                .httpStatus(HttpStatus.CREATED)
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/payment/pay")
    public ResponseEntity<ApiDataResponse<String>> pay(@RequestBody Map<String, Object> body) {
        Long orderId = Long.valueOf(body.get("orderId").toString());
        Long userId = Long.valueOf(body.get("userId").toString());
        Double amount = Double.valueOf(body.get("amount").toString());

        try {
            paymentService.processPayment(orderId, userId, amount);

            ApiDataResponse<String> response = ApiDataResponse.<String>builder()
                    .success(true)
                    .message("Thành công: Đã trừ tiền tài khoản và chuyển đơn hàng sang trạng thái PAID.")
                    .data("Thanh toán hoàn tất!")
                    .httpStatus(HttpStatus.OK)
                    .build();
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException ex) {
            ApiDataResponse<String> response = ApiDataResponse.<String>builder()
                    .success(false)
                    .message("Thất bại do lỗi nghiệp vụ người dùng.")
                    .error(ex.getMessage())
                    .httpStatus(HttpStatus.BAD_REQUEST)
                    .build();
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);

        } catch (Exception ex) {
            ApiDataResponse<String> response = ApiDataResponse.<String>builder()
                    .success(false)
                    .message("Hệ thống gặp sự cố, vui lòng liên hệ admin!")
                    .error(ex.getMessage())
                    .httpStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}