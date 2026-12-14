package llp.spring.controller;

import llp.spring.service.AdminService;
import llp.spring.service.ICommentService;
import llp.spring.tools.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {
    private final AdminService service;
    private final ICommentService comments;

    @PostMapping("/users")
    public Result users(@RequestBody PageParams page,@RequestParam Map<String,String> query){
        return service.list(true,page,query);
    }
    @PostMapping("/account")
    public Result account(int id,boolean valid,int role,Principal actor){
        service.account(id,valid,role,actor.getName());
        return new Result();
    }
    @PostMapping("/comments")
    public Result comments(@RequestBody PageParams page,@RequestParam Map<String,String> query){
        return service.list(false,page,query);
    }
    @PostMapping("/comments/delete")
    public Result remove(@RequestBody List<Integer> ids){
        comments.removeComments(ids,null);
        return new Result();
    }
    @GetMapping("/stats")
    public Result stats(LocalDate start,LocalDate end){return Result.of(service.stats(start,end));}
}
