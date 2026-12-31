#ifndef POJAVLAUNCHER_ELF_HINTER_H
#define POJAVLAUNCHER_ELF_HINTER_H

#include <stdbool.h>

#define HINTER_MAX_LIBRARIES 512

typedef struct {
    void* popstack[HINTER_MAX_LIBRARIES];
    int stack_top;
    const char* visiting[HINTER_MAX_LIBRARIES];
    int visiting_top;
} hinter_t;

void hinter_process(hinter_t* hinter, const char* lib);
void hinter_free(hinter_t* hinter);

#endif //POJAVLAUNCHER_ELF_HINTER_H
