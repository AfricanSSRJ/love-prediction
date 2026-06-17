package com.example.love_prediction.controller;

import com.example.love_prediction.service.LoveRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class LoveWebController {

    private static final Logger logger = LoggerFactory.getLogger(LoveWebController.class);

    @Autowired
    private LoveRecordService loveRecordService;

    @PostMapping("/api/love")
    public Map<String, String> checkLove(@RequestBody Map<String, Object> request) {
        String personA = stringValue(request.get("personA"));
        String personB = stringValue(request.get("personB"));
        Map<String, String> response = new HashMap<>();
        try {
            response.put("result", loveRecordService.processPrediction(personA, personB, request));
            return response;
        } catch (Exception e) {
            logger.error("处理 /api/love 请求时出错", e);
            response.put("result", "网络有点小波动，请稍后再试。");
            return response;
        }
    }

    @GetMapping("/api/popular")
    public Map<String, String> getPopular() {
        Map<String, String> response = new HashMap<>();
        response.put("popular", loveRecordService.getMostPopularPerson());
        return response;
    }

    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
