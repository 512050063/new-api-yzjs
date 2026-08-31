package com.newapi.yzjs.relay.common;

import lombok.Data;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * multipart/form-data 请求体的中间载体。
 * 用于图像编辑等需要文件上传的接口，在中继过程中保存表单字段与文件内容，
 * 便于计费参数提取与向上游渠道透传。
 */
@Data
public class MultipartFormData {

    private final Map<String, String> fields = new LinkedHashMap<>();
    private final List<FilePart> files = new ArrayList<>();

    @Data
    public static class FilePart {
        private final String fieldName;
        private final String filename;
        private final String contentType;
        private final byte[] content;

        public ByteArrayResource toResource() {
            return new ByteArrayResource(content) {
                @Override
                public String getFilename() {
                    return filename;
                }
            };
        }
    }

    public String getField(String name) {
        return fields.get(name);
    }

    public void addField(String name, String value) {
        if (value != null) {
            fields.put(name, value);
        }
    }

    public void addFile(FilePart file) {
        files.add(file);
    }

    public MultiValueMap<String, Object> toMultiValueMap() {
        MultiValueMap<String, Object> map = new LinkedMultiValueMap<>();
        fields.forEach(map::add);
        for (FilePart file : files) {
            map.add(file.getFieldName(), file.toResource());
        }
        return map;
    }
}
