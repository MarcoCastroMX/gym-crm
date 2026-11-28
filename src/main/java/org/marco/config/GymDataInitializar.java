package org.marco.config;

import jakarta.annotation.PostConstruct;
import org.marco.GymFacade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Component
public class GymDataInitializar {

    @Value("${gym.data.path}")
    private String initializeFileRoute;

    private GymFacade gymFacade;
    public static final String COMMA_DELIMITER = ",";

    @PostConstruct
    public void init(){
        try(Scanner scanner = new Scanner(new File(initializeFileRoute))){
            while(scanner.hasNextLine()){
                List<String> values = getRecordFromLine(scanner.nextLine());
                String type = values.get(0);
                if(type.equals("TRAINEE")){
                    gymFacade.createTrainee(values.get(1),values.get(2),values.get(3),values.get(4));
                } else if (type.equals("TRAINER")) {
                    gymFacade.createTrainer(values.get(1),values.get(2),values.get(3));
                } else{
                    gymFacade.createTraining(values.get(1),values.get(2),values.get(3),values.get(4),values.get(5), Integer.parseInt(values.get(6)));
                }
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @Autowired
    public void setGymFacade(GymFacade gymFacade){
        this.gymFacade = gymFacade;
    }

    private List<String> getRecordFromLine(String line){
        List<String> values = new ArrayList<String>();
        try(Scanner rowScanner = new Scanner(line)){
            rowScanner.useDelimiter(COMMA_DELIMITER);
            while(rowScanner.hasNext()){
                values.add(rowScanner.next());
            }
        }
        return values;
    }
}
