package com.boe.epd.scp.image.engine;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.tensorflow.SavedModelBundle;
import org.tensorflow.Session;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

/**
 * @author 10064858
 * @date 2024/3/1 11:05
 */
@Component
public class TfRunnerProvider {
    @Value("${application.image-binary-model}")
    String imageBinaryPath;
    private SavedModelBundle bundle;

    @PostConstruct
    void init() {
        bundle = SavedModelBundle.load(imageBinaryPath);
    }

    public Session.Runner getBinaryRunner() {
        return bundle.session().runner();
    }


    @PreDestroy
    void destroy() {
        if (bundle != null) {
            bundle.close();
        }
    }
}
