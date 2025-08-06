package com.pinai.rcs.config;

import cn.dev33.satoken.interceptor.SaRouteInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.URLUtil;
import com.pinai.rcs.entity.db.PermissionDO;
import com.pinai.rcs.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * 网络配置
 *
 * @author pinai
 * @date 2021/12/13
 */
@Configuration
public class WebConfiguration implements WebMvcConfigurer {

    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private IgnoreUrlsConfig ignoreUrlsConfig;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaRouteInterceptor((request, response, handler) -> {
            String url = URLUtil.getPath(request.getRequestPath());
            // 拦截所有URL请求、要求登录
            SaRouter.match("/**", StpUtil::checkLogin);
            // 获取所有的路由表
            //List<PermissionDO> list = permissionService.excludeDirectoryList();
            //for (PermissionDO resource : list) {
            //    if (antPathMatcher.match(resource.getPath(), url)) {
            //        SaRouter.match(resource.getPath(), () -> StpUtil.checkPermission(resource.getPath()));
            //        break;
            //    }
            //}
        })).addPathPatterns("/**").excludePathPatterns(ignoreUrlsConfig.getUrls());
    }


}
