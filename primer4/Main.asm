bits 64
default rel
global main

section .data
v_t dd 25
v_level dd 0

section .text
main:
    mov eax, [v_t]
    cmp eax, 0
    jl after_range1
    cmp eax, 15
    jle match1_case1
after_range1:
    cmp eax, 16
    jl match1_other
    cmp eax, 30
    jle match1_case2
    jmp match1_other
match1_case1:
    mov dword [v_level], 1
    jmp match1_end
match1_case2:
    mov eax, [v_t]
    mov ecx, 10
    cdq
    idiv ecx
    mov [v_level], eax
    jmp match1_end
match1_other:
    mov dword [v_level], 3
match1_end:
    mov eax, 0
    ret
