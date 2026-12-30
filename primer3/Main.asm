bits 64
default rel
global main

section .data
v_s dq 0
v_k dq 4

section .text
main:
    mov rax, [v_k]
    add rax, 2
    push rax
    mov rax, [v_k]
    sub rax, 1
    mov rcx, rax
    pop rax
    imul rax, rcx
    mov rcx, 3
    cqo
    idiv rcx
    add rax, [v_k]
    mov [v_s], rax
    mov eax, 0
    ret
