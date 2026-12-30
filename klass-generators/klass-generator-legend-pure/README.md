# Klass Generator: Legend Pure

Generates [FINOS Legend](https://legend.finos.org/) grammar from a Klass domain model.

`LegendPureGenerator` takes a root package name and an application name, and writes one file, `<rootPackageName as directories>/<applicationName>.pure`.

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
- Private properties. A class whose properties are all private is an empty `Class`.
- The `private` modifier on an association end. Legend requires an `Association` to have both of its ends, so a private end is generated like any other.
- The temporal properties `system`, `systemFrom`, `systemTo`, `valid`, `validFrom`, and `validTo`. Pure supplies the milestoning dates of a temporal class itself.
