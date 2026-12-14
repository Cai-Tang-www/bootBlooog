package llp.spring.controller;
import llp.spring.tools.Result;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DuplicateKeyException;

@RestControllerAdvice
public class ExtensionAdvice {
    @ExceptionHandler(IllegalArgumentException.class)
    public Result invalid(IllegalArgumentException e){return new Result(false,e.getMessage());}
    @ExceptionHandler(DuplicateKeyException.class)
    public Result duplicate(){return new Result(false,"名称或记录已存在");}
}
