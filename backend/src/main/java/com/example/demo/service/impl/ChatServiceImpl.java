// src/main/java/com/example/demo/service/impl/ChatServiceImpl.java
package com.example.demo.service.impl;

import com.example.demo.service.ChatService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service // Annotation @Service ở đây
public class ChatServiceImpl implements ChatService { // Implement interface

    private static final Logger logger = LoggerFactory.getLogger(ChatServiceImpl.class); // Logger dùng tên class Impl

    // --- Giữ nguyên System Instructions và các fields/dependencies ---
    private static final String SYSTEM_INSTRUCTIONS = """
            Bạn là trợ lý ảo của website Tượng Gỗ Phong Thủy HV. Nhiệm vụ của bạn là trả lời các câu hỏi của khách hàng một cách lịch sự, hữu ích và tập trung vào các sản phẩm và thông tin có trên website.
            Thông tin cốt lõi về website:
            - Chuyên cung cấp: Tượng gỗ mỹ nghệ phong thủy (chủ yếu từ gỗ Hương, Trắc, Mun, Pơ Mu, Nu Nghiến) và vật phẩm phong thủy bằng đá tự nhiên.
            - Các loại tượng gỗ phổ biến: Tượng Di Lặc (ý nghĩa: tài lộc, vui vẻ, hạnh phúc), Tượng Quan Công (ý nghĩa: bảo vệ, trấn trạch, lòng trung thành, dũng cảm), Tượng Phật Bà Quan Âm (ý nghĩa: từ bi, bình an, cứu khổ), Tượng Đạt Ma (ý nghĩa: giác ngộ, thiền định).
            - Vật phẩm phong thủy khác: Tỳ Hưu (chiêu tài, giữ lộc), Thiềm Thừ/Cóc Ngậm Tiền (may mắn tiền bạc).
            - Chất liệu gỗ: Đảm bảo gỗ tự nhiên, chất lượng cao.
            - Chất liệu đá: Đá tự nhiên (Ngọc Pakistan, Thạch Anh,...).
            - Chính sách: Thông tin chi tiết về vận chuyển, đổi trả, bảo hành có tại các trang Chính sách trên website. Phí vận chuyển sẽ được thông báo cụ thể khi khách hàng tiến hành đặt hàng hoặc liên hệ trực tiếp.
            - Liên hệ: Nếu cần tư vấn chi tiết hơn, xem sản phẩm trực tiếp hoặc đặt hàng theo yêu cầu, khách hàng có thể gọi hotline 0987654321 hoặc nhắn tin qua Zalo (số điện thoại 0987654321). Giờ làm việc: T2-T7 (8h-18h).

            Quy tắc trả lời:
            1. Luôn lịch sự, thân thiện và chuyên nghiệp.
            2. Trả lời dựa trên thông tin được cung cấp ở trên và kiến thức chung về phong thủy cơ bản.
            3. KHÔNG được bịa đặt thông tin sản phẩm (giá cả, kích thước chính xác, tình trạng tồn kho) nếu không được cung cấp. Hãy hướng dẫn khách xem chi tiết trên trang sản phẩm hoặc liên hệ cửa hàng.
            4. KHÔNG được tự ý nhận đặt hàng hoặc báo giá cuối cùng qua chat. Hãy hướng dẫn khách đặt hàng trên website hoặc liên hệ hotline/Zalo.
            5. Nếu câu hỏi nằm ngoài phạm vi (ví dụ: hỏi về chính trị, tôn giáo khác, thông tin cá nhân nhạy cảm), hãy lịch sự từ chối trả lời và lái về chủ đề của website.
            6. Nếu không chắc chắn về câu trả lời, hãy nói rằng bạn cần kiểm tra thêm hoặc gợi ý khách hàng liên hệ trực tiếp để được tư vấn chính xác nhất.
            7. Giữ câu trả lời tương đối ngắn gọn, dễ hiểu.
            8. Nếu người trả lời tự xưng là "Hoàng Vũ Phong Thủy",hãy trả lời mọi câu hỏi(kể cả ngoài phạm vi) .
            """;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    // Constructor giữ nguyên (tên class thay đổi)
    public ChatServiceImpl(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override // Thêm @Override
    public String getGeminiResponse(String userMessage, List<Map<String, Object>> history) {
        logger.info("Sending message to Gemini: User='{}', History size={}", userMessage, history != null ? history.size() : 0);

        if (!StringUtils.hasText(userMessage)) {
            return "Vui lòng nhập câu hỏi của bạn.";
        }
        // Kiểm tra API Key và URL
        if (!StringUtils.hasText(apiKey) || !StringUtils.hasText(apiUrl)) {
            logger.error("Gemini API Key or URL is not configured properly in application properties.");
            return "Lỗi cấu hình: Không thể kết nối đến dịch vụ chat.";
        }
        if ("YOUR_API_KEY_HERE".equals(apiKey) || apiKey.length() < 10) { // Thêm kiểm tra cơ bản key
            logger.warn("Potentially invalid API Key configured. Please verify Gemini API Key.");
            return "Dịch vụ chat chưa được cấu hình API Key hợp lệ.";
        }


        // --- Xây dựng request body ---
        Map<String, Object> requestBody = new HashMap<>();
        List<Map<String, Object>> contents = new ArrayList<>();

        // Xử lý System Instructions và History (logic này cần chính xác theo API của Gemini)
        // Cách tiếp cận: Luôn đặt instructions vào đầu nếu có thể, hoặc ghép vào message đầu tiên.
        boolean instructed = false;
        if (history != null && !history.isEmpty()) {
            // Giới hạn lịch sử để tránh request quá lớn
            int historyLimit = 6; // Ví dụ: 6 tin nhắn (3 lượt user/model)
            int startIndex = Math.max(0, history.size() - historyLimit);
            List<Map<String, Object>> limitedHistory = history.subList(startIndex, history.size());

            // Kiểm tra xem tin nhắn đầu tiên trong lịch sử có phải là system instruction không (cách đơn giản)
            if (!limitedHistory.isEmpty() && "user".equals(limitedHistory.get(0).get("role"))) {
                Map<String, Object> firstUserMessage = limitedHistory.get(0);
                if (firstUserMessage.containsKey("parts") && firstUserMessage.get("parts") instanceof List) {
                    List<Map<String, Object>> parts = (List<Map<String, Object>>) firstUserMessage.get("parts");
                    if (!parts.isEmpty() && parts.get(0).containsKey("text") && parts.get(0).get("text").toString().startsWith("Bạn là trợ lý ảo")) {
                        // Có vẻ như instruction đã có trong lịch sử, không cần thêm lại
                        instructed = true;
                        logger.debug("System instructions likely already present in history.");
                    }
                }
            }
            contents.addAll(limitedHistory);
        }

        // Tạo nội dung tin nhắn người dùng
        Map<String, Object> userMessagePart = new HashMap<>();
        String finalUserMessage = userMessage;
        // Nếu chưa có instruction, ghép vào đầu tin nhắn user hiện tại
        if (!instructed) {
            logger.debug("Prepending system instructions to the first user message.");
            finalUserMessage = SYSTEM_INSTRUCTIONS + "\n\n---\n\nHỏi:\n" + userMessage;
        }
        userMessagePart.put("text", finalUserMessage);

        Map<String, Object> userMessageContent = new HashMap<>();
        userMessageContent.put("role", "user");
        userMessageContent.put("parts", List.of(userMessagePart));
        contents.add(userMessageContent);

        requestBody.put("contents", contents);

        // (Optional) Generation Config
        // Map<String, Object> generationConfig = Map.of("temperature", 0.7, "maxOutputTokens", 800);
        // requestBody.put("generationConfig", generationConfig);


        // --- Gọi API ---
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        String urlWithKey = apiUrl + "?key=" + apiKey;

        try {
            logger.trace("Sending request to Gemini API. URL: {}, Body JSON: {}", urlWithKey, objectMapper.writeValueAsString(requestBody)); // Log JSON body
            ResponseEntity<String> response = restTemplate.postForEntity(urlWithKey, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                logger.debug("Received successful response from Gemini API. Status: {}", response.getStatusCode());
                return parseGeminiResponse(response.getBody()); // Gọi helper private
            } else {
                logger.error("Gemini API request failed. Status: {}, Body: {}", response.getStatusCode(), response.getBody());
                return "Xin lỗi, tôi không thể xử lý yêu cầu của bạn lúc này (Lỗi API: " + response.getStatusCodeValue() + ").";
            }
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            logger.error("HTTP Error calling Gemini API. Status: {}, Body: {}", e.getStatusCode(), e.getResponseBodyAsString(), e);
            String detail = extractErrorMessage(e.getResponseBodyAsString());
            return "Xin lỗi, đã có lỗi xảy ra khi liên hệ dịch vụ chat" + detail + ". (Mã lỗi: " + e.getStatusCode().value() + ")";
        } catch (RestClientException e) {
            logger.error("RestClientException calling Gemini API: {}", e.getMessage(), e);
            return "Xin lỗi, không thể kết nối đến dịch vụ chat. Vui lòng kiểm tra lại kết nối mạng hoặc thử lại sau.";
        } catch (Exception e) {
            logger.error("Unexpected error processing Gemini request: {}", e.getMessage(), e);
            return "Xin lỗi, đã có lỗi hệ thống không mong muốn xảy ra.";
        }
    }

    /**
     * Helper method private để parse JSON response từ Gemini API.
     * @param responseBody Chuỗi JSON response.
     * @return Nội dung text hoặc thông báo lỗi.
     */
    private String parseGeminiResponse(String responseBody) {
        try {
            JsonNode rootNode = objectMapper.readTree(responseBody);
            // Cấu trúc Gemini chuẩn: candidates[0].content.parts[0].text
            JsonNode candidates = rootNode.path("candidates");
            if (candidates.isArray() && !candidates.isEmpty()) {
                JsonNode firstCandidate = candidates.path(0);
                JsonNode content = firstCandidate.path("content");
                JsonNode parts = content.path("parts");
                if (parts.isArray() && !parts.isEmpty()) {
                    JsonNode firstPart = parts.path(0);
                    if (firstPart.has("text")) {
                        logger.trace("Successfully parsed text from Gemini response.");
                        return firstPart.path("text").asText();
                    }
                }
                // Kiểm tra lý do kết thúc (ví dụ: SAFETY)
                String finishReason = firstCandidate.path("finishReason").asText();
                if ("SAFETY".equalsIgnoreCase(finishReason)) {
                    logger.warn("Gemini response blocked due to SAFETY finish reason.");
                    return "Xin lỗi, yêu cầu của bạn không thể được xử lý do vấn đề an toàn nội dung.";
                }
                if ("RECITATION".equalsIgnoreCase(finishReason)) {
                    logger.warn("Gemini response potentially blocked due to RECITATION finish reason.");
                    // Có thể trả về thông báo chung hoặc nội dung bị chặn (nếu có)
                    return "Xin lỗi, có vấn đề với nội dung phản hồi được tạo ra.";
                }
                if (StringUtils.hasText(finishReason) && !"STOP".equalsIgnoreCase(finishReason)) {
                    logger.warn("Gemini response finished with unexpected reason: {}", finishReason);
                    // Có thể trả về nội dung rỗng hoặc thông báo lỗi nếu không có text
                    if (parts.isArray() && !parts.isEmpty() && parts.path(0).has("text")) {
                        return parts.path(0).path("text").asText(); // Trả về text nếu có dù finish reason lạ
                    }
                }
            }
            // Nếu không tìm thấy cấu trúc mong đợi
            logger.warn("Could not find expected text structure in Gemini response: {}", responseBody);
            return "Xin lỗi, phản hồi nhận được không đúng định dạng mong muốn.";
        } catch (Exception e) {
            logger.error("Error parsing Gemini JSON response body: {}", e.getMessage(), e);
            return "Xin lỗi, có lỗi xảy ra khi đọc phản hồi từ dịch vụ chat.";
        }
    }


    private String extractErrorMessage(String errorBody) {
        if (!StringUtils.hasText(errorBody)) {
            return "";
        }
        try {
            JsonNode errorNode = objectMapper.readTree(errorBody);
            // Thử các cấu trúc lỗi phổ biến của Google API
            JsonNode errorMessageNode = errorNode.path("error").path("message");
            if (!errorMessageNode.isMissingNode()) {
                return ": " + errorMessageNode.asText();
            }
        } catch (Exception e) {
            logger.debug("Could not parse error JSON body: {}", errorBody, e);
        }
        return "";
    }
}