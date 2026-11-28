package org.marco.config;

import org.marco.model.Trainee;
import org.marco.model.Trainer;
import org.marco.model.Training;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.util.HashMap;
import java.util.Map;

@Configuration
@PropertySource("classpath:application.properties")
public class StorageConfig {

    @Bean
    public  Map<String, Trainee> traineeMap(){
        return new HashMap<>();
    }

    @Bean
    public  Map<String, Trainer> trainerMap(){
        return new HashMap<>();
    }

    @Bean
    public  Map<Long, Training> trainingMap(){
        return new HashMap<>();
    }
}
