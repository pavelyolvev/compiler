
section .text
    extern _printf, _scanf
    global _main

_main:
    mov eax, 10b
    mov [x], eax
    mov eax, 20
    mov [y], eax
    mov eax, 5o
    mov [z], eax
    mov eax, [x]
    mov [rltValLeft], eax
    mov eax, [y]
    mov [rltValRight], eax
    mov eax, [rltValLeft]
    mov ebx, [rltValRight]
    cmp eax, ebx
    jge _else1
    mov eax, [x]
    mov ebx, [z]
    add eax, ebx
    mov [tempVar0], eax
    mov eax, [tempVar0]
    mov [result], eax
    jmp _end_if1
_else1:
    mov eax, [x]
    mov ebx, [y]
    imul eax, ebx
    mov [tempVar0], eax
    mov eax, [tempVar0]
    mov [result], eax
_end_if1:
    mov eax, 1
    mov [i], eax
_for_start1:
    mov eax, [i]
    mov [rltValLeft], eax
    mov eax, 5
    mov [rltValRight], eax
    mov eax, [rltValLeft]
    mov ebx, [rltValRight]
    cmp eax, ebx
    jge _for_end1
    push eax
    push outputFormat0
    call _printf
    add esp, 8
    mov eax, [i]
    mov ebx, 1
    add eax, ebx
    mov [tempVar0], eax
    mov eax, [tempVar0]
    mov [i], eax
    jmp _for_start1
_for_end1:
_while_start1:
    mov eax, [result]
    mov [rltValLeft], eax
    mov eax, 0
    mov [rltValRight], eax
    mov eax, [rltValLeft]
    mov ebx, [rltValRight]
    cmp eax, ebx
    jle _while_end1
    push eax
    push outputFormat1
    call _printf
    add esp, 8
    mov eax, [result]
    mov ebx, 1
    sub eax, ebx
    mov [tempVar0], eax
    mov eax, [tempVar0]
    mov [result], eax
    jmp _while_start1
_while_end1:
    lea eax, [x]
    push eax
    lea eax, [y]
    push eax
    lea eax, [z]
    push eax
    push inputFormat0
    call _scanf
    add esp, 16
    mov eax, [x]
    mov ebx, [y]
    add eax, ebx
    mov [tempVar0], eax
    mov eax, [tempVar0]
    mov ebx, [z]
    add eax, ebx
    mov [tempVar1], eax
    push eax
    push outputFormat2
    call _printf
    add esp, 8
    mov eax, 0
    ret
section .data
    outputFormat0 db '%d ', 0
    outputFormat1 db '%d ', 0
    outputFormat2 db '%d ', 0
    inputFormat0 db '%d %d %d', 0
    value dq 0, 0
    rltValLeft dd 0, 0
    ones dd 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF
    rltValRight dd 0, 0
    x dd 0
    y dd 0
    z dd 0
    result dd 0
    i dd 0
    tempVar0 dd 0
    tempVar1 dd 0
