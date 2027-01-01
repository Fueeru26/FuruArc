#!/usr/bin/env bash
# Builds the Rust core (rust/furuarc_core) for Android and puts it at app/src/main/jniLibs/<abi>/libfuruarc_core.so.
# Needs rustup/cargo and the Android NDK (ANDROID_NDK_HOME). No external crates, so nothing is downloaded except the Rust targets.
#   tools/rust/build-rust.sh              # arm64-v8a and armeabi-v7a
#   tools/rust/build-rust.sh arm64-v8a
set -euo pipefail
API=24
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
ABIS=("$@"); [ ${#ABIS[@]} -eq 0 ] && ABIS=(arm64-v8a armeabi-v7a)

NDK="${ANDROID_NDK_HOME:-${ANDROID_NDK_LATEST_HOME:-${ANDROID_NDK_ROOT:-}}}"
if [ -z "$NDK" ] || [ ! -d "$NDK" ]; then
  NDK="$(ls -d "${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/nonexistent}}"/ndk/* 2>/dev/null | sort -V | tail -1 || true)"
fi
[ -d "$NDK" ] || { echo "Android NDK not found (set ANDROID_NDK_HOME)"; exit 1; }
TC="$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin"

for ABI in "${ABIS[@]}"; do
  case "$ABI" in
    arm64-v8a)   TARGET=aarch64-linux-android;   LINKER="$TC/aarch64-linux-android${API}-clang";   VAR=AARCH64_LINUX_ANDROID ;;
    armeabi-v7a) TARGET=armv7-linux-androideabi; LINKER="$TC/armv7a-linux-androideabi${API}-clang"; VAR=ARMV7_LINUX_ANDROIDEABI ;;
    *) echo "unknown ABI $ABI"; exit 1 ;;
  esac
  rustup target add "$TARGET"
  export "CARGO_TARGET_${VAR}_LINKER=$LINKER"
  # 16 KB page alignment (required by newer Android versions)
  export "CARGO_TARGET_${VAR}_RUSTFLAGS=-C link-arg=-Wl,-z,max-page-size=16384"
  cargo build --release --manifest-path "$ROOT/rust/furuarc_core/Cargo.toml" --target "$TARGET"
  OUT="$ROOT/app/src/main/jniLibs/$ABI"
  mkdir -p "$OUT"
  cp "$ROOT/rust/furuarc_core/target/$TARGET/release/libfuruarc_core.so" "$OUT/libfuruarc_core.so"
  ls -l "$OUT/libfuruarc_core.so"
done
