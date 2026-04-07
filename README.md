# Program Interpreter (Java)

## Description
This project is a Java-based interpreter for a simple programming language. It reads a program from a file, processes each line, and executes statements involving variables, arithmetic expressions, and control flow.

## Features
- Variable assignment and storage
- Arithmetic operations using `+`, `-`, `*`, and `/`
- Control flow with `IF` and `GOTO`
- `PRINT` statements for output
- File-based program loading
- Error handling for invalid syntax, undefined variables, missing `END`, and division by zero

## Technologies Used
- Java
- Swing
- File I/O
- Linked data structures

## How It Works
The interpreter loads a text-based program file, stores program lines in a linked structure, and executes them one by one. It supports simple commands such as:
- `PRINT x`
- `x = 5`
- `IF x IS 5 THEN GOTO 10`
- `GOTO 3`
- `END`

## What I Learned
- How to simulate execution of a simple programming language
- How to use linked data structures to manage program flow and variables
- How to design runtime error handling for invalid input and execution errors
- How to build a Java GUI that interacts with file input and program output

## Author
Hayden Lee Green
