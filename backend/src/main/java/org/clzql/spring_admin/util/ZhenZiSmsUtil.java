package org.clzql.spring_admin.util;

import com.alibaba.fastjson.JSON;
import com.zhenzi.sms.ZhenziSmsClient;
import lombok.Data;
import org.clzql.spring_admin.dto.SmsResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@ConfigurationProperties(prefix = "zhenzisms.client")
@Component
@Data
public class ZhenZiSmsUtil {

	private  String apiUrl;

	private  String appId;

	private  String appSecret;

	private  String templateId;

	private  String phoneRegex = "^1[3456789]\\d{9}$";

	@Autowired
	RedisTemplate<String, Object> redisTemplate;

	public  SmsResult sendMessage(String phoneNumber, String userID,int userType) throws Exception {
		if (!phoneNumber.matches(phoneRegex)) {
			return new SmsResult(20001, "不符合规范的手机号");
		}
		ZhenziSmsClient zhenziSmsClient = new ZhenziSmsClient(apiUrl, appId, appSecret);
		Map<String, Object> params = new HashMap<>();
		params.put("number", phoneNumber);
		params.put("templateId", templateId);
		String[] templateParams = new String[2];
		Random random = new Random();
		StringBuilder builder = new StringBuilder(6);
		for (int i = 0; i < 6; i++) {
			int num = random.nextInt(10);
			builder.append(num);
		}
		templateParams[0] = builder.toString();
		templateParams[1] = "5";
		params.put("templateParams", templateParams);
		String result = zhenziSmsClient.send(params);
		System.out.println(result);
		redisTemplate.opsForValue().set(userID+"_"+ phoneNumber+"_"+userType, templateParams[0], Duration.ofSeconds(300L));
		return JSON.parseObject(result, SmsResult.class);
	}
}
