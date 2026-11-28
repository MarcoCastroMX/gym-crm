package org.marco;


import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main {
    public static void main(String[] args) {
        ApplicationContext ctx = new AnnotationConfigApplicationContext("org.marco");
        GymFacade gymFacade = ctx.getBean(GymFacade.class);
    }
}
