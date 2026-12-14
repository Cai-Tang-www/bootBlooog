package llp.spring.controller;

import llp.spring.entity.User;
import llp.spring.service.ArticleService;
import llp.spring.service.ReaderService;
import llp.spring.tools.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@RestController
@RequiredArgsConstructor
public class ReaderController {
    private final ReaderService service;
    private final ArticleService articles;

    @GetMapping("/user/current")
    public Result current(){return Result.of(service.profile());}
    @PostMapping("/user/profile")
    public Result update(@RequestBody User input){return Result.of(service.update(input));}
    @PostMapping("/user/avatar")
    public Result avatar(MultipartFile file){return Result.of(service.avatar(articles.upload(file)));}
    @PostMapping("/user/password")
    public Result password(@RequestBody Map<String,String> data){
        service.password(data.get("old"),data.get("value"));
        return new Result();
    }
    @GetMapping("/user/history")
    public Result history(){return Result.of(service.history());}
    @PostMapping("/user/progress")
    public Result progress(int id,int value){service.progress(id,value);return new Result();}
    @PostMapping("/user/clear")
    public Result clear(Integer id){service.clear(id);return new Result();}
    @GetMapping("/user/folders")
    public Result folders(){return Result.of(service.folders());}
    @PostMapping("/user/folder")
    public Result folder(int id,String name,boolean remove){service.folder(id,name,remove);return new Result();}
    @GetMapping("/user/favorites")
    public Result favorites(){return Result.of(service.favorites());}
    @PostMapping("/user/collect")
    public Result collect(@RequestBody List<Integer> ids,int folder){service.collect(ids,folder);return new Result();}
    @GetMapping("/user/unread")
    public Result unread(){return Result.of(service.unread());}
    @GetMapping("/user/inbox")
    public Result inbox(){return Result.of(service.inbox());}
    @PostMapping("/user/mark")
    public Result mark(@RequestBody List<Integer> ids,boolean remove){service.mark(ids,remove);return new Result();}
    @PostMapping("/admin/announce")
    public Result announce(Integer uid,@RequestBody Map<String,String> data){
        return Result.of(service.announce(uid,data.getOrDefault("title",""),data.getOrDefault("body","")));
    }
}
