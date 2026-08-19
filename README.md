# BÀI 1: THIẾT KẾ DTO & RÀNG BUỘC DỮ LIỆU GIAO DỊCH CHUYỂN KHOẢN (RIKKEIPAY)

> **Hệ sinh thái:** RIKKEI INTELLIGENT BANKING & ASSISTANT SUITE (RikkeiPay)  
> **Module:** Core Transfer DTO & Data Validation  
> **Java Version:** Java 17+ (Tương thích Java 21 / 25)  
> **Framework:** Spring Boot 4.1.0, Jakarta Bean Validation (Hibernate Validator)  

---

## 1. Bối cảnh & Mục tiêu

Trong hệ sinh thái **RikkeiPay**, AI Banking Assistant đóng vai trò tiếp nhận các câu lệnh ngôn ngữ tự nhiên từ khách hàng (thông qua LLM / Function Calling) và chuyển đổi thành các yêu cầu giao dịch chuyển khoản ngân hàng có cấu trúc.

Để đảm bảo an toàn tuyệt đối và tính toàn vẹn dữ liệu trước khi gửi sang hệ thống **Core Banking**, mọi dữ liệu trích xuất từ AI bắt buộc phải được ánh xạ vào các **Java Record DTO** có kiểu dữ liệu chặt chẽ và áp dụng cơ chế **Bean Validation (Jakarta Validation)** để phòng thủ dữ liệu đầu vào.

---

## 2. Cấu trúc Thư mục Dự án

```
Lesion06/Bai01/
├── build.gradle                               # Cấu hình Gradle & Dependencies
├── settings.gradle                            # Cấu hình Project Name
├── gradlew & gradlew.bat                      # Gradle Wrapper
├── README.md                                  # Tài liệu chi tiết & Minh chứng chạy
└── src/
    ├── main/
    │   ├── java/com/rikkeipay/banking/
    │   │   ├── dto/
    │   │   │   ├── TransferRequest.java       # Java Record DTO Yêu cầu chuyển khoản (có Validation)
    │   │   │   ├── TransferResponse.java      # Java Record DTO Kết quả giao dịch Core Banking
    │   │   │   ├── TransferStatus.java        # Enum trạng thái (SUCCESS, FAILED)
    │   │   │   └── ValidationErrorResponse.java # DTO chuẩn hóa lỗi Validation API
    │   │   ├── controller/
    │   │   │   └── TransferController.java    # REST API Endpoint /api/v1/transfers (@Valid)
    │   │   ├── service/
    │   │   │   └── TransferService.java       # Xử lý nghiệp vụ Core Banking
    │   │   ├── exception/
    │   │   │   └── GlobalExceptionHandler.java# Bắt MethodArgumentNotValidException trả về HTTP 400
    │   │   ├── runner/
    │   │   │   └── ValidationDemonstrationRunner.java # Tự động chạy minh họa khi khởi động
    │   │   ├── ValidationConsoleDemo.java     # Lớp Java Main độc lập minh chứng Validation
    │   │   └── RikkeiPayBankingApplication.java # Spring Boot Application Main Class
    │   └── resources/
    │       └── application.properties         # Cấu hình ứng dụng
    └── test/
        └── java/com/rikkeipay/banking/
            ├── TransferRequestValidationTest.java      # Bộ kiểm thử đơn vị Jakarta Validation
            └── TransferControllerIntegrationTest.java  # Bộ kiểm thử tích hợp REST API MockMvc
```

---

## 3. Chi tiết Mã Nguồn Java Records

### 3.1. `TransferRequest.java` (Java Record với Ràng buộc Validation)

```java
package com.rikkeipay.banking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Record TransferRequest đại diện cho yêu cầu chuyển khoản ngân hàng trong hệ sinh thái RikkeiPay.
 */
public record TransferRequest(
        @NotBlank(message = "ID tài khoản nguồn (senderAccountId) không được để trống")
        String senderAccountId,

        @NotBlank(message = "Số tài khoản nhận (receiverAccountNumber) không được để trống")
        @Pattern(regexp = "^[0-9]{6,20}$", message = "Số tài khoản nhận phải từ 6 đến 20 chữ số hợp lệ")
        String receiverAccountNumber,

        @NotBlank(message = "Mã ngân hàng nhận (bankCode) không được để trống")
        @Pattern(
                regexp = "^(?i)(VCB|TCB|MB|ACB|BIDV|CTG|VPB|TPB|STB|VIB|SHB|MSB|OCB|HDB)$",
                message = "Mã ngân hàng không hợp lệ. Danh sách hợp lệ: VCB, TCB, MB, ACB, BIDV, CTG, VPB, TPB, STB, VIB, SHB, MSB, OCB, HDB"
        )
        String bankCode,

        @NotNull(message = "Số tiền chuyển khoản (amount) không được để trống")
        @DecimalMin(value = "10000", inclusive = false, message = "Số tiền chuyển khoản phải lớn hơn 10,000 VND")
        BigDecimal amount,

        @Size(max = 255, message = "Nội dung chuyển khoản tối đa 255 ký tự")
        String description
) {
    public TransferRequest {
        if (senderAccountId != null) senderAccountId = senderAccountId.trim();
        if (receiverAccountNumber != null) receiverAccountNumber = receiverAccountNumber.trim();
        if (bankCode != null) bankCode = bankCode.trim().toUpperCase();
        if (description != null) description = description.trim();
    }
}
```

### 3.2. `TransferResponse.java` (Java Record Kết quả Giao dịch)

```java
package com.rikkeipay.banking.dto;

import java.util.UUID;

/**
 * Record TransferResponse đại diện cho kết quả giao dịch từ Core Banking RikkeiPay.
 */
public record TransferResponse(
        String transactionId,
        TransferStatus status,
        String message
) {
    public static TransferResponse success(String message) {
        return new TransferResponse(UUID.randomUUID().toString(), TransferStatus.SUCCESS, message);
    }

    public static TransferResponse success(String transactionId, String message) {
        return new TransferResponse(transactionId, TransferStatus.SUCCESS, message);
    }

    public static TransferResponse failed(String message) {
        return new TransferResponse(UUID.randomUUID().toString(), TransferStatus.FAILED, message);
    }

    public static TransferResponse failed(String transactionId, String message) {
        return new TransferResponse(transactionId, TransferStatus.FAILED, message);
    }
}
```

---

## 4. Bảng Tổng Hợp Ràng Buộc Dữ Liệu (Validation Rules)

| Thuộc tính | Kiểu dữ liệu | Ràng buộc Validation | Ý nghĩa nghiệp vụ |
| :--- | :--- | :--- | :--- |
| `senderAccountId` | `String` | `@NotBlank` | Bắt buộc phải có ID tài khoản người dùng đang đăng nhập. |
| `receiverAccountNumber` | `String` | `@NotBlank`, `@Pattern(regexp = "^[0-9]{6,20}$")` | Bắt buộc không rỗng, chỉ gồm từ 6 - 20 chữ số. |
| `bankCode` | `String` | `@NotBlank`, `@Pattern(regexp = "^(?i)(VCB\|TCB\|MB\|ACB\|BIDV\|CTG\|VPB\|TPB\|STB\|VIB\|SHB\|MSB\|OCB\|HDB)$")` | Bắt buộc thuộc danh sách các mã ngân hàng hợp lệ trong liên minh Napas. |
| `amount` | `BigDecimal` | `@NotNull`, `@DecimalMin(value = "10000", inclusive = false)` | Dùng `BigDecimal` chống mất độ chính xác, bắt buộc **lớn hơn 10,000 VND**. |
| `description` | `String` | `@Size(max = 255)` | Giới hạn nội dung chuyển khoản tối đa 255 ký tự. |

---

## 5. Minh Chứng Chạy Thực Tế (Console Log & Test Report)

### 5.1. Log chạy từ `ValidationConsoleDemo` (Mô phỏng Validator chặn đứng Request lỗi)

```text
=========================================================================================
   DEMO: RIKKEIPAY BANKING - KIỂM THỬ VALIDATION RÀNG BUỘC DỮ LIỆU DTO CHUYỂN KHOẢN      
=========================================================================================

-----------------------------------------------------------------------------------------
▶ KỊCH BẢN 1: Request HỢP LỆ (Số tiền 500,000 VND, Ngân hàng VCB)
  Dữ liệu TransferRequest: TransferRequest[senderAccountId=ACC_SENDER_8888, receiverAccountNumber=0123456789, bankCode=VCB, amount=500000, description=Chuyen tien mua laptop]
  [VALIDATION STATUS]: PASSED (Hợp lệ, cho phép gửi sang Core Banking)
  [CORE BANKING] Tiếp nhận giao dịch chuyển khoản:
      - Tài khoản nguồn: ACC_SENDER_8888
      - Tài khoản thụ hưởng: 0123456789
      - Ngân hàng thụ hưởng: VCB
      - Số tiền: 500.000 ₫
      - Nội dung: Chuyen tien mua laptop
  [CORE BANKING] Giao dịch TXN-DC50465D xử lý THÀNH CÔNG.
  [KẾT QUẢ TỪ CORE BANKING]: TransferResponse[transactionId=TXN-DC50465D, status=SUCCESS, message=Giao dịch thành công: Đã chuyển 500.000 ₫ đến STK 0123456789 (VCB).]
-----------------------------------------------------------------------------------------

-----------------------------------------------------------------------------------------
▶ KỊCH BẢN 2: Request LỖI - Số tiền 5,000 VND (<= 10,000 VND)
  Dữ liệu TransferRequest: TransferRequest[senderAccountId=ACC_SENDER_8888, receiverAccountNumber=0123456789, bankCode=TCB, amount=5000, description=Chuyen tien ca phe]
  [VALIDATION STATUS]: BLOCKED (Bị chặn do vi phạm ràng buộc dữ liệu)
  [DANH SÁCH VI PHẠM (1 lỗi)]:
    1. Thuộc tính: [amount] -> Giá trị không hợp lệ: '5000' -> Thông báo lỗi: Số tiền chuyển khoản phải lớn hơn 10,000 VND
-----------------------------------------------------------------------------------------

-----------------------------------------------------------------------------------------
▶ KỊCH BẢN 3: Request LỖI - Số tiền đúng 10,000 VND (Yêu cầu > 10,000 VND)
  Dữ liệu TransferRequest: TransferRequest[senderAccountId=ACC_SENDER_8888, receiverAccountNumber=0123456789, bankCode=MB, amount=10000, description=Chuyen dung 10k]
  [VALIDATION STATUS]: BLOCKED (Bị chặn do vi phạm ràng buộc dữ liệu)
  [DANH SÁCH VI PHẠM (1 lỗi)]:
    1. Thuộc tính: [amount] -> Giá trị không hợp lệ: '10000' -> Thông báo lỗi: Số tiền chuyển khoản phải lớn hơn 10,000 VND
-----------------------------------------------------------------------------------------

-----------------------------------------------------------------------------------------
▶ KỊCH BẢN 4: Request LỖI - Mã ngân hàng 'XYZ_UNKNOWN_BANK' không nằm trong danh sách hỗ trợ
  Dữ liệu TransferRequest: TransferRequest[senderAccountId=ACC_SENDER_8888, receiverAccountNumber=0987654321, bankCode=XYZ_UNKNOWN_BANK, amount=200000, description=Chuyen tien toi ngan hang la]
  [VALIDATION STATUS]: BLOCKED (Bị chặn do vi phạm ràng buộc dữ liệu)
  [DANH SÁCH VI PHẠM (1 lỗi)]:
    1. Thuộc tính: [bankCode] -> Giá trị không hợp lệ: 'XYZ_UNKNOWN_BANK' -> Thông báo lỗi: Mã ngân hàng không hợp lệ. Danh sách hợp lệ: VCB, TCB, MB, ACB, BIDV, CTG, VPB, TPB, STB, VIB, SHB, MSB, OCB, HDB
-----------------------------------------------------------------------------------------

-----------------------------------------------------------------------------------------
▶ KỊCH BẢN 5: Request LỖI - Để trống số tài khoản nhận và ID tài khoản nguồn
  Dữ liệu TransferRequest: TransferRequest[senderAccountId=, receiverAccountNumber=, bankCode=ACB, amount=50000, description=Chuyen thieu thong tin tai khoan]
  [VALIDATION STATUS]: BLOCKED (Bị chặn do vi phạm ràng buộc dữ liệu)
  [DANH SÁCH VI PHẠM (3 lỗi)]:
    1. Thuộc tính: [receiverAccountNumber] -> Giá trị không hợp lệ: '' -> Thông báo lỗi: Số tài khoản nhận (receiverAccountNumber) không được để trống
    2. Thuộc tính: [senderAccountId] -> Giá trị không hợp lệ: '' -> Thông báo lỗi: ID tài khoản nguồn (senderAccountId) không được để trống
    3. Thuộc tính: [receiverAccountNumber] -> Giá trị không hợp lệ: '' -> Thông báo lỗi: Số tài khoản nhận phải từ 6 đến 20 chữ số hợp lệ
-----------------------------------------------------------------------------------------

-----------------------------------------------------------------------------------------
▶ KỊCH BẢN 6: Request LỖI TỔNG HỢP - Sender null, Amount âm, STK chữ, Bank sai
  Dữ liệu TransferRequest: TransferRequest[senderAccountId=null, receiverAccountNumber=ABC_INVALID_STK, bankCode=INVALID_BANK, amount=-50000, description=Chuyen tien voi nhieu loi cung luc]
  [VALIDATION STATUS]: BLOCKED (Bị chặn do vi phạm ràng buộc dữ liệu)
  [DANH SÁCH VI PHẠM (4 lỗi)]:
    1. Thuộc tính: [receiverAccountNumber] -> Giá trị không hợp lệ: 'ABC_INVALID_STK' -> Thông báo lỗi: Số tài khoản nhận phải từ 6 đến 20 chữ số hợp lệ
    2. Thuộc tính: [bankCode] -> Giá trị không hợp lệ: 'INVALID_BANK' -> Thông báo lỗi: Mã ngân hàng không hợp lệ. Danh sách hợp lệ: VCB, TCB, MB, ACB, BIDV, CTG, VPB, TPB, STB, VIB, SHB, MSB, OCB, HDB
    3. Thuộc tính: [senderAccountId] -> Giá trị không hợp lệ: 'null' -> Thông báo lỗi: ID tài khoản nguồn (senderAccountId) không được để trống
    4. Thuộc tính: [amount] -> Giá trị không hợp lệ: '-50000' -> Thông báo lỗi: Số tiền chuyển khoản phải lớn hơn 10,000 VND
-----------------------------------------------------------------------------------------

=========================================================================================
   KẾT THÚC DEMO KIỂM THỬ VALIDATION RÀNG BUỘC DỮ LIỆU                                   
=========================================================================================
```

### 5.2. Kết quả Chạy Toàn Bộ Test Suite (`./gradlew test`)

```text
> Task :test
TransferControllerIntegrationTest > Gửi payload hợp lệ -> Trả về HTTP 200 OK và kết quả SUCCESS PASSED
TransferControllerIntegrationTest > Gửi payload vi phạm Validation (amount = 5000, bankCode = XYZ) -> Trả về HTTP 400 Bad Request kèm chi tiết lỗi PASSED
TransferRequestValidationTest > 1. Request HỢP LỆ - Đầy đủ thông tin, số tiền > 10,000 VND, mã ngân hàng hợp lệ PASSED
TransferRequestValidationTest > Mã ngân hàng để trống -> BỊ CHẶN PASSED
TransferRequestValidationTest > Mã ngân hàng hợp lệ: "VCB" PASSED
TransferRequestValidationTest > Mã ngân hàng hợp lệ: "TCB" PASSED
TransferRequestValidationTest > Mã ngân hàng hợp lệ: "MB" PASSED
TransferRequestValidationTest > Mã ngân hàng hợp lệ: "ACB" PASSED
TransferRequestValidationTest > Mã ngân hàng hợp lệ: "BIDV" PASSED
TransferRequestValidationTest > Mã ngân hàng hợp lệ: "CTG" PASSED
TransferRequestValidationTest > Mã ngân hàng hợp lệ: "VPB" PASSED
TransferRequestValidationTest > Mã ngân hàng hợp lệ: "TPB" PASSED
TransferRequestValidationTest > Mã ngân hàng hợp lệ: "STB" PASSED
TransferRequestValidationTest > Mã ngân hàng hợp lệ: "VIB" PASSED
TransferRequestValidationTest > Mã ngân hàng hợp lệ: "SHB" PASSED
TransferRequestValidationTest > Mã ngân hàng hợp lệ: "MSB" PASSED
TransferRequestValidationTest > Mã ngân hàng hợp lệ: "OCB" PASSED
TransferRequestValidationTest > Mã ngân hàng hợp lệ: "HDB" PASSED
TransferRequestValidationTest > Mã ngân hàng không tồn tại trong danh sách (XYZ_BANK) -> BỊ CHẶN PASSED
TransferRequestValidationTest > Số tiền null -> BỊ CHẶN PASSED
TransferRequestValidationTest > Số tiền 10,000.01 VND (> 10,000 VND) -> HỢP LỆ PASSED
TransferRequestValidationTest > Số tiền đúng 10,000 VND (Yêu cầu > 10,000 VND) -> BỊ CHẶN PASSED
TransferRequestValidationTest > Số tiền 5,000 VND (< 10,000 VND) -> BỊ CHẶN PASSED
TransferRequestValidationTest > Số tài khoản nhận chứa ký tự chữ không hợp lệ (ABC123) -> BỊ CHẶN PASSED
TransferRequestValidationTest > ID tài khoản nguồn để trống -> BỊ CHẶN PASSED
TransferRequestValidationTest > Số tài khoản nhận để trống -> BỊ CHẶN PASSED

BUILD SUCCESSFUL
```

---

## 6. Hướng Dẫn Chạy Dự Án

### 6.1. Chạy Minh Chứng Validation Console Demo
```bash
cd Lesion06/Bai01
./gradlew runDemo -q
```

### 6.2. Chạy Toàn bộ Unit & Integration Test Suite
```bash
./gradlew test
```

### 6.3. Khởi động Web Service
```bash
./gradlew bootRun
```
Gửi yêu cầu kiểm thử qua cURL:
```bash
curl -X POST http://localhost:8080/api/v1/transfers \
  -H "Content-Type: application/json" \
  -d '{
    "senderAccountId": "ACC_SENDER_001",
    "receiverAccountNumber": "0123456789",
    "bankCode": "VCB",
    "amount": 250000.00,
    "description": "Chuyen khoan tien an"
  }'
```
