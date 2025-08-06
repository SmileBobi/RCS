package com.pinai.rcs.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 忽略url配置
 *
 * @author pinai
 * @date 2021/12/14
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "rcs.ignored")
@Component
public class IgnoreUrlsConfig {

    private List<String> urls = new ArrayList<>();

}
