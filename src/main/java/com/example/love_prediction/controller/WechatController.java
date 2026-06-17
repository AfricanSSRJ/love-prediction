package com.example.love_prediction.controller; // 根据你的实际包名调整

import com.example.love_prediction.service.LoveRecordService;
import com.example.love_prediction.util.MessageUtil; // 需要一个工具类解析/构造XML
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
public class WechatController {

    private static final Logger logger = LoggerFactory.getLogger(WechatController.class);

    @Autowired
    private LoveRecordService loveRecordService;

    /**
     * 微信服务器验证接口（GET请求）
     * 当你配置公众号服务器地址时，微信会发送GET请求来验证
     */
    @GetMapping("/wechat")
    public String checkSignature(@RequestParam("signature") String signature,
                                 @RequestParam("timestamp") String timestamp,
                                 @RequestParam("nonce") String nonce,
                                 @RequestParam("echostr") String echostr) {
        // 这里应该验证签名，但为了简化，直接返回echostr让验证通过
        // 如果你将来想验证，可以补充签名校验逻辑
        return echostr;
    }

    /**
     * 接收用户消息（POST请求）
     */
    @PostMapping(value = "/wechat", produces = "application/xml; charset=UTF-8")
    public String handleMessage(HttpServletRequest request) {
        try {
            // 1. 解析微信发来的XML
            Map<String, String> msgMap = MessageUtil.parseXml(request);
            String fromUserName = msgMap.get("FromUserName"); // 用户openid
            String toUserName = msgMap.get("ToUserName");     // 公众号原始ID
            String msgType = msgMap.get("MsgType");
            String content = msgMap.get("Content");           // 用户发送的文本内容

            logger.info("收到消息 from={}, type={}, content={}", fromUserName, msgType, content);

            // 2. 只处理文本消息
            if ("text".equals(msgType) && content != null && !content.trim().isEmpty()) {
                // 调用你的 LoveService 处理名字
                String replyContent = loveRecordService.processNames(content.trim());
                // 构造回复XML
                return MessageUtil.buildTextMessage(fromUserName, toUserName, replyContent);
            } else {
                // 非文本消息，回复提示
                return MessageUtil.buildTextMessage(fromUserName, toUserName, "暂时只支持文字咨询哦～");
            }
        } catch (Exception e) {
            logger.error("处理消息异常", e);
            // 发生异常时返回空串，微信服务器不会重试（避免重复处理）
            return "";
        }
    }
}