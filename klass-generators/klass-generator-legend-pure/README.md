# Klass Generator: Legend Pure

Generates [FINOS Legend](https://legend.finos.org/) grammar from a Klass domain model, so that Legend can query the tables a Klass application creates.

The Maven goal is `klass-generator-legend-pure:generate-legend-pure`. It takes `rootPackageName` and `applicationName`, and writes one file, `<rootPackageName as directories>/<applicationName>.pure`, to `target/generated-resources/legend-pure`. See `xample-projects/stackoverflow/stackoverflow-legend-pure/pom.xml` for the plugin configuration.

The file has three sections and no `###Connection` or `###Runtime`, because those depend on the deployment.

## What maps to what

| Klass                                         | Legend                                                                                                                                                               |
| --------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Package `com.example`                         | Elements in `com::example::model`, the store `com::example::store::<applicationName>Database`, and the mapping `com::example::mapping::<applicationName>Mapping`     |
| `enumeration`                                 | `Enum`, and an `EnumerationMapping` from each literal's pretty name, which is what the column stores                                                                 |
| `class`                                       | `Class`, a `Table`, and a `Relational` class mapping                                                                                                                 |
| `interface`                                   | `Class` that the implementing classes extend. It has no table and no mapping.                                                                                        |
| `extends`                                     | `extends`. The subclass table holds the keys and the subclass's own columns. The mapping reaches inherited columns through a `Join` named `<Subclass>_<Superclass>`. |
| `association`                                 | `Association`, a `Join` named after the association, and an `AssociationMapping`. A self-association gets one join per end, named `<Association>_<end>`.             |
| `systemTemporal`                              | `<<temporal.processingtemporal>>` and `milestoning(processing(...))`                                                                                                 |
| `validTemporal`                               | `<<temporal.businesstemporal>>` and `milestoning(business(...))`                                                                                                     |
| `bitemporal`                                  | `<<temporal.bitemporal>>` and both milestoning clauses                                                                                                               |
| `versioned`, `audited`                        | No Legend equivalent. The version class, the audit properties, and their associations appear as ordinary classes, properties, and associations.                      |
| `private` property                            | A column only. The `Class` and its mapping leave the property out.                                                                                                   |
| `String`, enumeration properties              | `String` or the `Enum`, in a `VARCHAR` column sized by `maxLength`, 255 by default                                                                                   |
| `Integer`, `Long`                             | `Integer`, in an `INTEGER` or `BIGINT` column                                                                                                                        |
| `Double`, `Float`                             | `Float`, in a `DOUBLE` or `REAL` column                                                                                                                              |
| `Boolean`                                     | `Boolean`, in a `BIT` column                                                                                                                                         |
| `Instant`                                     | `DateTime`, in a `TIMESTAMP` column                                                                                                                                  |
| `LocalDate`                                   | `StrictDate`, in a `DATE` column                                                                                                                                     |
| Multiplicities `1..1`, `0..1`, `0..*`, `1..*` | `[1]`, `[0..1]`, `[*]`, `[1..*]`                                                                                                                                     |

Table and column names are the `UPPER_SNAKE_CASE` names from the Liquibase schema generator. Names that are reserved words in H2 or PostgreSQL, such as `USER` and `KEY`, are quoted.

The milestoning infinity date is Reladomo's, `9999-12-01 23:59:00`.

## What is left out

- Services, projections, and parameterized properties.
- Derived properties, which have no column.
- Private properties, in the `Class` and in its mapping. A private property, typically a foreign key, belongs to the store and not to the model. Its column is still in the table, a private key column is still `PRIMARY KEY`, and joins still use it. A class whose properties are all private is an empty `Class` whose mapping has only `~mainTable`. An enumeration that only private properties use has no `EnumerationMapping`.
- The `private` modifier on an association end. Legend requires an `Association` to have both of its ends, so a private end is generated like any other.
- The temporal properties `system`, `systemFrom`, `systemTo`, `valid`, `validFrom`, and `validTo`. Pure supplies the milestoning dates of a temporal class itself. The columns are still in the table.
- Tables and mappings for transient classes.
- An association whose relationship is more than equalities between columns of the two tables and comparisons to null, joined with `&&`, or that involves a transient class. The generator leaves out its `Association`, `Join`, and mapping, and writes a comment in the model section that lists every reason. The Maven goal fails and reports every such association, so a model that cannot be fully mapped never produces a partial file silently.
- The mapping of an inherited association end on a subclass. The end is mapped only for the class that declares it.
