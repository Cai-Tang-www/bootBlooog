package llp.spring.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import llp.spring.entity.Article;
import llp.spring.mapper.PublicationMapper;
import llp.spring.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PublicationServiceImpl implements llp.spring.service.PublicationService {
    private final PublicationMapper mapper;
    private final llp.spring.mapper.CategoryMapper categories;
    private final ArticleService articles;
    private final ObjectMapper json;

    public Object catalog() {
        return Map.of("categories",mapper.categories(),"tags",mapper.tags());
    }
    public Object logs(){ return mapper.logs(); }
    public Object versions(int id){ return mapper.versions(id); }
    public void note(int id,String text) {
        if(text.isBlank() || text.length()>120) throw new IllegalArgumentException("备注长度为 1 至 120 个字符");
        mapper.note(id,text);
    }
    @Transactional
    public Article restore(int id,int version,int revision) throws Exception {
        String snapshot=mapper.version(id,version);
        if(snapshot==null) throw new IllegalArgumentException("找不到这篇文章的历史版本");
        Article old=json.readValue(snapshot,Article.class);
        old.setId(id);
        old.setRevision(revision);
        old.setState("draft");
        old.setDue(null);
        return articles.update(old);
    }

    @Scheduled(fixedDelay=5000)
    public void publishDue(){
        for(int id:mapper.pending()){
            Article article=articles.selectById(id);
            if(article==null || !"scheduled".equals(article.getState()) || article.getDue()==null || article.getDue().after(new Date())) continue;
            article.setState("published");
            try { articles.update(article); }
            catch(IllegalArgumentException changed){ /* 下一轮重新读取已修改的文章 */ }
        }
    }

    @Transactional
    @CacheEvict(cacheNames="article",allEntries=true)
    public void changeCatalog(boolean tag,int id,String name,String color,boolean remove){
        name=name.trim();
        if(name.isEmpty() || name.length()>40 || name.contains(",")) throw new IllegalArgumentException("请填写不含逗号的名称，最多 40 字");
        if(!tag){
            var category=new llp.spring.entity.Category();
            category.setName(name);
            if(id==0){categories.insert(category);return;}
            String before=mapper.oldName(id);
            if(before==null || "默认分类".equals(before)) throw new IllegalArgumentException("默认分类受保护");
            category.setId(id);
            if(remove)categories.deleteById(id); else categories.updateById(category);
            mapper.moveCategory(before,remove?"默认分类":name);
        }else{
            if(!color.matches("#[0-9a-fA-F]{6}"))throw new IllegalArgumentException("请选择颜色");
            if(id==0){mapper.addTag(name,color);return;}
            var linked=mapper.linked(id);
            if(remove)mapper.removeTag(id);else mapper.editTag(id,name,color);
            for(int aid:linked){
                String tags=mapper.names(aid);
                if(tags.length()>200)throw new IllegalArgumentException("修改后文章标签超过 200 字");
                mapper.setTags(aid,tags);
            }
        }
    }
}
