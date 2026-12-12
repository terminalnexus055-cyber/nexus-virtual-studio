#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
OUTPUT_DIR="${OUTPUT_DIR:-$SCRIPT_DIR/../dist-guest}"
mkdir -p "$OUTPUT_DIR"

IMAGE_NAME="debian-13-generic-arm64-daily.qcow2"
BASE_URL="https://cloud.debian.org/images/cloud/trixie/daily/latest"
DISK="$OUTPUT_DIR/nexus-debian-arm64-xfce.qcow2"
SEED="$OUTPUT_DIR/nexus-cloud-init-seed.iso"
SUMS="$OUTPUT_DIR/SHA256SUMS.txt"

curl --fail --location --retry 4 --retry-delay 2 "$BASE_URL/$IMAGE_NAME" -o "$DISK"
curl --fail --location --retry 4 --retry-delay 2 "$BASE_URL/SHA512SUMS" -o "$OUTPUT_DIR/SHA512SUMS.upstream"

EXPECTED_SHA512="$(awk -v name="$IMAGE_NAME" '$2 == name || $2 == "*" name {print $1; exit}' "$OUTPUT_DIR/SHA512SUMS.upstream")"
if [[ -z "$EXPECTED_SHA512" ]]; then
  echo "Debian SHA512SUMS does not contain $IMAGE_NAME; refusing an unverified image." >&2
  exit 1
fi
printf '%s  %s\n' "$EXPECTED_SHA512" "$DISK" | sha512sum --check -

qemu-img info "$DISK" | tee "$OUTPUT_DIR/qemu-img-info.txt"
qemu-img check "$DISK"
qemu-img resize "$DISK" 8G
qemu-img info "$DISK" | tee "$OUTPUT_DIR/qemu-img-info-resized.txt"

cloud-localds "$SEED" "$SCRIPT_DIR/user-data" "$SCRIPT_DIR/meta-data"
test -s "$SEED"
test -s "$DISK"
sha256sum "$DISK" "$SEED" > "$SUMS"

echo "Guest image: $DISK"
echo "Cloud-init seed: $SEED"
echo "Checksums: $SUMS"
