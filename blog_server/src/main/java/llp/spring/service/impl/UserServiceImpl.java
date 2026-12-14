package llp.spring.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import llp.spring.entity.User;
import llp.spring.mapper.UserMapper;
import llp.spring.service.UserService;
import org.springframework.stereotype.Service;

/**
 * 用户业务实现类。
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
}
