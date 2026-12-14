package llp.spring.service.impl;

import llp.spring.entity.Article;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 缓存配置的单元测试：通过反射检查注解是否写对。
 * 这些注解一旦写错（比如 key 写错、漏加 @CacheEvict），运行起来不会报错，
 * 只会表现为"缓存不更新"或"删了文章还能查到"，因此用测试固定下来。
 */
class ArticleServiceImplCacheTest {

    private static Method method(String name, Class<?>... types) throws NoSuchMethodException {
        return ArticleServiceImpl.class.getMethod(name, types);
    }

    @Test
    @DisplayName("Article 实现 Serializable，可以被序列化后存入 Redis")
    void articleIsSerializable() {
        assertTrue(Serializable.class.isAssignableFrom(Article.class),
                "Article 必须实现 Serializable，否则写入 Redis 会抛 NotSerializableException");
    }

    @Test
    @DisplayName("selectById 上有 @Cacheable，cacheNames 与 key 正确")
    void selectByIdIsCacheable() throws NoSuchMethodException {
        Cacheable cacheable = method("selectById", Integer.class).getAnnotation(Cacheable.class);
        assertNotNull(cacheable, "selectById 缺少 @Cacheable，查询不会走缓存");
        assertEquals("article", cacheable.cacheNames()[0]);
        assertEquals("#id", cacheable.key());
        assertEquals("#result == null", cacheable.unless());
    }

    @Test
    @DisplayName("publish 与 update 上有 @CachePut，分别按文章 id 刷新缓存")
    void publishAndUpdatePutCache() throws NoSuchMethodException {
        CachePut publish = method("publish", Article.class).getAnnotation(CachePut.class);
        CachePut update = method("update", Article.class).getAnnotation(CachePut.class);
        assertNotNull(publish, "publish 缺少 @CachePut，发布后缓存不会更新");
        assertNotNull(update, "update 缺少 @CachePut，修改后缓存仍是旧内容");
        assertEquals("#article.id", publish.key());
        assertEquals("#article.getId()", update.key());
    }

    @Test
    @DisplayName("deleteById 上有 @CacheEvict，删除后清除缓存")
    void deleteByIdEvictsCache() throws NoSuchMethodException {
        CacheEvict evict = method("deleteById", Integer.class).getAnnotation(CacheEvict.class);
        assertNotNull(evict, "deleteById 缺少 @CacheEvict，删除后缓存不会被清除");
        assertEquals("article", evict.cacheNames()[0]);
        assertEquals("#id", evict.key());
    }

    @Test
    @DisplayName("ArticleServiceImpl 注入了自身代理，内部调用 selectById 才会走缓存")
    void selfProxyFieldExists() {
        boolean hasSelfField = Arrays.stream(ArticleServiceImpl.class.getDeclaredFields())
                .anyMatch(field -> field.getType().equals(llp.spring.service.ArticleService.class));
        assertTrue(hasSelfField, "缺少自身代理字段，类内部调用 selectById 不会触发缓存");
    }
}
