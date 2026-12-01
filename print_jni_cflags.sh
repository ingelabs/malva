os_name=$(uname -s | tr '[:upper:]' '[:lower:]')

has_jni_headers() {
  [ -n "$1" ] && [ -f "$1/include/jni.h" ] && [ -f "$1/include/$os_name/jni_md.h" ]
}

java_home_from_javac() {
  command -v "$1" >/dev/null 2>&1 || return
  "$1" -J-XshowSettings:properties -version 2>&1 | sed -n 's/^[[:space:]]*java\.home = //p'
}

jdk_home=${JAVA_HOME:-}
if [ -z "$jdk_home" ]; then
  # Try $JAVAC first, then any javac on the PATH
  for cmd in "$JAVAC" javac; do
    jdk_home=$(java_home_from_javac "$cmd")
    jdk_home=${jdk_home%/jre}
    has_jni_headers "$jdk_home" && break
  done

  if [ "$os_name" = darwin ] && ! has_jni_headers "$jdk_home"; then
    jdk_home=$(/usr/libexec/java_home 2>/dev/null)
  fi
fi

has_jni_headers "$jdk_home" || exit 1

# Quote the paths so that each -I argument is a single word,
# even if it contains spaces
printf '%s\n' "-I'$jdk_home/include' -I'$jdk_home/include/$os_name'"
