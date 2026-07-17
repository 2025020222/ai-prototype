package com.linxian.service;

import com.linxian.vo.*;

public interface HomeService {
    /**
     * 获取首页聚合数据：Banner + 分类入口 + 推荐商品
     */
    HomeDataVO getHomeData();
}
