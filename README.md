# Covoiturage Web — Client Servlet/JSP

> Client web (Servlet + JSP) du projet SOA de covoiturage : il appelle le serveur gRPC du projet `covoiturage-grpc` (port 50051).

## Technologies

- Java 8
- Servlet + JSP
- gRPC client + Protocol Buffers
- Maven
- GlassFish 5.0.1
- NetBeans

## Installation

1. Démarrer WAMP (MySQL) et le serveur `CovoiturageServer` du projet `covoiturage-grpc`.
2. Ouvrir ce projet dans NetBeans → *Clean and Build* (internet requis).

## Lancement

Run sur GlassFish 5.0.1 (JDK 8), puis ouvrir : <http://localhost:8088/covoiturage-web/app>

## Auteur

**Omar Kochtane** — ISET Kélibia
