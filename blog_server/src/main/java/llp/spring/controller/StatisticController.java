package llp.spring.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 文章统计控制器。统计数据的读写由 ArticleServiceImpl 在发布文章、浏览文章时完成，
 * 这里保留控制器入口，便于后续扩展统计接口。
 */
@RestController
@RequestMapping("/statistic")
public class StatisticController {
}
