package com.egrand.sweetapi.modules;

import com.egrand.sweetapi.core.ModuleService;
import com.egrand.sweetapi.core.Module;
import com.egrand.sweetapi.core.TenantService;
import com.gitee.bluesweeter.plugin.service.impl.PluginServiceFactory;
import lombok.extern.slf4j.Slf4j;
import org.pf4j.PluginStateEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class ModuleServiceFactory extends PluginServiceFactory<ModuleService> {

    @Autowired
    private TenantService tenantService;

    /**
     * 插件包含的接口实例，由插件启动和停止来维护
     */
    private Map<String, List<ModuleService>> pluginBeanList = new HashMap<>();

    /**
     * 主ApplicationContext中注解@Module的类，插件ApplicationContext中通过@Extension扩展到主ApplicationContext
     */
    private Map<String, Object> annotateModuleMap = new ConcurrentHashMap();

    @Override
    protected Class getClazz() {
        return ModuleService.class;
    }

    public Map<String, Object> getAnnotateModuleMap() {
        return this.annotateModuleMap;
    }

    @Override
    public Map<String, ModuleService> listPluginService() {
        Map<String, ModuleService> moduleServiceMap = super.listPluginService();
        Map<String, ModuleService> allModuleService = new HashMap<>();
        // 主ApplicationContext中实现ModuleService的Bean
        if (null != moduleServiceMap && moduleServiceMap.size() != 0)
            allModuleService.putAll(moduleServiceMap);
        // 插件ApplicationContext中实现ModuleService的Bean
        pluginBeanList.values().forEach(moduleServiceList ->
                moduleServiceList.forEach(moduleService ->
                        allModuleService.put(moduleService.getType(), moduleService)));
        // 主ApplicationContext中注解@Module的类
        // 插件ApplicationContext中通过@Extension扩展到主ApplicationContext
        annotateModuleMap = new ConcurrentHashMap();
        applicationContext.getBeansWithAnnotation(Module.class).values().forEach(module -> {
            String moduleName = AnnotationUtils.findAnnotation(module.getClass(), Module.class).value();
            annotateModuleMap.put(moduleName, module);
        });
        return allModuleService;
    }

    @Override
    public String getPrimaryKey() {
        return this.tenantService.getTenant();
    }

    @Override
    public void onPluginStarted(PluginStateEvent pluginStateEvent, List<ModuleService> beanList,
                                List<Class<ModuleService>> extensionClasses) {
        if (null == beanList || beanList.size() == 0)
            return;
        this.pluginBeanList.put(pluginStateEvent.getPlugin().getPluginId(), beanList);
    }

    @Override
    public void onPluginStopped(PluginStateEvent pluginStateEvent, List<ModuleService> beanList,
                                List<Class<ModuleService>> extensionClasses) {
        this.pluginBeanList.remove(pluginStateEvent.getPlugin().getPluginId());
    }

}
