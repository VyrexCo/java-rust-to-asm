bits 64
default rel
global main

section .data
v_x dd 10
v_mes dd 3
v_day dd 0

section .text
main:
    mov eax, [v_mes]
    cmp eax, 2
    je match1_case1
    cmp eax, 4
    je match1_case2
    cmp eax, 6
    je match1_case2
    cmp eax, 9
    je match1_case2
    cmp eax, 11
    je match1_case2
    cmp eax, 13
    jl match1_other
    cmp eax, 19
    jle match1_case3
    jmp match1_other
match1_case1:
    mov dword [v_day], 28
    jmp match1_end
match1_case2:
    mov dword [v_day], 30
    jmp match1_end
match1_case3:
    mov dword [v_day], 50
    jmp match1_end
match1_other:
    mov dword [v_day], 31
match1_end:
    mov eax, 0
    ret
