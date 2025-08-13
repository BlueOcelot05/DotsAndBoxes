# Group Normal-74

## Dots and Boxes

Welcome to the Dots and Boxes Game Server! This server application provides a complex and completed backend for an engaging and strategic gaming experience with the classic Dots and Boxes game. 
Whether you are a casual player looking to enjoy a friendly match with friends or an enthusiast seeking to explore advanced strategies, our server has you covered.
# Table of Contents

- [Dots and Boxes](#dots-and-boxes)
- [Features](#features)
  - [Multiplayer Excitement](#multiplayer-excitement)
  - [AI Opponent for Solo Play](#ai-opponent-for-solo-play)
  - [Clear Protocol Handling](#clear-protocol-handling)
  - [Getting Started](#getting-started)
    - [Prerequisites](#prerequisites)
    - [Installation](#installation)
  - [Usage](#usage)
      - [Running the Server](#running-the-server)
      - [Connecting Clients](#connecting-clients)
      - [Code Structure](#code-structure)
      - [Authors](#authors-and-acknowledgment)
      - [License](#license)
- [AI Player](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74.git)
    - [Introduction](#introduction)
    - [ComputerPlayer](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/5b82af4700a8e89eaed2fbb1ec35e31a0921eb55/src/ai/ComputerPlayer.java)
    - [ComputerPlayerClient](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/ai/ComputerPlayerClient.java)
    - [EasyStrategy](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/ai/EasyStrategy.java)
    - [HardStrategy](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/ai/HardStrategy.java)
    - [Strategy](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/ai/Strategy.java)
- [Client](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/tree/main/src/client)
  - [ClientConnection]()
  - [ClientListener]()
  - [GameClient]()
  - [GameClientTUI]()
- [Game](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/tree/main/src/game)
  - [AbstractPlayer](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/game/AbstractPlayer.java)
  - [Board](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/game/Board.java)
  - [Box](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/game/Box.java)
  - [Color](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/game/Color.java)
  - [DirectionOfLine](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/game/DirectionOfLine.java)
  - [Dot](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/game/Dot.java)
  - [DotsAndBoxesGame](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/game/DotsAndBoxesGame.java)
  - [DotsAndBoxesMove](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/game/DotsAndBoxesMove.java)
  - [DotsAndBoxesTUI](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/game/DotsAndBoxesTUI.java)
  - [Game](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/game/Game.java)
  - [HumanPlayer](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/game/HumanPlayer.java)
  - [InvalidPlayerColor](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/game/InvalidPlayerColor.java)
  - [Move](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/game/Move.java)
  - [Player](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/game/Player.java)
- [Networking](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/tree/main/src/networking)
  - [Protocol](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/networking/Protocol.java)
  - [SocketConnection](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/networking/SocketConnection.java)
  - [SocketServer](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/blob/main/src/networking/SocketServer.java)
- [Server](https://gitlab.utwente.nl/software-systems/2023-2024/student-projects/normal/normal-74/-/tree/main/src/server)
  - [ClientHandler]()
  - [ClientState]()
  - [GameLobby]()
  - [GameServer]()
  - [ServerConnection]()


## Features
### Multiplayer excitement
Connect with friends or fellow enthusiasts on multiplayer sessions. The server supports simultaneous gameplay between multiple clients, providing a platform for social interactions and strategic showdowns.
### AI Opponent for Solo Play
Challenge yourself by playing against an AI opponent equipped with advanced strategies. Solo players can test their skills and refine their tactics against an intelligent virtual adversary. It does have two types of strategy: Easy Strategy and Hard Strategy.
### Clear Protocol Handling
The server employs a well-defined protocol for seamless communication between the server and clients. This ensures a structured and reliable exchange of information, allowing for efficient gameplay and networking.
## Getting Started
### Prerequisites
To get started with the Dots and Boxes Game Server, ensure that you have the following:
Java Development Kit (JDK): Install JDK (version 8 or higher) on your machine.
Basic Understanding: Familiarize yourself with client-server architecture basics.

## Usage
### Running the server
Navigate to the jars directory.
```
cd jars
```
Run the server
```
java -jar server.jar
```
### Connecting Clients
Navigate to the jars directory.
```
cd jars
```
Run the client
``` 
java -jar client.jar
```
### Running AI
Navigate to the jars directory.
```
cd jars
```
Run the AI client
```
java -jar ai.jar
```
## Code Structure
The Dots and Boxes Game Server's code is organized into several packages, each serving a distinct purpose:

Game Package: Includes classes for the Dots and Boxes game implementation.

AI Package: Contains classes for implementing an AI opponent with advanced strategies.

Server Package: Houses server-related classes for managing client connections and game lobbies.

Networking Package: Provides classes for handling network connections between the server and clients.

## Authors and acknowledgment
Tudor Matei - University of Twente.  
Luca Darius - University of Twente.

## License
Project made for the Module 2 of the Software Systems Module (2023 - 2024).
