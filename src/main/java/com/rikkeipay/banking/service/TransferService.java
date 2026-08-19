package com.rikkeipay.banking.service;

import com.rikkeipay.banking.dto.TransferRequest;
import com.rikkeipay.banking.dto.TransferResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.UUID;

/**
 * Service mô phỏng xử lý nghiệp vụ Core Banking RikkeiPay.
 */
@Service
public class TransferService {

    private static final Logger log = LoggerFactory.getLogger(TransferService.class);
    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    public TransferResponse executeTransfer(TransferRequest request) {
        log.info(">>> [CORE BANKING] Tiếp nhận giao dịch chuyển khoản:");
        log.info("    - Tài khoản nguồn: {}", request.senderAccountId());
        log.info("    - Tài khoản thụ hưởng: {}", request.receiverAccountNumber());
        log.info("    - Ngân hàng thụ hưởng: {}", request.bankCode());
        log.info("    - Số tiền: {}", CURRENCY_FORMAT.format(request.amount()));
        log.info("    - Nội dung: {}", request.description() != null ? request.description() : "Chuyen tien");

        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String message = String.format("Giao dịch thành công: Đã chuyển %s đến STK %s (%s).",
                CURRENCY_FORMAT.format(request.amount()),
                request.receiverAccountNumber(),
                request.bankCode());

        log.info(">>> [CORE BANKING] Giao dịch {} xử lý THÀNH CÔNG.", transactionId);

        return TransferResponse.success(transactionId, message);
    }
}
