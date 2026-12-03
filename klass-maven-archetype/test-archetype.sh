#!/usr/bin/env bash
# Generates a project from the installed archetype into a temporary directory and builds it.
# Run `just install` first, because the generated project resolves the archetype and the Klass modules from the local repository.

set -euo pipefail

script_directory=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
archetype_version=$(mvn --file "$script_directory/pom.xml" --non-recursive --quiet help:evaluate -Dexpression=project.version -DforceStdout)
output_directory=$(mktemp -d)

cd "$output_directory"

mvn archetype:generate \
  -DarchetypeCatalog=local \
  -DarchetypeGroupId=cool.klass \
  -DarchetypeArtifactId=klass-maven-archetype \
  -DarchetypeVersion="$archetype_version" \
  -DinteractiveMode=false \
  -DgroupId=com.example.archetype \
  -DartifactId=archetype-example \
  -Dversion=0.1.0-SNAPSHOT \
  -Dpackage=com.example.archetype \
  -Dname=ArchetypeExample

cd archetype-example

mvn verify
