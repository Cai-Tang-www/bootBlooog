package llp.spring.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * 静态资源映射：把上传目录映射到 /images/**，页面上才能通过 url 访问到上传的图片。
 * 目录不再写死在代码里，而是由 application.yml 中的 uploadImagesDir 注入，
 * 换目录只改配置文件，不需要重新编译。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Value("${uploadImagesDir:./uploads/images/}")
    private String uploadImagesDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String path = new File(uploadImagesDir).getAbsolutePath();
        if (!path.endsWith(File.separator)) {
            path += File.separator;
        }
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:" + path.replace(File.separator, "/"));
    }
}
