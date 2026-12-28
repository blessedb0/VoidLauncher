#ifndef VOID_TEST_ANDROID_DLEXT_H
#define VOID_TEST_ANDROID_DLEXT_H

struct android_namespace_t;

typedef struct android_dlextinfo {
    unsigned long flags;
    struct android_namespace_t *library_namespace;
} android_dlextinfo;

#define ANDROID_DLEXT_USE_NAMESPACE 0x00000020UL

void *android_dlopen_ext(const char *, int, const android_dlextinfo *);

#endif
