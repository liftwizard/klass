default_mvn := env('MVN_BINARY', "mvn")
default_target := env('MVN_TARGET', "verify")
default_flags := env('MVN_FLAGS', "--threads 2C")
skip_tests_flags := default_flags + " -DskipTests"

# The Jacoco version in the jacoco-maven-plugin profile of liftwizard-profile-parent.
jacoco_version := "0.8.16"

default_verify_profiles := env('MVN_VERIFY_PROFILES', "spotless-preserve-cache,errorprone-strict,maven-enforcer-plugin,maven-dependency-plugin,maven-javadoc-plugin")
default_checkstyle_profiles := env('MVN_CHECKSTYLE_PROFILES', "checkstyle-semantics,checkstyle-semantics-strict")
default_spotless_profiles := env('MVN_SPOTLESS_PROFILES', "spotless-apply,spotless-formats,spotless-java,spotless-java-unused-imports,spotless-java-cleanthat,spotless-sql,spotless-pom")
default_profiles := env('MVN_PROFILES', "--activate-profiles " + default_verify_profiles + "," + default_checkstyle_profiles + "," + default_spotless_profiles)

# Run `mvn` with configurable target, profiles, and flags
[arg("MVN", long="mvn", help="Maven binary to use")]
[arg("TARGET", long="target", help="Maven target/phase to run")]
[arg("PROFILES", long="profiles", help="Maven profile activation string")]
[group('build')]
mvn MVN=default_mvn TARGET=default_target PROFILES=default_profiles *FLAGS=default_flags:
    #!/usr/bin/env bash
    set -uo pipefail

    if command -v should-skip-commit >/dev/null 2>&1 && should-skip-commit HEAD; then
        exit 0
    fi

    # Set colors based on whether values match defaults
    if [ "{{ MVN }}" = "{{ default_mvn }}" ]; then MVN_COLOR="{{ ANSI_GRAY }}"; else MVN_COLOR="{{ ANSI_MAGENTA }}"; fi
    if [ "{{ TARGET }}" = "{{ default_target }}" ]; then TARGET_COLOR="{{ ANSI_GRAY }}"; else TARGET_COLOR="{{ ANSI_GREEN }}"; fi
    if [ "{{ PROFILES }}" = "{{ default_profiles }}" ]; then PROFILES_COLOR="{{ ANSI_GRAY }}"; else PROFILES_COLOR="{{ ANSI_BLUE }}"; fi
    if [ "{{ FLAGS }}" = "{{ default_flags }}" ]; then FLAGS_COLOR="{{ ANSI_GRAY }}"; else FLAGS_COLOR="{{ ANSI_MAGENTA }}"; fi

    just _run "${MVN_COLOR}{{ MVN }}{{ ANSI_DEFAULT }} ${TARGET_COLOR}{{ TARGET }}{{ ANSI_DEFAULT }} ${FLAGS_COLOR}{{ FLAGS }}{{ ANSI_DEFAULT }} ${PROFILES_COLOR}{{ PROFILES }}{{ ANSI_DEFAULT }}"

    EXIT_CODE=$?
    if [ $EXIT_CODE -eq 0 ]; then
        exit 0
    fi

    DIRECTORY=$(basename $(pwd))
    COMMIT_MESSAGE=$(git log --format=%B -n 1 HEAD)

    MESSAGE="Failed in directory ${DIRECTORY} on commit: '${COMMIT_MESSAGE}' with exit code ${EXIT_CODE}"
    {{ echo_command }} "$MESSAGE"
    exit $EXIT_CODE

# clean ~/.m2 with `rm -rf ~/.m2/repository/...`
[group('clean')]
_clean-m2:
    #!/usr/bin/env bash
    set -uo pipefail
    just _run "rm -rf ~/.m2/repository/{{ ANSI_YELLOW }}{{ group_id_with_slashes }}{{ ANSI_DEFAULT }}/**/*-SNAPSHOT"
    exit 0

# `mvn clean`
[group('clean')]
@_clean-maven MVN=default_mvn *FLAGS=default_flags: && (mvn MVN "clean" "--activate-profiles spotless-preserve-cache" FLAGS)
    just _run "git clean --quiet --force -dx release.properties **/pom.xml.releaseBackup"

# `mvn verify` without tests
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('build')]
compile MVN=default_mvn: (mvn MVN "verify" "" skip_tests_flags)

# `mvn verify` with tests
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('test')]
test MVN=default_mvn *FLAGS="": (mvn MVN "verify" "" (default_flags + " " + FLAGS))

# `mvn install`
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('build')]
install MVN=default_mvn: (mvn MVN "install" "" skip_tests_flags)

# `mvn` with enforcer plugin
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('lint')]
enforcer MVN=default_mvn: (mvn MVN "verify" "--activate-profiles maven-enforcer-plugin" skip_tests_flags)

# `mvn` with dependency plugin
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('lint')]
dependency MVN=default_mvn: (mvn MVN "verify" "--activate-profiles maven-dependency-plugin" skip_tests_flags)

# `mvn` with javadoc plugin
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('lint')]
javadoc MVN=default_mvn: (mvn MVN "verify" "--activate-profiles maven-javadoc-plugin" skip_tests_flags)

# `mvn` with jacoco plugin for code coverage
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('test')]
coverage MVN=default_mvn: (mvn MVN "verify" "--activate-profiles jacoco-maven-plugin" default_flags)

# Merge the coverage of every module into target/coverage-report, after `just coverage`
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('test')]
coverage-report MVN=default_mvn:
    {{ MVN }} --quiet --non-recursive dependency:copy -Dartifact=org.jacoco:org.jacoco.cli:{{ jacoco_version }}:jar:nodeps -DoutputDirectory=target/jacoco-cli -Dmdep.stripVersion=true
    .just/scripts/coverage-report.sh target/jacoco-cli/org.jacoco.cli-nodeps.jar target/coverage-report

# `mvn` with errorprone
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('lint')]
errorprone MVN=default_mvn: (mvn MVN "verify" "--activate-profiles errorprone" skip_tests_flags)

# `mvn` with errorprone-strict
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('lint')]
errorprone-strict MVN=default_mvn: (mvn MVN "verify" "--activate-profiles errorprone-strict" skip_tests_flags)

# `mvn` with errorprone-patch to generate auto-fixes
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('lint')]
errorprone-patch MVN=default_mvn: (mvn MVN "verify" "--activate-profiles errorprone-patch" skip_tests_flags)

# `mvn` with spotbugs
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('lint')]
spotbugs MVN=default_mvn: (mvn MVN "verify" "--activate-profiles spotbugs-maven-plugin" skip_tests_flags)

# `mvn checkstyle:check` with the given profile
[arg("MVN", long="mvn", help="Maven binary to use")]
[arg("PROFILE", long="profile", help="Checkstyle profile name")]
[arg("FAIL_ON_VIOLATION", long="warn", value="false", help="Warn without failing")]
[group('lint')]
checkstyle-profile PROFILE FAIL_ON_VIOLATION="true" MVN="mvn": (mvn MVN "checkstyle:check" ("--activate-profiles " + PROFILE) (default_flags + " -Dcheckstyle.failOnViolation=" + FAIL_ON_VIOLATION))

# Run checkstyle with all profiles
[arg("MVN", long="mvn", help="Maven binary to use")]
[arg("FAIL_ON_VIOLATION", long="warn", value="false", help="Warn without failing")]
[group('lint')]
checkstyle FAIL_ON_VIOLATION="true" MVN="mvn": (checkstyle-profile "checkstyle-semantics" FAIL_ON_VIOLATION MVN) (checkstyle-profile "checkstyle-formatting" FAIL_ON_VIOLATION MVN) (checkstyle-profile "checkstyle-semantics-strict" FAIL_ON_VIOLATION MVN) (checkstyle-profile "checkstyle-formatting-strict" FAIL_ON_VIOLATION MVN)

# `mvn spotless:apply` with a single formatter
[arg("MVN", long="mvn", help="Maven binary to use")]
[arg("NAME", long="name", help="Spotless formatter (pom, json, yaml, markdown, sql, ...)")]
[group('format')]
spotless NAME MVN=default_mvn: (mvn MVN "spotless:apply" ("--activate-profiles spotless-apply,spotless-" + NAME) default_flags)

# `mvn spotless:apply` with all formatters
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('format')]
spotless-all MVN=default_mvn: (mvn MVN "spotless:apply" ("--activate-profiles " + default_spotless_profiles) default_flags)

# `mvn` with reproducible build check
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('lint')]
reproducible MVN=default_mvn: (mvn MVN "verify artifact:check-buildplan" "" skip_tests_flags)

# `mvn` rewrite dry run
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('format')]
rewrite-dry-run MVN=default_mvn: (mvn MVN "verify org.openrewrite.maven:rewrite-maven-plugin:dryRun" "--activate-profiles rewrite-maven-plugin,rewrite-maven-plugin-dryRun" skip_tests_flags)

# `mvn` rewrite run
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('format')]
rewrite-run MVN=default_mvn: clean (mvn MVN "verify org.openrewrite.maven:rewrite-maven-plugin:run" "--activate-profiles rewrite-maven-plugin" skip_tests_flags)

# `mvn` with rewrite-maven-plugin for single recipe
[arg("MVN", long="mvn", help="Maven binary to use")]
[arg("RECIPE", long="recipe", help="OpenRewrite recipe class name")]
[group('format')]
rewrite RECIPE MVN=default_mvn: (mvn MVN "verify org.openrewrite.maven:rewrite-maven-plugin:run" ("--activate-profiles rewrite-maven-plugin -Drewrite.activeRecipes=" + RECIPE) skip_tests_flags)

# display available updates (dependencies, plugins, properties)
[group('maven')]
@display-updates:
    just _run "mvn {{ ANSI_MAGENTA }}--threads 1{{ ANSI_DEFAULT }} versions:display-dependency-updates versions:display-plugin-updates versions:display-property-updates"

# `mvn dependency:tree`
[group('maven')]
@dependency-tree:
    just _run "mvn {{ ANSI_MAGENTA }}--threads 1{{ ANSI_DEFAULT }} dependency:tree"

# `mvn buildplan:list`
[group('maven')]
@buildplan-list:
    just _run "mvn {{ ANSI_MAGENTA }}--threads 1{{ ANSI_DEFAULT }} buildplan:list"

# `mvn buildplan:list-phase`
[group('maven')]
@buildplan-list-phase:
    just _run "mvn {{ ANSI_MAGENTA }}--threads 1{{ ANSI_DEFAULT }} buildplan:list-phase"

# `mvn wrapper:wrapper`
[arg("VERSION", long="version", help="Maven version for the wrapper")]
[group('maven')]
@wrapper VERSION:
    just _run "mvn {{ ANSI_MAGENTA }}--threads 1{{ ANSI_DEFAULT }} wrapper:wrapper -Dmaven={{ ANSI_YELLOW }}{{ VERSION }}{{ ANSI_DEFAULT }}"

# `mvn release:prepare`
[group('deploy')]
release: clean _check-local-modifications && _clean-git _check-local-modifications
    #!/usr/bin/env bash
    set -Eeuo pipefail

    just _run "git checkout {{ ANSI_BRIGHT_RED }}{{ ANSI_BOLD }}{{ upstream_remote }}/{{ upstream_branch }}{{ ANSI_NORMAL }}"

    CURRENT_VERSION=$(mvn help:evaluate -Dexpression=project.version -q -DforceStdout)

    if [[ $CURRENT_VERSION =~ ([0-9]+)\.([0-9]+)\.([0-9]+)-SNAPSHOT ]]; then
        MAJOR="${BASH_REMATCH[1]}"
        MINOR="${BASH_REMATCH[2]}"
        PATCH="${BASH_REMATCH[3]}"
        NEXT_VERSION="$MAJOR.$((MINOR + 1)).0-SNAPSHOT"
    else
        NEXT_VERSION="$CURRENT_VERSION"
    fi

    echo "Current version is: {{ ANSI_YELLOW }}$CURRENT_VERSION{{ ANSI_DEFAULT }}"

    read -p "Enter next version (default: {{ ANSI_YELLOW }}$NEXT_VERSION{{ ANSI_DEFAULT }}): " INPUT_VERSION
    NEXT_VERSION=${INPUT_VERSION:-$NEXT_VERSION}

    just _run "mvn {{ ANSI_MAGENTA }}--batch-mode{{ ANSI_DEFAULT }} clean release:clean release:prepare -DdevelopmentVersion={{ ANSI_YELLOW }}$NEXT_VERSION{{ ANSI_DEFAULT }}"

# `mvn deploy`
[arg("MVN", long="mvn", help="Maven binary to use")]
[group('deploy')]
deploy MVN="mvn": (mvn MVN "deploy" "--activate-profiles maven-central-deploy,deploy,maven-javadoc-plugin" "--threads 1")
