#!/usr/bin/env bash
# Inspect the actual nested runtime libraries in one Spring Boot executable.
set -euo pipefail
umask 077
directory=${1:?Supply the build output directory}
shopt -s nullglob
jars=()
for file in "$directory"/*.jar; do
  [[ "$file" != *-plain.jar ]] || continue
  [[ -f "$file" && ! -L "$file" ]] || exit 1
  jars+=("$file")
done
if (( ${#jars[@]} != 1 )); then
  echo "Expected one executable JAR. Clean the build output and rebuild." >&2
  exit 1
fi

scratch=$(mktemp -d "${TMPDIR:-/tmp}/runtime-check.XXXXXXXX")
trap 'rm -rf -- "$scratch"' EXIT
mkdir "$scratch/artifact"
cp "${jars[0]}" "$scratch/artifact/application.jar"

# The rootfs analyzer reads packaged Java archives. A manifest-only scan can
# complete successfully without inspecting any of the nested dependencies.
status=0
trivy rootfs --disable-telemetry --offline-scan --timeout 6m --no-progress \
  --scanners vuln --severity HIGH,CRITICAL --ignore-unfixed --exit-code 1 \
  --format json --list-all-pkgs --output "$scratch/report.json" "$scratch/artifact" || status=$?
packages=$(jq -er '[.Results[]? | select(.Type == "jar") | .Packages[]?
  | select((.FilePath // "") | contains("/BOOT-INF/lib/"))] | length | select(. > 0)' "$scratch/report.json") || {
  echo "Trivy did not report any nested Spring Boot libraries." >&2
  exit 1
}
findings=$(jq -er '[.Results[]? | .Vulnerabilities[]?] | length' "$scratch/report.json")
printf 'Trivy inspected %s nested Java package records. Fixable high or critical findings: %s\n' "$packages" "$findings"
(( status == 0 && findings == 0 ))
