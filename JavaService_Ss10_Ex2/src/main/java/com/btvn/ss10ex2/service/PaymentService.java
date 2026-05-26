package com.btvn.ss10ex2.service;

import com.btvn.ss10ex2.model.entity.Order;
import com.btvn.ss10ex2.model.entity.User;
import com.btvn.ss10ex2.model.entity.UserAccount;
import com.btvn.ss10ex2.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {
    private final UserAccountRepository accountRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public UserAccount createAccount(Long userId, Double balance) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy User với ID: " + userId));

        UserAccount account = new UserAccount();
        account.setUser(user);
        account.setBalance(balance);
        return accountRepository.save(account);
    }

    public Order createOrder(Long userId, Double totalAmount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy User với ID: " + userId));

        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(totalAmount);
        order.setStatus("PENDING");
        return orderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void processPayment(Long orderId, Long userId, Double amount) {
        log.info("Bắt đầu xử lý thanh toán: OrderId={}, UserId={}, Amount={}", orderId, userId, amount);

        // loi he thong
        if (amount == 9999) {
            RuntimeException dbException = new RuntimeException("Đứt kết nối DB - Hệ thống sập tạm thời!");
            log.error("LỖI HỆ THỐNG CƠ SỞ DỮ LIỆU: Không thể thực thi giao dịch thanh toán này!", dbException);
            throw dbException;
        }

        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            log.warn("CẢNH BÁO: Thanh toán thất bại. Không tìm thấy OrderId={}", orderId);
            throw new IllegalArgumentException("Đơn hàng không tồn tại trên hệ thống!");
        }

        if ("PAID".equalsIgnoreCase(order.getStatus())) {
            log.warn("CẢNH BÁO: Đơn hàng OrderId={} đã được thanh toán từ trước. Không thực hiện lại!", orderId);
            throw new IllegalArgumentException("Đơn hàng này đã được thanh toán hoàn tất!");
        }

        if (!order.getUser().getId().equals(userId)) {
            log.warn("CẢNH BÁO: Sai thông tin sở hữu. Người dùng UserId={} không có quyền thanh toán cho OrderId={} (Thuộc về UserId={})",
                    userId, orderId, order.getUser().getId());
            throw new IllegalArgumentException("Bạn không có quyền sở hữu và thanh toán cho đơn hàng này!");
        }

        UserAccount account = accountRepository.findByUserId(userId).orElse(null);
        if (account == null) {
            log.warn("CẢNH BÁO: Người dùng UserId={} chưa kích hoạt tài khoản thanh toán!", userId);
            throw new IllegalArgumentException("Tài khoản thanh toán của người dùng không tồn tại!");
        }

        if (account.getBalance() < amount) {
            log.warn("CẢNH BÁO: Giao dịch thất bại. Tài khoản của UserId={} không đủ số dư. Hiện tại: {}, Yêu cầu: {}",
                    userId, account.getBalance(), amount);
            throw new IllegalArgumentException("Số dư tài khoản không đủ để thực hiện thanh toán đơn hàng!");
        }

        account.setBalance(account.getBalance() - amount);
        accountRepository.save(account);

        order.setStatus("PAID");
        orderRepository.save(order);

        log.info("Thành công: Thanh toán hợp lệ! Tài khoản UserId={} đã bị trừ {}. Đơn hàng OrderId={} chuyển sang trạng thái PAID.",
                userId, amount, orderId);
    }
}