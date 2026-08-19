package com.rikkeipay.banking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Record TransferRequest đại diện cho yêu cầu chuyển khoản ngân hàng trong hệ sinh thái RikkeiPay.
 * Dữ liệu được trích xuất từ ngôn ngữ tự nhiên của người dùng (thông qua LLM / Function Calling)
 * và được ràng buộc chặt chẽ thông qua Jakarta Bean Validation.
 *
 * @param senderAccountId      ID tài khoản nguồn của người dùng đang đăng nhập
 * @param receiverAccountNumber Số tài khoản người nhận (chứa từ 6-20 chữ số)
 * @param bankCode              Mã ngân hàng nhận (VCB, TCB, MB, ACB, BIDV, CTG, VPB, TPB, STB, VIB,...)
 * @param amount                Số tiền chuyển khoản (BigDecimal, bắt buộc > 10,000 VND)
 * @param description           Nội dung chuyển khoản (tối đa 255 ký tự)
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
    /**
     * Compact constructor chuẩn hóa dữ liệu đầu vào.
     */
    public TransferRequest {
        if (senderAccountId != null) {
            senderAccountId = senderAccountId.trim();
        }
        if (receiverAccountNumber != null) {
            receiverAccountNumber = receiverAccountNumber.trim();
        }
        if (bankCode != null) {
            bankCode = bankCode.trim().toUpperCase();
        }
        if (description != null) {
            description = description.trim();
        }
    }
}
