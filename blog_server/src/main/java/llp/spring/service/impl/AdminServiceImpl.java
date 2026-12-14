package llp.spring.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import llp.spring.entity.User;
import llp.spring.mapper.*;
import llp.spring.tools.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements llp.spring.service.AdminService {
    private final AdminMapper mapper;
    private final UserMapper users;
    private final PublicationMapper publication;

    public Result list(boolean accounts,PageParams params,Map<String,String> query){
        QueryWrapper<Object> wrapper=new QueryWrapper<>();
        if(accounts){
            String q=query.getOrDefault("q","").trim();
            if(!q.isBlank())wrapper.and(w->w.like("u.username",q).or().like("u.nickname",q).or().like("u.email",q));
            equal(wrapper,query,"role","r.authority_id");
            equal(wrapper,query,"valid","u.valid");
            wrapper.orderByDesc("u.id");
        }else{
            for(String key:List.of("content","author","title")){
                String value=query.getOrDefault(key,"").trim();
                if(!value.isBlank())wrapper.like("title".equals(key)?"a.title":"c."+key,value);
            }
            if(!query.getOrDefault("start","").isBlank())wrapper.ge("c.created",query.get("start"));
            if(!query.getOrDefault("end","").isBlank())wrapper.le("c.created",query.get("end"));
            wrapper.orderByDesc("c.id");
        }
        Page<Object> page=new Page<>(params.getPage(),params.getRows());
        var result=accounts?mapper.users(page,wrapper):mapper.comments(page,wrapper);
        params.setTotal(result.getTotal());
        Result response=Result.of(result.getRecords());
        response.getMap().put("pageParams",params);
        return response;
    }
    private void equal(QueryWrapper<Object> wrapper,Map<String,String> query,String key,String column){
        String value=query.getOrDefault(key,"");
        if(!value.isBlank())wrapper.eq(column,Integer.parseInt(value));
    }
    @Transactional
    public void account(int id,boolean valid,int role,String actor){
        var admins=mapper.admins();
        User user=users.selectById(id);
        if(user==null||user.getUsername().equals(actor))throw new IllegalArgumentException("不能修改自己或不存在的用户");
        if(role!=1&&role!=2)throw new IllegalArgumentException("角色无效");
        if(admins.size()==1&&admins.contains(id)&&(!valid||role!=1))throw new IllegalArgumentException("至少保留一名管理员");
        User patch=new User();
        patch.setId(id);
        patch.setValid(valid);
        users.updateById(patch);
        mapper.role(id,role);
    }
    public Object stats(LocalDate start,LocalDate end){
        if(end.isBefore(start)||end.isAfter(start.plusDays(365)))throw new IllegalArgumentException("请选择一年内的日期范围");
        return Map.of("summary",mapper.overview(start,end),"categories",publication.categories(),
            "visits",mapper.visits(start,end),"comments",mapper.commentsByDate(start,end),
            "popular",mapper.popular(start,end),"active",mapper.active(start,end),"favorites",mapper.favorites(start,end));
    }
}
