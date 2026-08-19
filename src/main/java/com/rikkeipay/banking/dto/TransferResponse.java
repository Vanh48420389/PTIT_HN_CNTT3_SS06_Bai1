package com.rikkeipay.banking.dto;

import java.util.UUID;

/**
 * Record TransferResponse đại diện cho kết quả giao dịch từ Core Banking RikkeiPay.
 *
 * @param transactionId Mã giao dịch duy nhất (UUID / Transaction Reference)
 * @param status        Trạng thái giao dịch: SUCCESS hoặc FAILED
 * @param message       Thông báo chi tiết phản hồi từ Core Banking
 */
public record TransferResponse(
        String transactionId,
        TransferStatus status,
        String message
) {
    /**
     * Tạo response chuyển khoản thành công với transactionId tự sinh.
     */
    public static TransferResponse success(String message) {
        return new TransferResponse(UUID.randomUUID().toString(), TransferStatus.SUCCESS, message);
    }

    /**
     * Tạo response chuyển khoản thành công với transactionId xác định.
     */
    public static TransferResponse success(String transactionId, String message) {
        return new TransferResponse(transactionId, TransferStatus.SUCCESS, message);
    }

    /**
     * Tạo response chuyển khoản thất bại.
     */
    public static TransferResponse failed(String message) {
        return new TransferResponse(UUID.randomUUID().toString(), TransferStatus.FAILED, message);
    }

    /**
     * Tạo response chuyển khoản thất bại kèm mã giao dịch.
     */
    public static TransferResponse failed(String transactionId, String message) {
        return new TransferResponse(transactionId, TransferStatus.FAILED, message);
    }
}
