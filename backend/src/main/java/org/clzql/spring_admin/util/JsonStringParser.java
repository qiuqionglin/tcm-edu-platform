package org.clzql.spring_admin.util;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JsonStringParser {
    public static List<Map<String, String>> changeJson(String response) throws Exception {
        String jsonPart = response.substring(response.indexOf("["), response.indexOf("]") + 1);

        // 使用 Jackson 解析 JSON
        ObjectMapper objectMapper = new ObjectMapper();
        //Map<String, Object> dataArray = objectMapper.readValue(jsonPart, Map[].class);
        List<Map<String, Object>> dataArray = objectMapper.readValue(jsonPart, objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));

        List<Map<String, String>> resultList = new ArrayList<>();

        // 输出解析结果
        System.out.println("解析出来的数据个数："+dataArray.size()+ "解析出来的数据为 "+ dataArray);
        for (Map<String, Object> data : dataArray) {
            Map<String, String> map = new HashMap<>();
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                map.put(entry.getKey(), entry.getValue().toString());
            }
            resultList.add(map);
        }
        return resultList;
    }
}
