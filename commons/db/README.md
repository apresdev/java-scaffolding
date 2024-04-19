# Database

This module provides a simple abstraction logic around a data-access layer. It is mostly geared towards RDBMS and JDBC for now, but can evolve to be
more generic and work also with no-SQL databases or document stores.

## SQL

The [`SqlDbConnector`](sql/src/main/java/dev.apres.scaffolding/db/sql/SqlDbConnector.java) provides a simple interface to execute queries against a
database supporting SQL. It doesn't implement all the features that JDBC offers, but is much simpler and tries to do the right thing by default
without having to know anything about the JDBC interface, which can be quite complicated at times even for simple operations.

A [`SqlQuery`](sql/src/main/java/dev.apres.scaffolding/db/sql/SqlQuery.java) can be used to execute prepared statements without having to deal with
SQL-specific data types. And the [`SqlInsertQuery`](sql/src/main/java/dev.apres.scaffolding/db/sql/SqlInsertQuery.java) wrapper to insert multiple
records in a prepared statement.

Results are read using a [`DbRecordBuilder`], which also hides some of the SQL-specific data types by using instead a
[`ValueType`](../core/README.md#value-type).

The JDBC implementation relies on [HikariCP](https://github.com/brettwooldridge/HikariCP) for the connection pooling.

Implementations are provided for the following databases, simply by adding the Dagger module:

* [`Postgres`](postgres/src/main/java/dev.apres.scaffolding/db/postgres/PostgresModule.java), see [PostgreSQL](https://www.postgresql.org/)
* [`MySql`](mysql/src/main/java/dev.apres.scaffolding/db/mysql/MySqlModule.java), see [MySQL](https://www.mysql.com/)
* [`DuckDb`](duckdb/src/main/java/dev.apres.scaffolding/db/duckdb/DuckDbModule.java), see [DuckDB](https://duckdb.org/)
* [`HSQLDB`](sql/src/main/java/dev.apres.scaffolding/db/sql/hsqldb/HsqlDbModule.java), see [HSQLDB](https://www.hsqldb.org/). Clients will need to
  explicitly add the HSQLDB driver to the classpath to use it (`org.hsqldb:hsqldb`).

New implementations can easily be added simply by extending [`JdbcConnector`](sql/src/main/java/dev.apres.scaffolding/db/sql/jdbc/JdbcConnector.java)
and providing the right JDBC url through the matching configuration object, and a
[`JdbcConnectorProvider`](sql/src/main/java/dev.apres.scaffolding/db/sql/jdbc/JdbcConnectorProvider.java) to create new connector for each database
configuration.
