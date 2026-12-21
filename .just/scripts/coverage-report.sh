#!/usr/bin/env bash
# Merges every module's jacoco.exec into one report over every module's hand-written classes.
# A module's own report credits only its own tests, but most Klass code is tested from other modules.
# Usage: coverage-report.sh <jacoco-cli-jar> <output-directory>
set -euo pipefail

cli_jar="$1"
output_directory="$2"
classes_directory="$output_directory/classes"

rm -rf "$output_directory"
mkdir -p "$classes_directory"

# Copy each module's classes into its own directory, so classes with the same name in two modules do not collide.
while IFS= read -r module_classes; do
    module_target="$(dirname "$module_classes")"
    module_copy="$classes_directory/${module_target#./}"
    mkdir -p "$module_copy"
    cp -R "$module_classes/." "$module_copy"

    # Remove the classes compiled from generated sources, such as the ANTLR parser and the code Klass generates.
    if [ -d "$module_target/generated-sources" ]; then
        while IFS= read -r generated_source; do
            relative_path="$(echo "$generated_source" | sed -E 's#^[^/]+/##')"
            rm -f "$module_copy/${relative_path%.java}.class" "$module_copy/${relative_path%.java}"\$*.class
        done < <(cd "$module_target/generated-sources" && find . -name '*.java' | sed 's#^\./##')
    fi
done < <(find . -path ./"$output_directory" -prune -o -path '*/target/classes' -type d -print)

execution_data=()
while IFS= read -r execution_file; do
    execution_data+=("$execution_file")
done < <(find . -path '*/target/jacoco.exec' -type f)

java -jar "$cli_jar" report "${execution_data[@]}" \
    --classfiles "$classes_directory" \
    --xml "$output_directory/jacoco.xml" \
    --html "$output_directory/html"
