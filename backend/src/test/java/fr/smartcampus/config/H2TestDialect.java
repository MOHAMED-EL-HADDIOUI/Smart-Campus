package fr.smartcampus.config;

import org.hibernate.dialect.H2Dialect;

public class H2TestDialect extends H2Dialect {

    @Override
    public boolean supportsInsertReturning() {
        return false;
    }
}
