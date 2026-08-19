package com.rikkeipay.banking;

import com.rikkeipay.banking.dto.TransferRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Kiểm thử Ràng buộc Dữ liệu (Validation) trên TransferRequest Record")
class TransferRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("1. Request HỢP LỆ - Đầy đủ thông tin, số tiền > 10,000 VND, mã ngân hàng hợp lệ")
    void testValidTransferRequest() {
        TransferRequest request = new TransferRequest(
                "ACC_SENDER_001",
                "1029384756",
                "VCB",
                new BigDecimal("500000"),
                "Chuyen khoan mua sach ky thuat AI"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty(), "Request hợp lệ không được có lỗi vi phạm");
    }

    @Nested
    @DisplayName("Kiểm thử Ràng buộc Số tiền (amount)")
    class AmountValidationTests {

        @Test
        @DisplayName("Số tiền 5,000 VND (< 10,000 VND) -> BỊ CHẶN")
        void testAmountLessThan10000() {
            TransferRequest request = new TransferRequest(
                    "ACC_SENDER_001",
                    "1029384756",
                    "TCB",
                    new BigDecimal("5000"),
                    "Chuyen 5k"
            );

            Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("amount")
                    && v.getMessage().contains("lớn hơn 10,000 VND")));
        }

        @Test
        @DisplayName("Số tiền đúng 10,000 VND (Yêu cầu > 10,000 VND) -> BỊ CHẶN")
        void testAmountExact10000() {
            TransferRequest request = new TransferRequest(
                    "ACC_SENDER_001",
                    "1029384756",
                    "MB",
                    new BigDecimal("10000"),
                    "Chuyen dung 10k"
            );

            Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("amount")));
        }

        @Test
        @DisplayName("Số tiền 10,000.01 VND (> 10,000 VND) -> HỢP LỆ")
        void testAmountBoundaryValid() {
            TransferRequest request = new TransferRequest(
                    "ACC_SENDER_001",
                    "1029384756",
                    "MB",
                    new BigDecimal("10000.01"),
                    "Chuyen 10k le"
            );

            Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
            assertTrue(violations.isEmpty());
        }

        @Test
        @DisplayName("Số tiền null -> BỊ CHẶN")
        void testAmountNull() {
            TransferRequest request = new TransferRequest(
                    "ACC_SENDER_001",
                    "1029384756",
                    "MB",
                    null,
                    "Chuyen tien khong ghi so tien"
            );

            Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("amount")));
        }
    }

    @Nested
    @DisplayName("Kiểm thử Ràng buộc Mã ngân hàng (bankCode)")
    class BankCodeValidationTests {

        @ParameterizedTest(name = "Mã ngân hàng hợp lệ: {0}")
        @ValueSource(strings = {"VCB", "TCB", "MB", "ACB", "BIDV", "CTG", "VPB", "TPB", "STB", "VIB", "SHB", "MSB", "OCB", "HDB"})
        void testValidBankCodes(String bankCode) {
            TransferRequest request = new TransferRequest(
                    "ACC_SENDER_001",
                    "1029384756",
                    bankCode,
                    new BigDecimal("50000"),
                    "Chuyen tien"
            );

            Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
            assertTrue(violations.isEmpty(), "Mã ngân hàng " + bankCode + " phải hợp lệ");
        }

        @Test
        @DisplayName("Mã ngân hàng không tồn tại trong danh sách (XYZ_BANK) -> BỊ CHẶN")
        void testInvalidBankCode() {
            TransferRequest request = new TransferRequest(
                    "ACC_SENDER_001",
                    "1029384756",
                    "XYZ_BANK",
                    new BigDecimal("50000"),
                    "Chuyen ngan hang la"
            );

            Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("bankCode")));
        }

        @Test
        @DisplayName("Mã ngân hàng để trống -> BỊ CHẶN")
        void testBlankBankCode() {
            TransferRequest request = new TransferRequest(
                    "ACC_SENDER_001",
                    "1029384756",
                    "",
                    new BigDecimal("50000"),
                    "Chuyen khong co ma ngan hang"
            );

            Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("bankCode")));
        }
    }

    @Nested
    @DisplayName("Kiểm thử Ràng buộc Số tài khoản nhận & Tài khoản nguồn")
    class AccountNumberValidationTests {

        @Test
        @DisplayName("Số tài khoản nhận để trống -> BỊ CHẶN")
        void testBlankReceiverAccountNumber() {
            TransferRequest request = new TransferRequest(
                    "ACC_SENDER_001",
                    "",
                    "VCB",
                    new BigDecimal("50000"),
                    "Chuyen tien thieu STK"
            );

            Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("receiverAccountNumber")));
        }

        @Test
        @DisplayName("Số tài khoản nhận chứa ký tự chữ không hợp lệ (ABC123) -> BỊ CHẶN")
        void testInvalidReceiverAccountNumberPattern() {
            TransferRequest request = new TransferRequest(
                    "ACC_SENDER_001",
                    "ABC123XYZ",
                    "VCB",
                    new BigDecimal("50000"),
                    "STK chua chu"
            );

            Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("receiverAccountNumber")));
        }

        @Test
        @DisplayName("ID tài khoản nguồn để trống -> BỊ CHẶN")
        void testBlankSenderAccountId() {
            TransferRequest request = new TransferRequest(
                    "   ",
                    "1029384756",
                    "VCB",
                    new BigDecimal("50000"),
                    "Chuyen tien khong co sender"
            );

            Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("senderAccountId")));
        }
    }
}
