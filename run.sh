#!/usr/bin/env bash
set -euo pipefail

usage() {
    echo "Usage: $0 [PORT]"
    echo "Run the echo server locally with Shenandoah GC and GC logging enabled."
    echo "Example: $0 8080"
}

if [[ $# -ge 1 && ( $1 == --help || $1 == -h ) ]]; then
    usage
    exit 0
fi

if [[ $# -gt 1 ]]; then
    usage >&2
    exit 1
fi

project_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
jar="$project_dir/target/echo.jar"

if [[ ! -f $jar ]]; then
    echo "Error: $jar not found. Build it first with: mvn package" >&2
    exit 1
fi

export JAVA_TOOL_OPTIONS="-XX:+UseShenandoahGC -Xlog:gc*:stdout:time,uptime,level,tags"

exec java -jar "$jar" "$@"
