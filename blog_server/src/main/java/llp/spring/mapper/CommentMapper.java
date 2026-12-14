package llp.spring.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import llp.spring.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 评论 Mapper，继承 BaseMapper 获得 MyBatis-Plus 提供的通用 CRUD 方法。
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    /**
     * 根据文章 id 查询该文章的全部评论，按 id 降序排列。
     * 实现由 MyBatis-Plus 依据 @Select 注解自动创建。
     */
    @Select("SELECT * FROM t_comment WHERE article_id=#{articleId} ORDER BY id DESC")
    public List<Comment> selectByArticleId(Integer articleId);

    /**
     * 根据文章 id 分页查询评论。
     *
     * @param articleId 文章 id
     * @param offset    查询偏移量，从 0 开始
     * @param size      每页记录数
     */
    @Select("SELECT * FROM t_comment WHERE article_id=#{articleId} AND parent_id IS NULL ORDER BY id DESC LIMIT #{offset},#{size}")
    public List<Comment> selectByArticleIdAndPage(@Param("articleId") Integer articleId,
                                                  @Param("offset") int offset,
                                                  @Param("size") Integer size);

    @Select("select count(*) from t_comment where parent_id=#{id}")
    int countReplies(int id);

    @org.apache.ibatis.annotations.Update("update t_statistic set comments_num=(select count(*) from t_comment where article_id=#{id}) where article_id=#{id}")
    void recount(int id);

    @org.apache.ibatis.annotations.Update("update t_statistic set hits=hits+1 where article_id=#{id}")
    void hit(int id);
}
