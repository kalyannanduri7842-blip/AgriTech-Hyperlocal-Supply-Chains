package com.agriconnect;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AgriConnectSupplyChainIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private String login(String email) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"AgriConnect@1234\"}"))
            .andExpect(status().isOk())
            .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("data").get("accessToken").asText();
    }

    @Test
    void hyperlocalCheckoutPreventsOversellingAndProcessesIdempotentPayments() throws Exception {
        String custToken = login("customer@agriconnect.demo");

        // Hyperlocal discovery returns distanceKm & approxZone privacy label
        MvcResult mkt = mockMvc.perform(get("/api/v1/marketplace/nearby?lat=18.52&lng=73.85"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data[0].approxZone", containsString("Privacy Zone")))
            .andReturn();
        long productId = objectMapper.readTree(mkt.getResponse().getContentAsString()).get("data").get(0).get("id").asLong();

        // Oversell quantity (>9999) rejected cleanly with 409 Conflict
        mockMvc.perform(post("/api/v1/orders/checkout")
                .header("Authorization", "Bearer " + custToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"items\":[{\"productId\":" + productId + ",\"quantity\":9999}],\"deliveryCity\":\"Pune\"}"))
            .andExpect(status().isConflict());

        // Valid checkout creates order + allocation + delivery assignment
        MvcResult ordRes = mockMvc.perform(post("/api/v1/orders/checkout")
                .header("Authorization", "Bearer " + custToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"items\":[{\"productId\":" + productId + ",\"quantity\":3}],\"deliveryCity\":\"Pune\"}"))
            .andExpect(status().isCreated())
            .andReturn();
        long orderId = objectMapper.readTree(ordRes.getResponse().getContentAsString()).get("data").get("order").get("id").asLong();

        // Idempotent sandbox payment
        mockMvc.perform(post("/api/v1/payments")
                .header("Authorization", "Bearer " + custToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":" + orderId + ",\"idempotencyKey\":\"agri-pay-test-001\",\"paymentMethod\":\"UPI_SANDBOX\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.idempotentReplay").value(false))
            .andExpect(jsonPath("$.data.payment.status").value("CAPTURED"));

        // Duplicate payment callback replays safely without double charge
        mockMvc.perform(post("/api/v1/payments")
                .header("Authorization", "Bearer " + custToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":" + orderId + ",\"idempotencyKey\":\"agri-pay-test-001\",\"paymentMethod\":\"UPI_SANDBOX\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.idempotentReplay").value(true));
    }

    @Test
    void qrTraceabilityDistinguishesVerifiedVsSelfDeclaredAndMarketsShowDisclaimer() throws Exception {
        mockMvc.perform(get("/api/v1/traceability/scan/QR-AGRI-TOMATO-001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.qualityRecords[0].inspectionStatus").value("INSPECTOR_VERIFIED"));

        mockMvc.perform(get("/api/v1/traceability/scan/QR-AGRI-MANGO-002"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.qualityRecords[0].inspectionStatus").value("SELF_DECLARED"));

        mockMvc.perform(get("/api/v1/market-prices"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.sources[0].isLiveApi").value(false));
    }
}
