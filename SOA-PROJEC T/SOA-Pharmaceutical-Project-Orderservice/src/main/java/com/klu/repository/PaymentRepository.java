package com.klu.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.klu.entity.Payment;
import com.klu.entity.PaymentStatus;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    boolean existsByOrder_IdAndPaymentStatus(Long orderId, PaymentStatus paymentStatus);

    List<Payment> findByOrder_UserIdOrderByCreatedAtDesc(Long userId);

    @Modifying
    @Query("delete from Payment payment where payment.order.id = :orderId")
    void deleteByOrderId(@Param("orderId") Long orderId);
}
