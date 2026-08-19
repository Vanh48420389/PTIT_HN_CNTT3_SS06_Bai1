package com.rikkeipay.banking.runner;

import com.rikkeipay.banking.dto.TransferRequest;
import com.rikkeipay.banking.dto.TransferResponse;
import com.rikkeipay.banking.service.TransferService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Runner mô phỏng các kịch bản chuyển khoản từ AI Agent đến Core Banking,
 * chứng minh cơ chế Jakarta Bean Validation chặn đứng các request không hợp lệ.
 */
@Component
public class ValidationDemonstrationRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ValidationDemonstrationRunner.class);

    private final Validator validator;
    private final TransferService transferService;

    public ValidationDemonstrationRunner(Validator validator, TransferService transferService) {
        this.validator = validator;
        this.transferService = transferService;
    }

    @Override
    public void run(String... args) {
        System.out.println("\n=========================================================================================");
        System.out.println("   DEMO: RIKKEIPAY BANKING - KIỂM THỬ VALIDATION RÀNG BUỘC DỮ LIỆU DTO CHUYỂN KHOẢN      ");
        System.out.println("=========================================================================================\n");

        // Test Case 1: Giao dịch hợp lệ
        TransferRequest validRequest = new TransferRequest(
                "ACC_SENDER_8888",
                "0123456789",
                "VCB",
                new BigDecimal("500000"),
                "Chuyen tien mua laptop"
        );
        validateAndProcess("KỊCH BẢN 1: Request HỢP LỆ (Số tiền 500,000 VND, Ngân hàng VCB)", validRequest);

        // Test Case 2: Vi phạm số tiền <= 10,000 VND (Ví dụ: 5,000 VND)
        TransferRequest invalidAmountRequest = new TransferRequest(
                "ACC_SENDER_8888",
                "0123456789",
                "TCB",
                new BigDecimal("5000"),
                "Chuyen tien ca phe"
        );
        validateAndProcess("KỊCH BẢN 2: Request LỖI - Số tiền 5,000 VND (<= 10,000 VND)", invalidAmountRequest);

        // Test Case 3: Vi phạm số tiền đúng 10,000 VND (Yêu cầu phải LỚN HƠN 10,000 VND)
        TransferRequest exactLimitAmountRequest = new TransferRequest(
                "ACC_SENDER_8888",
                "0123456789",
                "MB",
                new BigDecimal("10000"),
                "Chuyen dung 10k"
        );
        validateAndProcess("KỊCH BẢN 3: Request LỖI - Số tiền đúng 10,000 VND (Yêu cầu > 10,000 VND)", exactLimitAmountRequest);

        // Test Case 4: Vi phạm mã ngân hàng không hợp lệ (Ví dụ: "XYZ_BANK")
        TransferRequest invalidBankRequest = new TransferRequest(
                "ACC_SENDER_8888",
                "0987654321",
                "XYZ_UNKNOWN_BANK",
                new BigDecimal("200000"),
                "Chuyen tien toi ngan hang la"
        );
        validateAndProcess("KỊCH BẢN 4: Request LỖI - Mã ngân hàng 'XYZ_UNKNOWN_BANK' không nằm trong danh sách hỗ trợ", invalidBankRequest);

        // Test Case 5: Vi phạm số tài khoản nhận để trống và ID tài khoản nguồn để trống
        TransferRequest blankAccountsRequest = new TransferRequest(
                "",
                "",
                "ACB",
                new BigDecimal("50000"),
                "Chuyen thieu thong tin tai khoan"
        );
        validateAndProcess("KỊCH BẢN 5: Request LỖI - Để trống số tài khoản nhận và ID tài khoản nguồn", blankAccountsRequest);

        // Test Case 6: Vi phạm tổng hợp (Số tiền âm, STK nhận sai định dạng, mã bank sai)
        TransferRequest multipleErrorsRequest = new TransferRequest(
                null,
                "ABC",
                "INVALID_BANK",
                new BigDecimal("-50000"),
                "Chuyen tien voi nhieu loi cung luc"
        );
        validateAndProcess("KỊCH BẢN 6: Request LỖI TỔNG HỢP - Sender null, Amount âm, STK chữ, Bank sai", multipleErrorsRequest);

        System.out.println("=========================================================================================");
        System.out.println("   KẾT THÚC DEMO KIỂM THỬ VALIDATION RÀNG BUỘC DỮ LIỆU                                   ");
        System.out.println("=========================================================================================\n");
    }

    private void validateAndProcess(String scenarioName, TransferRequest request) {
        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.println("▶ " + scenarioName);
        System.out.println("  Dữ liệu Request: " + request);

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);

        if (violations.isEmpty()) {
            System.out.println("  [VALIDATION STATUS]: \u001B[32mPASSED (Hợp lệ, cho phép gửi sang Core Banking)\u001B[0m");
            TransferResponse response = transferService.executeTransfer(request);
            System.out.println("  [KẾT QUẢ TỪ CORE BANKING]: " + response);
        } else {
            System.out.println("  [VALIDATION STATUS]: \u001B[31mBLOCKED (Bị chặn do vi phạm ràng buộc dữ liệu)\u001B[0m");
            System.out.println("  [DANH SÁCH VI PHẠM (" + violations.size() + " lỗi)]:");
            int count = 1;
            for (ConstraintViolation<TransferRequest> violation : violations) {
                System.out.println("    " + count++ + ". Thuộc tính: [" + violation.getPropertyPath() + "] "
                        + "-> Giá trị không hợp lệ: '" + violation.getInvalidValue() + "' "
                        + "-> Thông báo: " + violation.getMessage());
            }
        }
        System.out.println("-----------------------------------------------------------------------------------------\n");
    }
}
