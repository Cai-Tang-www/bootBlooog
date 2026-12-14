package llp.spring.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.text.SimpleDateFormat;
import java.util.List;

/**
 * 全局设定返回的日期（时间）型数据的格式。
 * java 的 Date 类型返回到客户端时默认会被序列化为毫秒数或 ISO 字符串，
 * 在客户端无法直接显示为符合要求的日期，因此这里统一设置 Jackson 的日期格式。
 */
@Configuration
public class JacksonConfig implements WebMvcConfigurer {
    private static final String DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";

    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        ObjectMapper objectMapper = converter.getObjectMapper();
        // 忽略 json 中的未知属性，防止客户端多传字段时报错
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        // 设置格式化内容
        objectMapper.setDateFormat(new SimpleDateFormat(DATE_PATTERN));
        // 支持 java.time 包中的日期（LocalDate、LocalDateTime 等）序列化，否则评论时间会报错
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        converter.setObjectMapper(objectMapper);
        converters.add(0, converter);
    }
}
