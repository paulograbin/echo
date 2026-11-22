#!/usr/bin/env bash
set -euo pipefail

usage() {
    echo "Usage: $0 IMAGE[:TAG]"
    echo "Build the Docker image and push it to the specified repository."
    echo "Example: $0 ghcr.io/paulograbin/echo:latest"
}

if [[ $# -eq 1 && ( $1 == --help || $1 == -h ) ]]; then
    usage
    exit 0
fi

if [[ $# -ne 1 || -z ${1:-} || ${1:-} == -* ]]; then
    usage >&2
    exit 1
fi

if ! command -v docker >/dev/null 2>&1; then
    echo "Error: Docker is required." >&2
    exit 1
fi

project_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
image="$1"

docker build --pull --tag "$image" "$project_dir"
docker push "$image"
