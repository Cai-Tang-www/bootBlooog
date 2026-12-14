package llp.spring.service;

import java.util.*;
import java.time.LocalDate;
import llp.spring.entity.*;
import llp.spring.tools.*;

public interface ReaderService {
    Object profile();
    Object update(User input);
    Object avatar(String url);
    void password(String old,String value);
    Object visit(int id);
    void progress(int id,int value);
    Object history();
    void clear(Integer id);
    Object folders();
    void folder(int id,String name,boolean remove);
    Object favorites();
    void collect(List<Integer> ids,int folder);
    int unread();
    Object inbox();
    void mark(List<Integer> ids,boolean remove);
    int announce(Integer uid,String title,String body);
}
