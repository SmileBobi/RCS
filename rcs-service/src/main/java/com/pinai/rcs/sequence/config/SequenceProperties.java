package com.pinai.rcs.sequence.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties("sequence.cache")
public class SequenceProperties {

    private Integer step = 1000;
    private Integer retryTimes = 100;

    public SequenceProperties() {
    }

}
