package com.neueda.leap.config;

import javax.sql.DataSource;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

/**
 * Declares both datasources explicitly: Spring Boot only auto-configures one, and would
 * back off entirely if only the analyst one were defined. The main datasource stays @Primary
 * so MyBatis and spring.sql.init keep using goldenGooseDb.
 */
@Configuration
@MapperScan(basePackages = "com.neueda.leap.src.repo", sqlSessionFactoryRef = "mainSqlSessionFactory")
@MapperScan(basePackages = "com.neueda.leap.src.analyst_path", sqlSessionFactoryRef = "analystSqlSessionFactory")
public class AnalystDataSourceConfig {

    @Bean
    @Primary
    public SqlSessionFactory mainSqlSessionFactory(DataSource dataSource) throws Exception {
        SqlSessionFactoryBean bean = new SqlSessionFactoryBean();
        bean.setDataSource(dataSource);
        // Custom factories bypass the mybatis.* properties, so mapper XML location is set here
        bean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/*.xml"));
        return bean.getObject();
    }

    @Bean
    public SqlSessionFactory analystSqlSessionFactory(
            @Qualifier("analystDataSource") DataSource dataSource) throws Exception {
        SqlSessionFactoryBean bean = new SqlSessionFactoryBean();
        bean.setDataSource(dataSource);
        return bean.getObject();
    }

    @Bean
    @Primary
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean
    public PlatformTransactionManager analystTxManager(@Qualifier("analystDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource")
    public DataSourceProperties dataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    public DataSource dataSource(DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
    }

    @Bean
    @ConfigurationProperties("spring.second-datasource")
    public DataSourceProperties analystDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    public DataSource analystDataSource(
            @Qualifier("analystDataSourceProperties") DataSourceProperties properties) {
        DataSource dataSource = properties.initializeDataSourceBuilder().build();
        // Initialize the analyst database with the same development seed as the main database.
        ResourceDatabasePopulator populator =
                new ResourceDatabasePopulator(
                        new FileSystemResource("db/updatedSchema.sql"),
                        new FileSystemResource("db/updatedData.sql"));
        populator.execute(dataSource);
        return dataSource;
    }

    @Bean
    @Primary
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public JdbcTemplate analystJdbcTemplate(@Qualifier("analystDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
