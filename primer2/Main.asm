bits 64
default rel
global main

section .data
v_a dd 5
v_b dd -7
v_c dq 100000

section .text
main:
    mov eax, 0
    ret
