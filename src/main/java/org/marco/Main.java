package org.marco;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main {
    private static final Logger LOGGER = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        ApplicationContext ctx = new AnnotationConfigApplicationContext("org.marco");
        GymFacade gymFacade = ctx.getBean(GymFacade.class);
        LOGGER.info("Gym CRM application context initialized; facade is ready");
    }
}
