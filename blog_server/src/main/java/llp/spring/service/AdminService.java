package llp.spring.service;

import java.util.*;
import java.time.LocalDate;
import llp.spring.entity.*;
import llp.spring.tools.*;

public interface AdminService {
    Result list(boolean accounts,PageParams params,Map<String,String> query);
    void account(int id,boolean valid,int role,String actor);
    Object stats(LocalDate start,LocalDate end);
}
