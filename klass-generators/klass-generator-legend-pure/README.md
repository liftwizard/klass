# Klass Generator: Legend Pure

Generates [FINOS Legend](https://legend.finos.org/) grammar from a Klass domain model.

The Maven goal is `klass-generator-legend-pure:generate-legend-pure`, in the plugin `klass-generator-legend-pure-plugin`. It takes `rootPackageName` and `applicationName`, and writes one file, `<rootPackageName as directories>/<applicationName>.pure`, to `target/generated-resources/legend-pure`.

The goal logs a warning for each association that the output leaves out, with every reason, and still writes the file.

Nothing checks the output against Legend itself. The tests compare it with a recorded file.

## Model

The `###Pure` section holds the model. Elements of the package `com.example` are in `com::example::model`.

| Klass                                         | Legend                                                                                                                                          |
| --------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------- |
| `enumeration`                                 | `Enum`                                                                                                                                          |
| `class`                                       | `Class`                                                                                                                                         |
| `interface`                                   | `Class` that the implementing classes extend                                                                                                    |
| `extends`                                     | `extends`                                                                                                                                       |
| `association`                                 | `Association`                                                                                                                                   |
| `systemTemporal`                              | `<<temporal.processingtemporal>>`                                                                                                               |
| `validTemporal`                               | `<<temporal.businesstemporal>>`                                                                                                                 |
| `bitemporal`                                  | `<<temporal.bitemporal>>`                                                                                                                       |
| `versioned`, `audited`                        | No Legend equivalent. The version class, the audit properties, and their associations appear as ordinary classes, properties, and associations. |
| `String`                                      | `String`                                                                                                                                        |
| `Integer`, `Long`                             | `Integer`                                                                                                                                       |
| `Double`, `Float`                             | `Float`                                                                                                                                         |
| `Boolean`                                     | `Boolean`                                                                                                                                       |
| `Instant`                                     | `DateTime`                                                                                                                                      |
| `LocalDate`                                   | `StrictDate`                                                                                                                                    |
| Multiplicities `1..1`, `0..1`, `0..*`, `1..*` | `[1]`, `[0..1]`, `[*]`, `[1..*]`                                                                                                                |

The model leaves out:

- Services, projections, and parameterized properties.
- Derived and aggregate properties.
- Private properties. A private property, typically a foreign key, belongs to the store and not to the model. A class whose properties are all private is an empty `Class`.
- An association that the store cannot join, because the mapping needs its joins. A comment that lists every reason takes its place.
- The `private` modifier on an association end. Legend requires an `Association` to have both of its ends, so a private end is generated like any other.
- The temporal properties `system`, `systemFrom`, `systemTo`, `valid`, `validFrom`, and `validTo`. Pure supplies the milestoning dates of a temporal class itself.

## Store

The `###Relational` section holds one database, `com::example::store::<applicationName>Database`, over the tables that a Klass application creates.

| Klass                            | Legend                                                                                                                  |
| -------------------------------- | ----------------------------------------------------------------------------------------------------------------------- |
| `class`                          | `Table`                                                                                                                 |
| `extends`                        | A `Join` named `<Subclass>_<Superclass>` on the keys. The subclass table holds the keys and the subclass's own columns. |
| `association`                    | A `Join` named after the association. A self-association gets one join per end, named `<Association>_<end>`.            |
| `systemTemporal`                 | `milestoning(processing(...))`                                                                                          |
| `validTemporal`                  | `milestoning(business(...))`                                                                                            |
| `bitemporal`                     | Both milestoning clauses                                                                                                |
| `String`, enumeration properties | A `VARCHAR` column sized by `maxLength`, 255 by default                                                                 |
| `Integer`, `Long`                | An `INTEGER` or `BIGINT` column                                                                                         |
| `Double`, `Float`                | A `DOUBLE` or `REAL` column                                                                                             |
| `Boolean`                        | A `BIT` column                                                                                                          |
| `Instant`                        | A `TIMESTAMP` column                                                                                                    |
| `LocalDate`                      | A `DATE` column                                                                                                         |

Table and column names are the `UPPER_SNAKE_CASE` names from the Liquibase schema generator. Names that are reserved words in H2 or PostgreSQL, such as `USER` and `KEY`, are quoted.

The columns of key properties and of `systemTo` and `validTo` are `PRIMARY KEY`. The milestoning infinity date is Reladomo's, `9999-12-01 23:59:00`.

The store leaves out:

- Tables for interfaces and for transient classes.
- Columns for derived and aggregate properties.
- The joins of an association whose relationship is more than equalities between columns of the two tables and comparisons of a column to null, joined with `&&`. An association that involves a transient class, or a column that is in the table of a superclass, has no joins either.

## Mapping

The `###Mapping` section holds one mapping, `com::example::mapping::<applicationName>Mapping`, between the model and the store.

| Klass         | Legend                                                                                                       |
| ------------- | ------------------------------------------------------------------------------------------------------------ |
| `enumeration` | `EnumerationMapping` from each literal's pretty name, which is what the column stores                        |
| `class`       | `Relational` class mapping. It reaches the columns of a superclass table through the join to the superclass. |
| `association` | `AssociationMapping` over the joins of the association                                                       |

The mapping leaves out:

- Interfaces and transient classes, which have no table.
- Private properties. A class whose properties are all private has a mapping with only `~mainTable`. An enumeration that only private properties use has no `EnumerationMapping`.
- The mapping of an inherited association end on a subclass. The end is mapped only for the class that declares it.

The file has no `###Connection` or `###Runtime`, because those depend on the deployment.
