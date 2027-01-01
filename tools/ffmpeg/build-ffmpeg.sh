#!/usr/bin/env bash
# Builds a small FFmpeg (WMV2 + WMA2 encoder, ASF muxer, common decoders) for arm64-v8a and armeabi-v7a and puts the programs at
#   app/src/main/jniLibs/<abi>/libffmpeg.so
# The app starts it as a process (core/media/FfmpegWmv.kt). Needs the Android NDK (ANDROID_NDK_HOME) on Linux; run from any folder:
#   tools/ffmpeg/build-ffmpeg.sh            # both ABIs
#   tools/ffmpeg/build-ffmpeg.sh arm64-v8a  # one ABI
# The source is FFmpeg ${FFMPEG_TAG} from GitHub, built as LGPL (no GPL parts, no external libraries).
set -euo pipefail

FFMPEG_TAG="${FFMPEG_TAG:-n6.1.2}"
API=24
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
WORK="${FFMPEG_WORK:-$ROOT/build/ffmpeg}"
ABIS=("$@"); [ ${#ABIS[@]} -eq 0 ] && ABIS=(arm64-v8a armeabi-v7a)

NDK="${ANDROID_NDK_HOME:-${ANDROID_NDK_LATEST_HOME:-${ANDROID_NDK_ROOT:-}}}"
if [ -z "$NDK" ] || [ ! -d "$NDK" ]; then
  NDK="$(ls -d "${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/nonexistent}}"/ndk/* 2>/dev/null | sort -V | tail -1 || true)"
fi
[ -d "$NDK" ] || { echo "Android NDK not found (set ANDROID_NDK_HOME)"; exit 1; }
TC="$NDK/toolchains/llvm/prebuilt/linux-x86_64"
echo "NDK: $NDK"

mkdir -p "$WORK"
SRC="$WORK/src"
if [ ! -f "$SRC/configure" ]; then
  rm -rf "$SRC"; mkdir -p "$SRC"
  curl -fsSL --retry 5 "https://github.com/FFmpeg/FFmpeg/archive/refs/tags/${FFMPEG_TAG}.tar.gz" | tar xz -C "$SRC" --strip-components=1
fi

COMMON=(
  --disable-everything --disable-programs --enable-ffmpeg --disable-doc --disable-network --disable-autodetect --disable-debug
  --disable-avdevice --disable-postproc --enable-swscale --enable-swresample --enable-avfilter
  --enable-protocol=file,pipe
  --enable-demuxer=mov,matroska,avi,asf,mpegts,mpegps,mpegvideo,flv,ogg,mp3,wav,aac,m4v,h264,hevc,vc1
  --enable-muxer=asf
  --enable-decoder=h264,hevc,mpeg4,msmpeg4v1,msmpeg4v2,msmpeg4v3,wmv1,wmv2,wmv3,vc1,mpeg1video,mpeg2video,vp8,vp9,flv,h263,theora,mjpeg,aac,aac_latm,mp3,mp2,vorbis,opus,flac,wmav1,wmav2,wmapro,wmalossless,ac3,pcm_s16le,pcm_s16be,pcm_u8,pcm_s24le,adpcm_ms,adpcm_ima_wav
  --enable-encoder=wmv1,wmv2,wmav2
  --enable-parser=h264,hevc,aac,aac_latm,mpeg4video,mpegvideo,mpegaudio,vc1,vorbis,opus,flac,vp8,vp9,ac3,h263,mjpeg
  --enable-bsf=aac_adtstoasc,h264_mp4toannexb,hevc_mp4toannexb,extract_extradata,null
  --enable-filter=buffer,buffersink,abuffer,abuffersink,scale,fps,format,aformat,aresample,null,anull,setsar,setdar,pad,setpts,asetpts,volume
)

for ABI in "${ABIS[@]}"; do
  case "$ABI" in
    arm64-v8a)
      ARCH=aarch64; CPU=armv8-a; CC_TRIPLE="aarch64-linux-android${API}"
      EXTRA=(); CFLAGS="-O2" ;;
    armeabi-v7a)
      ARCH=arm; CPU=armv7-a; CC_TRIPLE="armv7a-linux-androideabi${API}"
      # no hand-written assembly on 32-bit ARM: it needs text relocations that new Android versions reject
      EXTRA=(--disable-asm); CFLAGS="-O2 -march=armv7-a -mfloat-abi=softfp" ;;
    *) echo "unknown ABI $ABI"; exit 1 ;;
  esac
  B="$WORK/build-$ABI"
  rm -rf "$B"; mkdir -p "$B"; cd "$B"
  "$SRC/configure" "${COMMON[@]}" "${EXTRA[@]}" \
    --enable-cross-compile --target-os=android --arch="$ARCH" --cpu="$CPU" \
    --cc="$TC/bin/${CC_TRIPLE}-clang" --cxx="$TC/bin/${CC_TRIPLE}-clang++" \
    --ar="$TC/bin/llvm-ar" --nm="$TC/bin/llvm-nm" --ranlib="$TC/bin/llvm-ranlib" --strip="$TC/bin/llvm-strip" \
    --enable-pic --extra-cflags="$CFLAGS" --extra-ldflags="-pie -Wl,-z,max-page-size=16384" \
    --prefix="$B/out"
  make -j"$(nproc)"
  OUT="$ROOT/app/src/main/jniLibs/$ABI"
  mkdir -p "$OUT"
  cp ffmpeg "$OUT/libffmpeg.so"
  "$TC/bin/llvm-strip" "$OUT/libffmpeg.so"
  ls -l "$OUT/libffmpeg.so"
done
