# CSC 20 — Programming Concepts and Methodology II

A collection of coursework and projects from **CSC 20 at California State University, Sacramento (Sacramento State)**. The repository documents Java programming, object-oriented programming (OOP), data structures, algorithms, graphical interfaces, and introductory web services. Some assignments also use Python, HTML, CSS, and JavaScript.

## Projects and assignments

| Project | Topics | Code / documentation |
| --- | --- | --- |
| Lab 01 — Custom classes and arrays | Classes, objects, methods, arrays | [`src/Main/Lab01.java`](src/Main/Lab01.java) |
| Lab 02 — String parsing | String processing and tokenization | [`src/Main/Lab02.java`](src/Main/Lab02.java) |
| Lab 03 — Interfaces | Interfaces and abstraction | [`src/Main/Lab03.java`](src/Main/Lab03.java) |
| Lab 04 — Packages | Java packages and arithmetic operations | [`Lab04/src/`](Lab04/src/) |
| Lab 05 — Array-backed stack | Stack implementation and operations | [`src/Main/Lab05.java`](src/Main/Lab05.java), [`StackInt.java`](src/Main/StackInt.java) |
| Lab 07 — Searching and sorting | Searching, sorting, algorithm behavior | [`src/Main/Lab07.java`](src/Main/Lab07.java) |
| Lab 08 — ArrayList-backed stack | `ArrayList` and stack operations | [`src/Main/Lab08.java`](src/Main/Lab08.java), [`StackList.java`](src/Main/StackList.java) |
| 3D Array Linear Search | Multidimensional arrays and linear search | [`LinearSearch3D.java`](src/Main/LinearSearch3D.java) |
| Binary Search and Quick Sort | Search and sorting algorithms | [`BinarySearch-QuickSort/`](BinarySearch-QuickSort/) |
| Binary Search Tree Traversal | Binary search trees and traversal orders | [`TreeTraversal/`](TreeTraversal/) |
| Assignment 1 — Java Addition | Java HTTP server, web frontend, client-server communication | [`Assignment1-Java-Addition/`](Assignment1-Java-Addition/) |
| Assignment 2 — Python Addition | Python HTTP server, web frontend, tests | [`Assignment2-Python-Addition/`](Assignment2-Python-Addition/) |
| Google Sheets JWT Authentication | RS256 JWT, OAuth 2.0, Google Sheets API | [`GoogleSheets-JWT-Python/`](GoogleSheets-JWT-Python/) |
| Matrix Calculator — Java Swing | Object-oriented matrix operations, desktop GUI, tests | [`MatrixCalculator-Java-Swing/`](MatrixCalculator-Java-Swing/) |
| Matrix Calculator — Web | Interactive browser-based matrix calculator | [Separate GitHub repository](https://github.com/Telico760/MatrixCalculator-Web) |
| Flask Addition Microservice | Python Flask, REST API, HTTP GET/POST, JSON, automated tests | [`Flask-Addition-Microservice/`](Flask-Addition-Microservice/) |
| Lab 09 — Recursion | Recursive array sum, maximum, overloaded helper methods | [`src/Main/Lab09.java`](src/Main/Lab09.java) |

> This is an archive of completed work, not a claim that every assignment in the course syllabus is represented here. Project details and setup requirements may differ between folders.

## Getting started

**For the Java labs:** Open the repository as a Java project in Eclipse or another Java-compatible IDE. The older labs are organized under `src/Main/`; other Java projects have their own `src/` directories. Run the appropriate class with its `main` method. Java version requirements can vary by project.

**For standalone projects:** Open the linked project folder and follow its own `README.md` and build or run scripts. In particular:

- [Java Addition](Assignment1-Java-Addition/README.md) includes its Java server and browser frontend.
- [Python Addition](Assignment2-Python-Addition/README.md) includes a Python server, browser frontend, and test script.
- [Google Sheets JWT Authentication](GoogleSheets-JWT-Python/README.md) explains Google Cloud setup, credentials, dependencies, and execution on Windows, macOS, and Linux.
- [Matrix Calculator — Java Swing](MatrixCalculator-Java-Swing/README.md) includes platform-specific build scripts.

## Technologies practiced

- **Java:** classes, objects, interfaces, packages, collections, algorithms, data structures, Swing, and HTTP services
- **Python:** application logic, testing, web services, and Google API authentication
- **Web:** HTML, CSS, JavaScript, HTTP GET/POST, and JSON
- **Developer tools:** Eclipse, Git, GitHub, terminal workflows, and shell scripts

## Security and reuse

This repository contains educational examples. **Do not commit API keys, Google service-account JSON files, private tokens, passwords, virtual environments, or local logs.** Some projects need credentials or external services that users must configure themselves. Follow each project's README before running it.

## Related repository

- [MatrixCalculator-Web](https://github.com/Telico760/MatrixCalculator-Web) — separate HTML/CSS/JavaScript matrix calculator project.
