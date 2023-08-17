package com.egrand.sweetapi.plugin.db.service;

public interface EgdTenantDataSourceService {
    /**
     * 重新拉取数据源
     * @return
     */
    Boolean pullDataSource();

    /**
     * 删除不可用数据源
     * @return
     */
    Boolean removeDataSource();

    /**
     * 启动定时刷新数据源
     */
    void schedule();

    /**
     * 停止定时刷新数据源
     */
    void deschedule();

}
