#!/bin/bash

set -euxo pipefail

sbt scalafmtSbtCheck clean g8

# giter8 renders an unknown field as itself instead of failing, so a mistyped one survives into the generated project
# and everything downstream still builds around it. Nothing generated may carry template syntax.
if grep -rnF -e ';format=' -e '$name$' target/g8; then
  echo "unsubstituted giter8 syntax in the generated project" >&2
  exit 1
fi

# The real check: whatever a new repository would run on its first commit, run here against a freshly generated one.
# It also proves the executable bit survives generation, since nothing else would be able to invoke this.
cd target/g8
./test.sh
