package com.zb.kl.kldtcommons.busi.demo.service;

import com.github.pagehelper.PageInfo;
import com.zb.kl.kldtcommons.busi.demo.Entity.DemoEntity;
import com.zb.kl.kldtcommons.busi.demo.Entity.DemoVo;
import com.zb.kl.kldtcommons.common.RequestPage;
public interface DemoService {

    boolean add(DemoVo demoTest);
    DemoVo find(DemoVo demoTest);
    PageInfo<DemoEntity> pageList(RequestPage<DemoVo> demoTest);
}
