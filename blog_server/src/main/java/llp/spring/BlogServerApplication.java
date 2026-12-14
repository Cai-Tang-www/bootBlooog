package llp.spring;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * 启动类。
 * 添加 @EnableCaching 开启 Spring 的缓存功能，之后 @Cacheable、@CachePut、@CacheEvict 注解才会生效。
 * 具体使用哪种缓存由 application-redis.yml 中的 spring.cache.type 决定：
 * 配成 redis 时缓存写入 Redis，不配时使用内存中的 ConcurrentMap。
 */
@EnableCaching
@org.springframework.scheduling.annotation.EnableScheduling
@SpringBootApplication
@MapperScan("llp.spring.mapper")
public class BlogServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(BlogServerApplication.class, args);
    }
}
