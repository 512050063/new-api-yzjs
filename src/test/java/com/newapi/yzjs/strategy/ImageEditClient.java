package com.newapi.yzjs.strategy;

import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.File;

public class ImageEditClient {

    public static void main(String[] args) {
        RestTemplate restTemplate = new RestTemplate();

        String url = "https://us-api.x5m5x.com/v1/images/edits";
        String token = System.getenv().getOrDefault("IMAGE_EDIT_API_KEY", "YOUR_API_KEY_HERE");
        // 本地图片路径
        String imagePath = "C:/Users/Administrator/Desktop/图标/u=4223700574,383607370&fm=253&app=120&f=JPEG.jpg";

        // 请求头：Authorization Bearer，Content-Type交给MultiValueMap自动处理不要手动设置
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);

        // 构建 form‑data 表单
        MultiValueMap<String, Object> formMap = new LinkedMultiValueMap<>();

        // 普通表单字段
        formMap.add("prompt", "将图中鸟单独生成一张图");
        formMap.add("model", "gpt-image-2");
        formMap.add("n", "1");
        formMap.add("size", "1024x1024");
        formMap.add("response_format", "url");

        // 文件字段 image=@xxx
        File imageFile = new File(imagePath);
        FileSystemResource fileResource = new FileSystemResource(imageFile);
        formMap.add("image", fileResource);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(formMap, headers);

        // POST提交 multipart/form-data
        ResponseEntity<String> responseEntity = restTemplate.exchange(
                url,
                HttpMethod.POST,
                requestEntity,
                String.class
        );

        System.out.println("响应码：" + responseEntity.getStatusCode());
        System.out.println("响应体：" + responseEntity.getBody());
    }
}

