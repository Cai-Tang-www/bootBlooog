package llp.spring.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import llp.spring.entity.Statistic;
import llp.spring.mapper.StatisticMapper;
import llp.spring.service.IStatisticService;
import org.springframework.stereotype.Service;

/**
 * 文章统计业务实现类，继承 ServiceImpl 后可直接使用 BaseMapper 中的通用方法。
 */
@Service
public class StatisticServiceImpl extends ServiceImpl<StatisticMapper, Statistic> implements IStatisticService {
}
