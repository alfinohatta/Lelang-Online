# Lelang Online - School Auction System

[![Android Version](https://img.shields.io/badge/Android-7.0%2B-green.svg?style=flat&logo=android)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-blue.svg?style=flat&logo=kotlin)](https://kotlinlang.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

**Lelang Online** is a digital auction platform designed for school vocational competency tests (UKK). It facilitates an institutional-controlled auction environment where staff manage items and the public participates through competitive bidding.

---

## 📋 Table of Contents
- [Project Overview](#-project-overview)
- [Project Category](#-project-category)
- [Key Objectives](#-key-objectives)
- [Technology Stack](#-technology-stack)
- [Project Structure](#-project-structure)
- [System Architecture](#-architecture)
- [Getting Started](#-getting-started)
- [Configuration](#-configuration)
- [Features](#-features)

---

## 🌟 Project Overview
This application moves traditional manual auctions into a streamlined mobile experience. Unlike consumer-to-consumer marketplaces, this system focuses on **Institution-to-Public** transactions. Administrative staff curate the catalog and control the auction lifecycle (Opening/Closing), while users engage in real-time price discovery through bidding.

## 🎯 Project Category
**Education / Government / Public Sector Management System**
*Built specifically for the SMK Vocational Competency Exam (UKK) requirements.*

## 🚀 Key Objectives
1. **Digital Transformation**: Automate the manual bidding process.
2. **Transparency**: Provide a clear history of all bids and auction winners.
3. **Analytics**: Offer administrative staff multi-dimensional insights into staff productivity and item valuation.
4. **User Engagement**: Implement features like bid simulations and activity logs to educate and retain users.

---

## 🛠 Technology Stack

| Category | Tools & Frameworks |
| :--- | :--- |
| **Language** | ![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white) |
| **Architectural Pattern** | **MVVM** (Model-View-ViewModel) |
| **UI Components** | ![Material Design](https://img.shields.io/badge/Material--Design-757575?style=for-the-badge&logo=material-design&logoColor=white) ![ViewBinding](https://img.shields.io/badge/ViewBinding-Android-green?style=for-the-badge) |
| **Networking** | **Retrofit 2** & **OkHttp 3** |
| **Dependency Injection** | **Manual Factory Injection** |
| **Visualization** | **MPAndroidChart** (Pie, Radar, Bar, Line, Bubble) |
| **Lifecycle** | **ViewModel** & **LiveData** |

---

## 📂 Project Structure

```text
lelangonline/
├── app/
│   ├── src/main/java/com/example/lelangonline/
│   │   ├── data/
│   │   │   ├── api/          # Retrofit interfaces & API Client
│   │   │   ├── model/        # GSON POJO classes
│   │   │   └── repository/   # Single source of truth for data
│   │   ├── ui/
│   │   │   ├── activity/     # UI Controllers
│   │   │   ├── adapter/      # RecyclerView Adapters
│   │   │   └── viewmodel/    # Logic & State management
│   │   └── util/             # Helpers (Session, Formatters)
│   └── src/main/res/         # XML Layouts, Menus, Drawables
└── blueprint.md              # Technical requirements & DB Schema
```

---

## 🏗 Architecture

The system follows a clean **MVVM Architecture** combined with a **Repository Pattern** to ensure separation of concerns and maintainability.

### Data Flow Diagram (Mermaid)

```mermaid
graph TD
    subgraph "View Layer (Activity/Fragment)"
        UI[User Interface]
    end

    subgraph "Domain Layer (ViewModel)"
        VM[ViewModel]
    end

    subgraph "Data Layer"
        Repo[Repository]
        Remote[Retrofit API Service]
        DB[(MySQL Database)]
    end

    UI -->|User Input| VM
    VM -->|Observe State| UI
    VM -->|Request Data| Repo
    Repo -->|Fetch| Remote
    Remote -->|REST API| PHP[PHP Backend]
    PHP -->|Query| DB
    DB -->|Result| PHP
    PHP -->|JSON| Remote
    Remote -->|Response| Repo
    Repo -->|LiveData| VM
```

### Component Interaction
1. **Activity**: Solely responsible for rendering the UI and handling user interactions. It observes LiveData from the ViewModel.
2. **ViewModel**: Contains business logic and prepares data for the View. It survives configuration changes (like rotation).
3. **Repository**: Decides whether to fetch data from a remote API or local cache (future-proofing).
4. **Retrofit**: Handles network abstraction, converting JSON responses into clean Kotlin objects.

---

## 🏁 Getting Started

### Prerequisites
*   **Android Studio** Ladybug or newer.
*   **JDK 11** or **JDK 17**.
*   **Backend**: Ensure you have the PHP API and MySQL database running (refer to `blueprint.md` for schema).

### Installation & Development
1.  **Clone the project**:
    ```bash
    git clone https://github.com/your-username/lelangonline.git
    ```
2.  **Open in Android Studio**: File > Open -> Select `lelangonline` folder.
3.  **Gradle Sync**: Wait for the project to sync. This will download dependencies like `MPAndroidChart` and `Retrofit`.
4.  **Backend Connectivity**: Update the `BASE_URL` in `ApiClient.kt` to point to your development server IP (e.g., `http://192.168.1.10/lelang_api/`).

---

## ⚙️ Configuration

### Networking
Ensure your mobile device and server are on the same network. 
*   **File**: `app/src/main/java/com/example/lelangonline/data/api/ApiClient.kt`
*   **Action**: Update `BASE_URL`.

### Database Triggers
The system relies on a MySQL trigger `lonceng_tawar` to automatically update the current price in `tb_lelang` when a new entry is inserted into `history_lelang`. Ensure this is imported from the SQL dump provided in `blueprint.md`.

---

## 🎨 Features

### 👥 For Masyarakat (Bidders)
*   **Real-time Browsing**: View all active auctions.
*   **Smart Bidding**: Fast bidding system with price validation.
*   **Win Tracking**: Dedicated dashboard for items won.
*   **Simulation Mode**: Educational sandbox to practice bidding strategies.

### 👮 For Petugas (Staff)
*   **Inventory Management**: Full CRUD for items (`tb_barang`).
*   **Lifecycle Control**: Open or Close auctions manually.
*   **Global Activity Logs**: Monitor all platform bidding activity.

### 🛡 For Administrator
*   **Advanced Analytics**: Multi-chart dashboard displaying staff workload and revenue trends.
*   **Comprehensive Reporting**: High-level data views for auditing and exports.
*   **Staff Management**: Register and manage petugas accounts.

---

## 📝 License
Distributed under the MIT License. See `LICENSE` for more information.

---
*Developed with ❤️ for the Vocational High School (SMK) Community.*
