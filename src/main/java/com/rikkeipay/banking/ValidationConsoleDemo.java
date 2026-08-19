package com.rikkeipay.banking;

import com.rikkeipay.banking.dto.TransferRequest;
import com.rikkeipay.banking.dto.TransferResponse;
import com.rikkeipay.banking.service.TransferService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Lớp chạy độc lập (Standalone Main) để minh chứng cơ chế Validation chặn đứng request lỗi.
 */
public class ValidationConsoleDemo {

    public static void main(String[] args) {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        TransferService transferService = new TransferService();

        System.out.println("=========================================================================================");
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
        testScenario(validator, transferService, "KỊCH BẢN 1: Request HỢP LỆ (Số tiền 500,000 VND, Ngân hàng VCB)", validRequest);

        // Test Case 2: Vi phạm số tiền <= 10,000 VND (Ví dụ: 5,000 VND)
        TransferRequest invalidAmountRequest = new TransferRequest(
                "ACC_SENDER_8888",
                "0123456789",
                "TCB",
                new BigDecimal("5000"),
                "Chuyen tien ca phe"
        );
        testScenario(validator, transferService, "KỊCH BẢN 2: Request LỖI - Số tiền 5,000 VND (<= 10,000 VND)", invalidAmountRequest);

        // Test Case 3: Vi phạm số tiền đúng 10,000 VND (Yêu cầu phải LỚN HƠN 10,000 VND)
        TransferRequest exactLimitAmountRequest = new TransferRequest(
                "ACC_SENDER_8888",
                "0123456789",
                "MB",
                new BigDecimal("10000"),
                "Chuyen dung 10k"
        );
        testScenario(validator, transferService, "KỊCH BẢN 3: Request LỖI - Số tiền đúng 10,000 VND (Yêu cầu > 10,000 VND)", exactLimitAmountRequest);

        // Test Case 4: Vi phạm mã ngân hàng không hợp lệ (Ví dụ: "XYZ_BANK")
        TransferRequest invalidBankRequest = new TransferRequest(
                "ACC_SENDER_8888",
                "0987654321",
                "XYZ_UNKNOWN_BANK",
                new BigDecimal("200000"),
                "Chuyen tien toi ngan hang la"
        );
        testScenario(validator, transferService, "KỊCH BẢN 4: Request LỖI - Mã ngân hàng 'XYZ_UNKNOWN_BANK' không nằm trong danh sách hỗ trợ", invalidBankRequest);

        // Test Case 5: Vi phạm số tài khoản nhận để trống và ID tài khoản nguồn để trống
        TransferRequest blankAccountsRequest = new TransferRequest(
                "",
                "",
                "ACB",
                new BigDecimal("50000"),
                "Chuyen thieu thong tin tai khoan"
        );
        testScenario(validator, transferService, "KỊCH BẢN 5: Request LỖI - Để trống số tài khoản nhận và ID tài khoản nguồn", blankAccountsRequest);

        // Test Case 6: Vi phạm tổng hợp (Sender rỗng, STK nhận sai định dạng chữ cái, Bank sai, Amount âm)
        TransferRequest multipleErrorsRequest = new TransferRequest(
                null,
                "ABC_INVALID_STK",
                "INVALID_BANK",
                new BigDecimal("-50000"),
                "Chuyen tien voi nhieu loi cung luc"
        );
        testScenario(validator, transferService, "KỊCH BẢN 6: Request LỖI TỔNG HỢP - Sender null, Amount âm, STK chữ, Bank sai", multipleErrorsRequest);

        System.out.println("=========================================================================================");
        System.out.println("   KẾT THÚC DEMO KIỂM THỬ VALIDATION RÀNG BUỘC DỮ LIỆU                                   ");
        System.out.println("=========================================================================================\n");
    }

    private static void testScenario(Validator validator, TransferService transferService, String scenarioName, TransferRequest request) {
        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.println("▶ " + scenarioName);
        System.out.println("  Dữ liệu TransferRequest: " + request);

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);

        if (violations.isEmpty()) {
            System.out.println("  [VALIDATION STATUS]: PASSED (Hợp lệ, cho phép gửi sang Core Banking)");
            TransferResponse response = transferService.executeTransfer(request);
            System.out.println("  [KẾT QUẢ TỪ CORE BANKING]: " + response);
        } else {
            System.out.println("  [VALIDATION STATUS]: BLOCKED (Bị chặn do vi phạm ràng buộc dữ liệu)");
            System.out.println("  [DANH SÁCH VI PHẠM (" + violations.size() + " lỗi)]:");
            int count = 1;
            for (ConstraintViolation<TransferRequest> violation : violations) {
                System.out.println("    " + count++ + ". Thuộc tính: [" + violation.getPropertyPath() + "] "
                        + "-> Giá trị không hợp lệ: '" + violation.getInvalidValue() + "' "
                        + "-> Thông báo lỗi: " + violation.getMessage());
            }
        }
        System.out.println("-----------------------------------------------------------------------------------------\n");
    }
}
