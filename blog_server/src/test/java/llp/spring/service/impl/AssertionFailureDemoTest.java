package llp.spring.service.impl;

import llp.spring.mapper.ArticleMapper;
import llp.spring.entity.Article;
import llp.spring.service.ArticleService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 实验文档最后一张截图中的“断言失败”演示：把期望值写成固定的 100，实际条数不等于 100 时测试失败。
 * 默认不执行，只有显式加 -Ddemo.failure=true 时才运行，用于复现文档中的失败信息。
 */
@SpringBootTest(properties = "mybatis-plus.configuration.log-impl=org.apache.ibatis.logging.nologging.NoLoggingImpl")
class AssertionFailureDemoTest {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private ArticleMapper articleMapper;

    private static Article article;

    @BeforeAll
    static void testBeforeAll() {
        article = new Article();
        article.setTitle("断言失败演示");
        article.setContent("演示内容");
        article.setTags("演示标签");
        article.setCreated(new Date());
        article.setModified(new Date());
        article.setAllowComment(true);
    }

    @Test
    @Transactional
    @EnabledIfSystemProperty(named = "demo.failure", matches = "true")
    void publishWithWrongExpectation() {
        articleService.publish(article);
        long newRecords = articleMapper.selectCount(null);
        assertEquals(100L, newRecords);
    }
}
