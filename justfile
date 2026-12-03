group_id_with_slashes := "cool/klass"

import ".just/console.just"
import ".just/maven.just"
import ".just/git.just"
import ".just/git-test.just"

# `just --list --unsorted`
[group('default')]
default:
    @just --list --unsorted

# `mise install`
mise:
    mise install --quiet
    mise current

# clean (maven and git)
@clean: _clean-git _clean-maven _clean-m2

markdownlint:
    markdownlint-cli2 --fix

# Run all formatting tools for pre-commit
verify: test-workflows mvn
    uv tool run pre-commit run --all-files

# Deprecated alias for `verify`
precommit: verify

# `node --test` for the GitHub workflows
test-workflows:
    node --test .github/*.test.mjs

# mvn archetype
[arg("MVN", long="mvn", help="Maven binary to use")]
@archetype MVN=default_mvn:
    just _run "{{ MVN }} {{ ANSI_GREEN }}install{{ ANSI_DEFAULT }} --also-make --projects klass-maven-archetype"

# Generate a project from the archetype and build it
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('test')]
@test-archetype MVN=default_mvn: (install MVN)
    just _run "{{ MVN }} {{ ANSI_GREEN }}verify{{ ANSI_DEFAULT }} --projects klass-maven-archetype {{ ANSI_MAGENTA }}-Darchetype.test.skip=false{{ ANSI_DEFAULT }}"

# Override this with a command called `woof` which notifies you in whatever ways you prefer.
# My `woof` command uses `echo`, `say`, and sends a Pushover notification.
echo_command := env('ECHO_COMMAND', "echo")

coverage_example_app := "xample-projects/coverage-example/coverage-example-dropwizard-application"
coverage_example_config := coverage_example_app / "config-local.json5"
coverage_example_main := "cool.klass.xample.coverage.dropwizard.application.CoverageExampleApplication"
benchmarks_module := "klass-model-converters/klass-compiler-benchmarks"

# Run coverage-example app and open swagger UI
[group('run')]
run-coverage-example:
    #!/usr/bin/env bash
    set -uo pipefail
    echo "{{ ANSI_BOLD }}Starting CoverageExampleApplication...{{ ANSI_NORMAL }}"
    echo "Swagger UI will open at http://localhost:8080/swagger/"
    echo "ReDoc will be available at http://localhost:8080/redoc/"
    echo ""

    # Open swagger after a delay (in background)
    (sleep 20 && open http://localhost:8080/swagger/) &

    # Run the application (foreground, so Ctrl+C stops it)
    just _run "mvn -f {{ ANSI_YELLOW }}{{ coverage_example_app }}/pom.xml{{ ANSI_DEFAULT }} exec:java -Dexec.mainClass=\"{{ ANSI_YELLOW }}{{ coverage_example_main }}{{ ANSI_DEFAULT }}\" -Dexec.args=\"server {{ ANSI_YELLOW }}{{ coverage_example_config }}{{ ANSI_DEFAULT }}\""

# Run the whole-corpus compile benchmark under a JMH profiler (jfr, async, gc, ...)
[group('run')]
bench-profile PROFILER="jfr":
    just _run "mvn -f {{ ANSI_YELLOW }}{{ benchmarks_module }}/pom.xml{{ ANSI_DEFAULT }} exec:java -Dexec.mainClass=\"org.openjdk.jmh.Main\" -Dexec.args=\"KlassCorpusBenchmark -prof {{ ANSI_YELLOW }}{{ PROFILER }}{{ ANSI_DEFAULT }}\""
