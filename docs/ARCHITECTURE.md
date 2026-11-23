# GuessQuest — Architecture & Design Document

## Project Details
- **Project Name:** GuessQuest (Multiplayer Number & Word Game)
- **Course:** College Java Project (Section C), Individual
- **Student Roll No:** 294
- **Review Dates:** 18–19 Nov 2026
- **Language:** Pure Java 21 (LTS) — No external frameworks or 3rd-party libraries.
- **Architectural Style:** Client-Server, Server-Authoritative with Swing/AWT Graphical User Interface.

## Color Palette & Theme Tokens
- **Background Primary:** `#0F2A3D` (Deep Teal)
- **Background Card / Surface:** `#173B54` (Elevated Teal)
- **Input Background:** `#0B1E2C` (Sunken Midnight Teal)
- **Primary Accent / Interactive Glow:** `#B6F23C` (Neon Lime)
- **Accent Hover:** `#C8F764` (Lighter Neon Lime)
- **Text Primary:** `#F5FAFF` (Crisp Pure White)
- **Text Muted:** `#8EAFCE` (Slate Blue-Gray)
- **Validation Error:** `#FF6B6B` (Coral Red)

## Network Specification (Roadmap)
- **Protocol:** TCP Sockets with Java Object Serialization (`java.io.Serializable`)
- **Default Port:** `5294` (Incorporates Roll No 294)
- **Game Modes:**
  1. *Guess the Number* (Dynamic range, clue feedback: Higher / Lower / Hot / Cold)
  2. *Guess the Word* (Hidden blanks, length clues, letter reveal hints)
