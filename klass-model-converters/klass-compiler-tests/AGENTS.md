# Compiler tests

Compiler annotation tests extend `AbstractKlassCompilerErrorTestCase`. Each test compiles one `.klass` input from `src/test/inputresources` and compares every error and warning against a recorded file.

## Add a test case

Add to the existing `.klass` input for that annotation code before creating a new test class.

Recorded files contain line numbers, both in their names and inside, so a line added to a `.klass` input changes the recorded file of every annotation below it. Put valid cases at the end of the input, because they have no recorded files to change, and add a new invalid case just above them. Separate them from the invalid cases with a comment, such as `// Valid cases`, so that the next person sees where a new case goes. Put `Valid` in the name of a valid case, because a case that reports no error can look like it isn't part of the test, and someone may delete it.

- When you write a test, decide which compiler error it covers. If its input also draws other errors, remove them where that is easy, because they hide what the test covers. For example, a model with no user class often draws `ERR_ADT_MOD`, and including a user class in the test's domain model avoids it.
- When you clean up existing tests, count the recorded files for each error code. A code with many files is most likely triggered by accident in unrelated tests, so start with the most frequent codes and consolidate or change those tests to stop drawing them.
- Record an error code more than once only for variants that really differ, such as a class and an interface, or a primitive property and an enumeration property.
