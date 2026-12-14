package llp.spring.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import llp.spring.entity.Statistic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 文章统计 Mapper，继承 BaseMapper 获得通用 CRUD 方法。
 */
@Mapper
public interface StatisticMapper extends BaseMapper<Statistic> {

    /**
     * 根据文章 id 查询该文章的统计记录。
     */
    @Select("SELECT * FROM t_statistic WHERE article_id=#{articleId}")
    Statistic selectByArticleId(Integer articleId);
}
