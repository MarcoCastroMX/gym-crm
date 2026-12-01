package org.marco.config;

import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.GymFacade;
import org.marco.exception.InitialDataLoadException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Component
public class GymDataInitializer {

    @Value("${gym.data.path}")
    private String initializeFileRoute;

    private GymFacade gymFacade;
    public static final String COMMA_DELIMITER = ",";
    public static final Logger LOGGER = LogManager.getLogger();

    @PostConstruct
    public void init(){
        int cont = 0;
        try(Scanner scanner = new Scanner(new File(initializeFileRoute))){
            while(scanner.hasNextLine()){
                List<String> values = getRecordFromLine(scanner.nextLine());
                String type = values.get(0);
                if(type.equals("TRAINEE")){
                    if(values.size() != 5){
                        LOGGER.error("Initial CSV load failed at line {}: TRAINEE expects 5 columns, found {}",cont+1,values.size());
                        throw new IllegalArgumentException("TRAINEE row expects 5 columns");
                    }
                    gymFacade.createTrainee(values.get(1),values.get(2),values.get(3),values.get(4));
                } else if (type.equals("TRAINER")) {
                    if(values.size() != 4){
                        LOGGER.error("Initial CSV load failed at line {}: TRAINER expects 4 columns, found {}",cont+1,values.size());
                        throw new IllegalArgumentException("TRAINER row expects 4 columns");
                    }
                    gymFacade.createTrainer(values.get(1),values.get(2),values.get(3));
                } else if (type.equals("TRAINING")){
                    if(values.size() != 7){
                        LOGGER.error("Initial CSV load failed at line {}: TRAINING expects 7 columns, found {}",cont+1,values.size());
                        throw new IllegalArgumentException("TRAINING row expects 7 columns");
                    }
                    gymFacade.createTraining(values.get(1),values.get(2),values.get(3),values.get(4),values.get(5), Integer.parseInt(values.get(6)));
                }else{
                    LOGGER.error("Initial CSV load failed at line {}: Type= {} is not supported",cont+1,type);
                    throw new IllegalArgumentException("Unsupported CSV record type");
                }
                cont++;
            }
        } catch (FileNotFoundException e) {
            LOGGER.error("CSV File does not exist in the route selected: {}", initializeFileRoute, e);
            throw new InitialDataLoadException("Initial CSV file not found", e);
        } catch (RuntimeException e) {
            throw new InitialDataLoadException("Initial CSV load failed at line " + (cont + 1), e);
        }
        LOGGER.info("The data has been created correctly: {} registers",cont);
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

    public void setInitializeFileRoute(String initializeFileRoute) {
        this.initializeFileRoute = initializeFileRoute;
    }
}
