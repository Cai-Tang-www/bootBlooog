package llp.spring.service.impl;

import llp.spring.mapper.ArticleMapper;
import llp.spring.entity.Article;
import llp.spring.service.ArticleService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 实验文档第（三）部分重写后的真实测试：发布文章前后对比 t_article 的记录数。
 * 类名沿用文档中的 ArticleServiceImplOnlyUnit5Test，表示只使用 JUnit5。
 * 测试方法加 @Transactional，执行后回滚，避免污染课程数据库。
 */
@SpringBootTest(properties = "mybatis-plus.configuration.log-impl=org.apache.ibatis.logging.nologging.NoLoggingImpl")
class ArticleServiceImplOnlyUnit5Test {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private ArticleMapper articleMapper;

    private static Article article;

    @BeforeAll
    static void testBeforeAll() {
        article = new Article();
        article.setTitle("JUnit5测试标题");
        article.setContent("测试内容");
        article.setTags("测试标签");
        article.setCreated(new Date());
        article.setModified(new Date());
        article.setAllowComment(true);
    }

    @Test
    @Transactional
    void publish() {
        long oldRecords = articleMapper.selectCount(null);
        articleService.publish(article);
        long newRecords = articleMapper.selectCount(null);
        assertNotNull(article.getId(), "发布后应回填自增主键");
        assertNotEquals(oldRecords, newRecords, "发布文章后记录数应增加");
    }
}
