package llp.spring.service;

import java.util.*;
import java.time.LocalDate;
import llp.spring.entity.*;
import llp.spring.tools.*;

public interface PublicationService {
    Object catalog();
    Object logs();
    Object versions(int id);
    void note(int id,String text);
    Article restore(int id,int version,int revision) throws Exception;
    void publishDue();
    void changeCatalog(boolean tag,int id,String name,String color,boolean remove);
}
