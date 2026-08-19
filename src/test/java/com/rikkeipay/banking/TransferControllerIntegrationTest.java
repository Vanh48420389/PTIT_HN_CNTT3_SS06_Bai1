package com.rikkeipay.banking;

import com.rikkeipay.banking.controller.TransferController;
import com.rikkeipay.banking.exception.GlobalExceptionHandler;
import com.rikkeipay.banking.service.TransferService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Kiểm thử REST API TransferController với Jakarta Bean Validation")
class TransferControllerIntegrationTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        TransferService transferService = new TransferService();
        TransferController transferController = new TransferController(transferService);
        this.mockMvc = MockMvcBuilders.standaloneSetup(transferController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("Gửi payload hợp lệ -> Trả về HTTP 200 OK và kết quả SUCCESS")
    void testCreateTransfer_Success() throws Exception {
        String validJson = """
                {
                    "senderAccountId": "ACC_SENDER_001",
                    "receiverAccountNumber": "0123456789",
                    "bankCode": "VCB",
                    "amount": 250000.00,
                    "description": "Thanh toan hoa don dien nuoc"
                }
                """;

        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.transactionId").exists())
                .andExpect(jsonPath("$.message").value(containsString("250.000")));
    }

    @Test
    @DisplayName("Gửi payload vi phạm Validation (amount = 5000, bankCode = XYZ) -> Trả về HTTP 400 Bad Request kèm chi tiết lỗi")
    void testCreateTransfer_ValidationError() throws Exception {
        String invalidJson = """
                {
                    "senderAccountId": "",
                    "receiverAccountNumber": "ABC_INVALID",
                    "bankCode": "XYZ_BANK",
                    "amount": 5000.00,
                    "description": "Chuyen 5k qua ngan hang la"
                }
                """;

        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request - Validation Failed"))
                .andExpect(jsonPath("$.fieldErrors.senderAccountId").exists())
                .andExpect(jsonPath("$.fieldErrors.receiverAccountNumber").exists())
                .andExpect(jsonPath("$.fieldErrors.bankCode").exists())
                .andExpect(jsonPath("$.fieldErrors.amount").value(containsString("10,000 VND")));
    }
}
