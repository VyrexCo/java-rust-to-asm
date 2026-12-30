bits 64
default rel
global main

section .data
v_a dd 7
v_b dd 0

section .text
main:
    mov eax, [v_a]
    imul eax, 2
    sub eax, 1
    cmp eax, 1
    je match1_case1
    cmp eax, 3
    je match1_case1
    cmp eax, 5
    je match1_case1
    cmp eax, 6
    jl match1_other
    cmp eax, 20
    jle match1_case2
    jmp match1_other
match1_case1:
    mov dword [v_b], 0
    jmp match1_end
match1_case2:
    mov eax, [v_a]
    cmp eax, 7
    je match2_case1
    jmp match2_other
match2_case1:
    mov dword [v_b], 100
    jmp match2_end
match2_other:
    mov dword [v_b], 200
match2_end:
    jmp match1_end
match1_other:
    mov dword [v_b], -1
match1_end:
    mov eax, 0
    ret
