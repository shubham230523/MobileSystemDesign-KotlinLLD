# Mobile System Design & Kotlin Low-Level Design (LLD)

Welcome to the **Mobile System Design & Kotlin LLD** repository. This project is a comprehensive resource for mobile engineers (Android/iOS) preparing for system design and low-level design interviews. It combines high-level architectural guides with practical Kotlin-based LLD implementations.

---

## 🚀 Project Overview

This repository is divided into two main categories:
1.  **Mobile System Design Guides:** Deep dives into designing scalable, reliable, and performant mobile applications (YouTube, WhatsApp, Instagram, etc.).
2.  **Low-Level Design (LLD) in Kotlin:** Practical implementations of common LLD interview problems using SOLID principles and Design Patterns.

---

## 🏗️ Mobile System Design Guides

These guides follow a professional interview structure, including capacity estimation, high-level architecture, mobile specifics (caching, offline-first), and senior-level trade-offs.

| Topic | Guide Link |
| :--- | :--- |
| **Video Streaming** | [YouTube/Netflix Guide](VIDEO_STREAMING_APP_DESIGN_GUIDE.md) |
| **Real-Time Messaging** | [WhatsApp/Telegram Guide](REAL_TIME_MESSAGING_APP_DESIGN_GUIDE.md) |
| **News Feed** | [Instagram/Facebook Guide](NEWS_FEED_APP_DESIGN_GUIDE.md) |
| **Location Tracking** | [Uber/Delivery Guide](LOCATION_TRACKING_SYSTEM_DESIGN_GUIDE.md) |
| **Networking Library** | [Retrofit/OkHttp Style Guide](NETWORKING_LIBRARY_DESIGN_GUIDE.md) |
| **Offline-First Arch** | [Local-First Design Principles](OFFLINE_FIRST_ARCHITECTURE_GUIDE.md) |

---

## 💻 Kotlin Low-Level Design (LLD)

Practical Kotlin implementations focusing on Object-Oriented Design (OOD) and Clean Architecture.

### 🏢 Management Systems
*   [Hotel Management System](./HotelManagementSystem/)
*   [Library Management System](./LibraryManagementSystem/)
*   [Parking Lot System](./ParkingLotSystem/)
*   [Airline Management System](./AirlineManagementSystem/)

### 🛒 Services & Platforms
*   [Food Delivery Service](./FoodDeliveryService/) (Swiggy/Zomato)
*   [Online Shopping Service](./OnlineShoppingService/) (Amazon/Flipkart)
*   [Ticket Booking System](./TicketBookingSystemLLD/) (BookMyShow)
*   [Music Streaming Service](./MusicStreamingService/) (Spotify)

### 🎮 Games & Logic
*   [Chess Game](./ChessGame/)
*   [CricInfo Style App](./CricInfo/)
*   [Online Auction System](./OnlineAuctionSystem/)

### 🛠️ Infrastructure & Patterns
*   [Pub-Sub System](./PubSubSystem/)
*   [Logger Framework](./LoggerFramework/)
*   [File System Design](./FileSystem/)
*   [Digital Wallet Service](./DigitalWalletService/)
*   [ATM Machine](./ATM/)

---

## 📚 General Resources
*   [Android System Design Roadmap (PDF)](Android_System_Design_Roadmap.pdf)
*   [Master System Design Prompt](./.gemini/prompts/MOBILE_SYSTEM_DESIGN.md)

---

## 🛠️ Tech Stack & Principles
*   **Language:** Kotlin
*   **Architectures:** MVVM, Clean Architecture, Repository Pattern, MVI.
*   **Principles:** SOLID, DRY, KISS, YAGNI.
*   **Design Patterns:** Factory, Singleton, Strategy, Observer, Decorator, Adapter, etc.

---

## ✍️ How to Use This Repo
1.  **System Design:** Start with the `PROBLEM STATEMENT` in any guide and try to sketch the architecture on a whiteboard before reading the `HIGH-LEVEL ARCHITECTURE` section.
2.  **LLD:** Open the folders to explore the class diagrams and Kotlin implementations. Focus on how interfaces and abstract classes are used to ensure extensibility.

---

*Happy Coding & Designing!* 🚀
