package llp.spring.controller;

import llp.spring.service.PublicationService;
import llp.spring.tools.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class PublicationController {
    private final PublicationService service;
    @GetMapping("/article/catalog")
    public Result catalog(){return Result.of(service.catalog());}
    @PostMapping("/admin/catalog")
    public Result change(boolean tag,int id,String name,String color,boolean remove){
        service.changeCatalog(tag,id,name,color,remove);
        return new Result();
    }
    @GetMapping("/admin/versions")
    public Result versions(int id){return Result.of(service.versions(id));}
    @PostMapping("/admin/restore")
    public Result restore(int id,int version,int revision) throws Exception {
        return Result.of(service.restore(id,version,revision));
    }
    @PostMapping("/admin/note")
    public Result note(int id,String note){service.note(id,note);return new Result();}
    @GetMapping("/admin/logs")
    public Result logs(){return Result.of(service.logs());}
}
