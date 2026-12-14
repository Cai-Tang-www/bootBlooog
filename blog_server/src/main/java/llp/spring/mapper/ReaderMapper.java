package llp.spring.mapper;

import org.apache.ibatis.annotations.*;
import java.util.*;

@Mapper
public interface ReaderMapper {
    @Insert("insert into t_visit(uid,article_id) values(#{uid},#{id})")
    void visit(Integer uid,int id);

    @Insert("insert into t_history(uid,article_id,seen) values(#{uid},#{id},now()) on duplicate key update seen=now()")
    void record(int uid,int id);

    @Select("select h.progress,f.folder from t_history h left join t_favorite f using(uid,article_id) where h.uid=#{uid} and h.article_id=#{id}")
    Map<String,Object> reading(int uid,int id);

    @Update("update t_history set progress=#{value} where uid=#{uid} and article_id=#{id}")
    void progress(int uid,int id,int value);

    @Select("select a.id,a.title,a.categories,h.progress,h.seen from t_history h join t_article a on a.id=h.article_id where h.uid=#{uid} and a.state='published' order by h.seen desc,a.id desc")
    List<Map<String,Object>> history(int uid);

    @Delete("delete from t_history where uid=#{uid} and (#{id} is null or article_id=#{id})")
    void clear(int uid,Integer id);

    @Select("select id,name from t_folder where uid=#{uid} order by id")
    List<Map<String,Object>> folders(int uid);

    @Select("select count(*) from t_folder where uid=#{uid} and id=#{folder}")
    int owned(int uid,int folder);

    @Insert("insert into t_folder(uid,name) values(#{uid},#{name})")
    void add(int uid,String name);

    @Update("update t_folder set name=#{name} where uid=#{uid} and id=#{folder}")
    void rename(int uid,int folder,String name);

    @Delete("delete from t_folder where uid=#{uid} and id=#{folder} and not exists (select 1 from t_favorite where uid=#{uid} and folder=#{folder})")
    void remove(int uid,int folder);

    @Select("select a.id,a.title,a.categories,f.folder,f.added,s.hits from t_favorite f join t_article a on a.id=f.article_id join t_statistic s on a.id=s.article_id where f.uid=#{uid} and a.state='published' order by f.added desc,a.id desc")
    List<Map<String,Object>> list(int uid);

    @Insert("insert into t_favorite(uid,article_id,folder) values(#{uid},#{id},#{folder}) on duplicate key update folder=#{folder}")
    void collect(int uid,int id,int folder);

    @Delete("delete from t_favorite where uid=#{uid} and article_id=#{id}")
    void cancel(int uid,int id);

    @Select("select count(*) from t_message where uid=#{uid} and seen=0")
    int unread(int uid);

    @Select("select * from t_message where uid=#{uid} order by id desc")
    List<Map<String,Object>> inbox(int uid);

    @Update("update t_message set seen=1 where uid=#{uid} and (#{id} is null or id=#{id})")
    void read(int uid,Integer id);

    @Delete("delete from t_message where uid=#{uid} and id=#{id}")
    void delete(int uid,int id);

    @Insert("insert into t_message(uid,kind,title,body) select id,'公告',#{title},#{body} from t_user where valid=1 and (#{uid} is null or id=#{uid})")
    int announce(Integer uid,String title,String body);

    @Insert("insert into t_message(uid,kind,title,body,article_id) select id,'回复',#{title},#{body},#{id} from t_user where username=#{author}")
    void reply(String author,String title,String body,int id);
}
