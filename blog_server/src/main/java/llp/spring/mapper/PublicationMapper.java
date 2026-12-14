package llp.spring.mapper;

import org.apache.ibatis.annotations.*;
import java.util.*;

@Mapper
public interface PublicationMapper {
    @Select("select * from t_article where id=#{id} for update")
    llp.spring.entity.Article lock(int id);

    @Select("select count(*) from t_article where id=#{id} and state='published'")
    int visible(int id);

    @Insert("insert into t_version(article_id,revision,editor,snapshot,note) values(#{id},#{revision},#{editor},#{snapshot},#{note})")
    void snapshot(int id,int revision,String editor,String snapshot,String note);

    @Select("select id,revision,editor,cast(snapshot as char) as snapshot,note,saved from t_version where article_id=#{id} order by id desc")
    List<Map<String,Object>> versions(int id);

    @Select("select cast(snapshot as char) from t_version where id=#{version} and article_id=#{id}")
    String version(int id,int version);

    @Update("update t_version set note=#{note} where id=#{id}")
    int note(int id,String note);

    @Select("select id from t_article where state='scheduled' and due<=now()")
    List<Integer> pending();

    @Insert("insert into t_publish_log(article_id,title,event) values(#{id},#{title},#{event})")
    void log(int id,String title,String event);

    @Select("select * from t_publish_log order by id desc limit 100")
    List<Map<String,Object>> logs();

    @Select("select c.*,(select count(*) from t_article a where a.categories=c.name and state='published') as amount from t_category c order by c.id")
    List<Map<String,Object>> categories();

    @Select("select t.*,(select count(*) from t_article_tag x join t_article a on a.id=x.article_id where x.tag_id=t.id and a.state='published') as amount from t_tag t order by t.id")
    List<Map<String,Object>> tags();

    @Select("select count(*) from t_category where name=#{name}")
    int category(String name);

    @Select("select name from t_category where id=#{id} for update")
    String oldName(int id);

    @Insert("insert into t_category(name) values(#{name})")
    void addCategory(String name);

    @Update("update t_category set name=#{name} where id=#{id}")
    void renameCategory(int id,String name);

    @Delete("delete from t_category where id=#{id}")
    void removeCategory(int id);

    @Update("update t_article set categories=#{after},revision=revision+1 where categories=#{before}")
    void moveCategory(String before,String after);

    @Insert("insert into t_tag(name,color) values(#{name},#{color})")
    void addTag(String name,String color);

    @Insert("insert into t_tag(name) values(#{name}) on duplicate key update name=name")
    void ensureTag(String name);

    @Update("update t_tag set name=#{name},color=#{color} where id=#{id}")
    void editTag(int id,String name,String color);

    @Delete("delete from t_tag where id=#{id}")
    void removeTag(int id);

    @Select("select article_id from t_article_tag where tag_id=#{id}")
    List<Integer> linked(int id);

    @Select("select coalesce(group_concat(t.name order by t.id),'') from t_tag t join t_article_tag x on x.tag_id=t.id where x.article_id=#{id}")
    String names(int id);

    @Update("update t_article set tags=#{tags}, revision=revision+1 where id=#{id}")
    void setTags(int id,String tags);

    @Delete("delete from t_article_tag where article_id=#{id}")
    void clearLinks(int id);

    @Insert("insert into t_article_tag select #{id},id from t_tag where find_in_set(name,#{tags})")
    void link(int id,String tags);

    @Delete("delete from t_comment where article_id=#{id}")
    void removeComments(int id);

    @Delete("delete from t_statistic where article_id=#{id}")
    void removeStats(int id);
}
