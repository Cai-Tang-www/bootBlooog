package llp.spring.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.*;
import java.time.LocalDate;
import java.util.*;

@Mapper
public interface AdminMapper {
    @Select("<script>select c.id,c.author,c.content,c.created,c.parent_id as parentId,a.title,a.id as articleId from t_comment c join t_article a on a.id=c.article_id ${ew.customSqlSegment}</script>")
    IPage<Map<String,Object>> comments(IPage<?> page,@Param("ew") Wrapper<?> wrapper);

    @Select("<script>select u.id,u.username,u.nickname,u.email,u.valid,u.created,r.authority_id as roleId from t_user u join t_user_authority r on u.id=r.user_id ${ew.customSqlSegment}</script>")
    IPage<Map<String,Object>> users(IPage<?> page,@Param("ew") Wrapper<?> wrapper);

    @Select("select u.id from t_user u join t_user_authority r on u.id=r.user_id where valid=1 and authority_id=1 for update")
    List<Integer> admins();

    @Update("update t_user_authority set authority_id=#{role} where user_id=#{id}")
    void role(int id,int role);

    @Select("select (select count(*) from t_article where state='published') as articles,(select count(*) from t_user where valid=1) as users,(select count(*) from t_visit where date(visited) between #{start} and #{end}) as views,(select count(*) from t_comment where created between #{start} and #{end}) as comments")
    Map<String,Object> overview(LocalDate start,LocalDate end);

    @Select("select date(visited) as dayKey,count(*) as amount from t_visit where date(visited) between #{start} and #{end} group by date(visited)")
    List<Map<String,Object>> visits(LocalDate start,LocalDate end);

    @Select("select created as dayKey,count(*) as amount from t_comment where created between #{start} and #{end} group by created")
    List<Map<String,Object>> commentsByDate(LocalDate start,LocalDate end);

    @Select("select a.title as label,count(*) as amount from t_visit v join t_article a on a.id=v.article_id where date(visited) between #{start} and #{end} and a.state='published' group by a.id order by amount desc limit 5")
    List<Map<String,Object>> popular(LocalDate start,LocalDate end);

    @Select("select author as label,count(*) as amount from t_comment where created between #{start} and #{end} group by author order by amount desc limit 5")
    List<Map<String,Object>> active(LocalDate start,LocalDate end);

    @Select("select a.title as label,count(*) as amount from t_favorite f join t_article a on a.id=f.article_id where date(added) between #{start} and #{end} and a.state='published' group by a.id order by amount desc limit 5")
    List<Map<String,Object>> favorites(LocalDate start,LocalDate end);
}
