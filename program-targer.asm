section .data
    format db '%d ', 0
    inputFormat db '%d %d %d', 0
    x dd 0
    y dd 0
    z dd 0
    result dd 0
    i dd 0

section .text
    extern _printf, _scanf
    global _main

_main:
    mov dword [x], 2  ; x = 10b
    mov dword [y], 20 ; y = 20
    mov dword [z], 5  ; z = 5o
    mov eax, [x]
    cmp eax, [y]
    jl _then
    ; else ветка
    mov eax, [x]
    imul eax, [y]
    mov [result], eax
    jmp _end_if
_then:
    mov eax, [x]
    add eax, [z]
    mov [result], eax
_end_if:

    mov dword [i], 1
_for_start:
    cmp dword [i], 5
    jge _end_for
    ; Вывод i
    push dword [i]
    push format
    call _printf
    add esp, 8
    add dword [i], 1
    jmp _for_start
_end_for:

_while_start:
    mov eax, [result]
    cmp eax, 0
    jle _end_while
    ; Вывод result
    push dword [result]
    push format
    call _printf
    add esp, 8
    ; Декремент result для демонстрации
    sub dword [result], 1
    jmp _while_start
_end_while:

    lea eax, [x]
    push eax
    lea eax, [y]
    push eax
    lea eax, [z]
    push eax
    push inputFormat
    call _scanf
    add esp, 16
    mov eax, [x]
    add eax, [y]
    add eax, [z]
    push eax
    push format
    call _printf
    add esp, 8
    ret
