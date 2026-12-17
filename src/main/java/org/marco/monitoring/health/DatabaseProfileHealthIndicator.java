package org.marco.monitoring.health;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Component
public class DatabaseProfileHealthIndicator implements HealthIndicator {

    private DataSource dataSource;

    @Value("${gym.health.expected-database}")
    private String dbExpected;

    @Override
    public @Nullable Health health() {
        try(Connection connection = dataSource.getConnection()){
            String dbName = connection.getCatalog();
            if(dbExpected.equals(dbName)){
                return Health.up().build();
            }
            return Health.down().build();
        } catch (SQLException e){
            return Health.down().build();
        }
    }

    @Autowired
    public void setDataSource(DataSource dataSource){
        this.dataSource = dataSource;
    }
}
