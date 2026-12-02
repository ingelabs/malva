#include <jni.h>

JNIEXPORT void JNICALL
Java_malva_jni_FindClassTest_findClass(JNIEnv *env, jclass cls, jstring name) {
  const char *s = (*env)->GetStringUTFChars(env, name, NULL);
  if (s == NULL)
    return;

  (*env)->FindClass(env, s);
  (*env)->ReleaseStringUTFChars(env, name, s);
}
