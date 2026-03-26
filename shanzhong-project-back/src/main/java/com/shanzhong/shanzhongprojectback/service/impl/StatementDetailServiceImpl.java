package com.shanzhong.shanzhongprojectback.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanzhong.shanzhongprojectback.model.entity.StatementDetail;
import com.shanzhong.shanzhongprojectback.service.StatementDetailService;
import com.shanzhong.shanzhongprojectback.mapper.StatementDetailMapper;
import org.springframework.stereotype.Service;

/**
* @author 19148
* @description 针对表【statementDetail(StatementDetail表)】的数据库操作Service实现
* @createDate 2026-03-05 19:00:00
*/
@Service
public class StatementDetailServiceImpl extends ServiceImpl<StatementDetailMapper, StatementDetail>
    implements StatementDetailService{

}
