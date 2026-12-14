package llp.spring.service.impl;

import llp.spring.entity.User;
import llp.spring.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ReaderServiceImpl implements llp.spring.service.ReaderService {
    private final ReaderMapper mapper;
    private final UserMapper users;
    private final PublicationMapper publication;
    private final PasswordEncoder encoder;

    private User current(){
        var auth=SecurityContextHolder.getContext().getAuthentication();
        if(auth==null || auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) return null;
        return users.findByNameWithValid(auth.getName());
    }
    private int uid(){
        User user=current();
        if(user==null)throw new IllegalArgumentException("请重新登录");
        return user.getId();
    }
    public Object profile(){
        User u=current();
        if(u==null)return null;
        Map<String,Object> data=new HashMap<>();
        data.put("id",u.getId());
        data.put("username",u.getUsername());
        data.put("authorities",users.findAuthorityByName(u.getUsername()));
        data.put("nickname",u.getNickname());
        data.put("avatar",u.getAvatar());
        data.put("email",u.getEmail());
        data.put("bio",u.getBio());
        return data;
    }
    public Object update(User input){
        String email=Objects.toString(input.getEmail(),"").trim();
        if(!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")||email.length()>200)throw new IllegalArgumentException("邮箱格式错误");
        String name=Objects.toString(input.getNickname(),"").trim();
        String bio=Objects.toString(input.getBio(),"");
        if(name.isBlank()||name.length()>40||bio.length()>300)throw new IllegalArgumentException("请检查昵称和简介");
        User u=new User();
        u.setId(uid());
        u.setNickname(name);
        u.setBio(bio);
        u.setEmail(email);
        users.updateById(u);
        return profile();
    }
    public Object avatar(String url){
        User u=new User();
        u.setId(uid());
        u.setAvatar(url);
        users.updateById(u);
        return profile();
    }
    public void password(String old,String value){
        User u=current();
        if(u==null||!encoder.matches(old,u.getPassword()))throw new IllegalArgumentException("原密码错误");
        if(value==null||!value.matches("[a-zA-Z0-9_]{4,10}"))throw new IllegalArgumentException("密码为 4 至 10 位字母、数字或下划线");
        User patch=new User();
        patch.setId(u.getId());
        patch.setPassword(encoder.encode(value));
        users.updateById(patch);
    }
    public Object visit(int id){
        User u=current();
        mapper.visit(u==null?null:u.getId(),id);
        if(u==null)return null;
        mapper.record(u.getId(),id);
        return mapper.reading(u.getId(),id);
    }
    public void progress(int id,int value){
        if(value<0||value>100)throw new IllegalArgumentException("进度无效");
        mapper.progress(uid(),id,value);
    }
    public Object history(){return mapper.history(uid());}
    public void clear(Integer id){mapper.clear(uid(),id);}
    public Object folders(){return mapper.folders(uid());}
    @Transactional
    public void folder(int id,String name,boolean remove){
        int uid=uid();
        if(remove){
            if(mapper.folders(uid).size()<=1)throw new IllegalArgumentException("请至少保留一个收藏夹");
            mapper.remove(uid,id);
            if(mapper.owned(uid,id)>0)throw new IllegalArgumentException("请先移出收藏夹内的文章");
            return;
        }
        name=name.trim();
        if(name.isBlank()||name.length()>40)throw new IllegalArgumentException("收藏夹名称限 1 至 40 字");
        if(id==0)mapper.add(uid,name);else mapper.rename(uid,id,name);
    }
    public Object favorites(){return mapper.list(uid());}
    @Transactional
    public void collect(List<Integer> ids,int folder){
        int uid=uid();
        if(folder!=0&&mapper.owned(uid,folder)==0)throw new IllegalArgumentException("请选择自己的收藏夹");
        for(int id:ids){
            if(folder==0)mapper.cancel(uid,id);
            else{
                if(publication.visible(id)==0)throw new IllegalArgumentException("文章不可见");
                mapper.collect(uid,id,folder);
            }
        }
    }
    public int unread(){return mapper.unread(uid());}
    public Object inbox(){return mapper.inbox(uid());}
    @Transactional
    public void mark(List<Integer> ids,boolean remove){
        int uid=uid();
        if(ids.isEmpty()&&!remove)mapper.read(uid,null);
        for(int id:ids)if(remove)mapper.delete(uid,id);else mapper.read(uid,id);
    }
    public int announce(Integer uid,String title,String body){
        if(title.isBlank()||body.isBlank()||title.length()>100||body.length()>2000)throw new IllegalArgumentException("请检查标题和内容");
        return mapper.announce(uid,title,body);
    }
}
