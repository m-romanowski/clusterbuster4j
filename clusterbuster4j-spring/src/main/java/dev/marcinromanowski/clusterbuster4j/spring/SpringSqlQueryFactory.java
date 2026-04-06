package dev.marcinromanowski.clusterbuster4j.spring;

import com.querydsl.sql.Configuration;
import com.querydsl.sql.SQLQueryFactory;
import com.querydsl.sql.spring.SpringConnectionProvider;
import dev.marcinromanowski.clusterbuster4j.sql.extension.PostGISTemplateExtension;

import javax.sql.DataSource;

public class SpringSqlQueryFactory extends SQLQueryFactory {

    public SpringSqlQueryFactory(DataSource dataSource) {
        this(new Configuration(new PostGISTemplateExtension()), dataSource);
    }

    public SpringSqlQueryFactory(Configuration configuration, DataSource dataSource) {
        super(configuration, new SpringConnectionProvider(dataSource));
    }

}
