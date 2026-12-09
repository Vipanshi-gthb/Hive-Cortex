# Hive-Cortex (Project Intelligence Platform)

An AI-augmented project management platform that goes beyond task tracking — it *understands* project data well enough to explain project health, surface risks with evidence, answer questions grounded in project documents, simulate what-if schedule impacts, and turn meeting notes into reviewable project updates.

> **Status:** Solo full-stack + applied-AI project. Core PM workflows, all AI intelligence pipelines, RAG, what-if simulation, retrospectives, security hardening, and production configuration are implemented and verified. See [Implemented vs Planned](#implemented-vs-planned) below for details.

---

## Table of Contents

- [Overview](#overview)
- [Problem Statement](#problem-statement)
- [Motivation](#motivation)
- [Key Features](#key-features)
- [AI Capabilities](#ai-capabilities)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Major Workflows](#major-workflows)
- [AI Pipelines](#ai-pipelines)
- [RAG Explanation](#rag-explanation)
- [Installation](#installation)
- [Environment Variables](#environment-variables)
- [Backend Setup](#backend-setup)
- [Frontend Setup](#frontend-setup)
- [Database Setup](#database-setup)
- [Running Locally](#running-locally)
- [API Overview](#api-overview)
- [Testing](#testing)
- [Deployment](#deployment)
- [Project Structure](#project-structure)
- [Implemented vs Planned](#implemented-vs-planned)
- [Limitations](#limitations)
- [Learning Outcomes](#learning-outcomes)
- [Author](#author)

---

## Overview

Project Intelligence Platform is a full-stack project management tool (think: a focused, single-team Jira/Linear alternative) with three AI pipelines layered on top of a conventional, deterministic project-management core:

1. **AI Project Builder** — turn a plain-language project idea into a reviewable, editable epic/task/milestone plan.
2. **Project Intelligence Engine** — deterministic health scoring, risk detection, workload analysis, and root-cause investigation, explained in natural language by AI.
3. **Project Brain** — a retrieval-augmented (RAG) assistant that answers questions from your project's own documents, with source citations.

The core philosophy: **Plan → Understand → Monitor → Predict → Act → Learn.**

## Problem Statement

Most student and small-team project management tools are glorified to-do lists: they store status but don't help anyone understand *why* a project is behind, *what* is actually at risk, or *what happened* in a meeting three weeks ago. This project explores what a genuinely intelligence-augmented PM tool looks like — one where AI interprets and explains real project data instead of just answering chat questions in a sidebar.

## Motivation

Built as a personal, non-coursework project to learn how a real full-stack application is architected end-to-end — React/Tailwind on the frontend, Java/Spring Boot/PostgreSQL on the backend — and, specifically, how AI can be integrated *meaningfully* into a product's core workflows rather than bolted on as an isolated chatbot feature.

## Key Features

- Project / epic / task / sprint / milestone management with a Kanban workflow, filtering, search, and task comments
- Task dependency modeling (`BLOCKS` / `RELATES_TO`) with circular-dependency prevention
- Interactive dependency graph visualization (`@xyflow/react`) and **Critical Path** calculation
- Role-based access control (`PROJECT_MANAGER`, `DEVELOPER`, `STAKEHOLDER`) with JWT authentication
- Deterministic **Health Score**, **Workload Analysis**, **Scope Creep Detection**, **Root-Cause Investigation**, and **Risk Radar** visualization
- **AI Project Builder** from plain-language ideas with human review and approval before persistence
- **Project Brain (RAG)**: PDF/TXT/MD upload, text extraction, chunking, `pgvector` HNSW embeddings, and source-cited Q&A
- **Meeting Analysis**: transcript extraction into structured proposed task/dependency changes with per-change `REQUIRES_NEW` approval/discard workflow
- **What-If Simulation**: deterministic dependency-graph delay/unavailability propagation with critical-path deltas and AI narration
- **Retrospective Reports**: aggregated sprint/project metrics with persisted AI-generated retrospective summaries
- Standardized loading, empty, and error states, responsive mobile navbar, and keyboard focus accessibility

## AI Capabilities

| Capability | What it does | What AI does vs. what the backend does |
|---|---|---|
| AI Project Builder | Idea → epics/tasks/milestones/dependencies | AI drafts the structure; backend persists only after human approval |
| Health Score & Risk | Numeric project health, risk categories | Backend computes all numbers deterministically; AI explains and recommends |
| Root Cause Investigation | "Why is milestone X delayed?" | Backend traces the dependency/blocker chain; AI narrates the evidence |
| Project Brain (RAG) | Document Q&A with citations | Backend retrieves relevant chunks; AI answers only from retrieved context |
| Meeting Analysis | Transcript → proposed changes | AI extracts structured changes; backend applies only after approval |
| What-If Simulation | Impact of hypothetical changes | Backend propagates the impact through the dependency graph; AI narrates the result |
| Retrospective | End-of-sprint report | Backend aggregates real data; AI drafts the written report from that evidence |

## Architecture

See [`ARCHITECTURE.md`](./ARCHITECTURE.md) for the full technical architecture, entity-relationship diagrams, database schema, API structure, and AI pipeline diagrams.

High-level shape:

```
React + Tailwind  →  REST API  →  Spring Boot (Auth / Core PM / Intelligence / AI Orchestration)  →  PostgreSQL + pgvector
                                                                    ↓
                                                              Gemini API
```

## Tech Stack

**Frontend:** React, Vite, Tailwind CSS, React Router, Recharts, React Flow (`@xyflow/react`), Lucide React
**Backend:** Java 21+, Spring Boot 4.1, Spring Security, JWT (`jjwt`), Spring Data JPA, Hibernate, Flyway (`V1`–`V11`), Apache PDFBox 3
**Database:** PostgreSQL 16 + `pgvector` (HNSW cosine index)
**AI:** Google Gemini API (`gemini-embedding-001` 768-dim embeddings + structured JSON generation), custom RAG pipeline
**Tooling:** Git/GitHub, Docker (`pgvector/pgvector:pg16`), Maven Wrapper
**Deployment Target:** Vercel (frontend), Render/Railway (backend, `prod` Spring profile), hosted PostgreSQL with `pgvector`

## Major Workflows

1. **Plan a project:** describe it in plain language → review AI-generated epics/tasks/milestones → edit as needed → approve to create the real project.
2. **Run a project:** manage tasks on a Kanban board, track dependencies, monitor sprints and milestones.
3. **Understand a project:** check the dashboard for health score, risks, and workload; drill into "why" questions via root-cause investigation.
4. **Ask project questions:** upload documents and ask the Project Brain assistant, with every answer traceable to a source.
5. **Process a meeting:** paste notes/transcript → review AI-extracted decisions and changes → apply or discard.
6. **Reflect:** generate a retrospective report at the end of a sprint or project.

## AI Pipelines

Full pipeline diagrams are in `ARCHITECTURE.md`. Summary:

- **AI Project Builder:** idea → requirement extraction → gap detection → features → epics → tasks → dependency/milestone/timeline suggestions → human review → persist.
- **Project Intelligence:** project data → deterministic metrics/evidence → AI explanation/classification/recommendation.
- **Project Brain (RAG):** documents → chunking → embeddings → pgvector storage → retrieval → grounded, cited answers.
- **Meeting Analysis:** transcript → structured extraction → human review → apply to real entities.
- **What-If Simulation:** hypothetical input → deterministic dependency-graph propagation → AI narration.
- **Retrospective:** aggregated sprint/project data → AI-generated structured report.

## RAG Explanation

The Project Brain feature uses Retrieval-Augmented Generation: uploaded documents are split into chunks, each chunk is embedded into a vector using the Gemini embeddings API, and vectors are stored in PostgreSQL via the `pgvector` extension. When a user asks a question, the question is embedded, the most similar document chunks are retrieved via vector similarity search, and those chunks — not the model's general knowledge — are given to Gemini as context to generate an answer with source citations. If no sufficiently relevant chunks are found, the system says so rather than guessing, to reduce hallucination.

## Installation

### Prerequisites
- Node.js (LTS)
- Java 21+ and Maven (or the included `./backend/mvnw` wrapper)
- PostgreSQL with the `pgvector` extension (or Docker: `pgvector/pgvector:pg16`)
- A Gemini API key

### Clone

```bash
git clone https://github.com/Vipanshi-gthb/Hive-Cortex.git
cd Hive-Cortex
```

## Environment Variables

Copy [`.env.example`](./.env.example) to `.env` in the repository root (already gitignored):

```env
DATABASE_URL=jdbc:postgresql://localhost:5432/hivecortex
DATABASE_USERNAME=your_db_username
DATABASE_PASSWORD=your_db_password
JWT_SECRET=replace_with_a_strong_random_secret_at_least_32_characters_long
JWT_EXPIRATION_MS=86400000
CORS_ALLOWED_ORIGIN=http://localhost:5173
GEMINI_API_KEY=your_gemini_api_key_here
PORT=8080
DOCUMENT_STORAGE_DIR=./uploads/documents
DOCUMENT_MAX_SIZE_BYTES=10485760
```

Frontend (`frontend/.env`, or `frontend/.env.production.example` for production):

```env
VITE_API_BASE_URL=http://localhost:8080
```

> Never commit `.env` or `.env.production` files.

## Backend Setup

```bash
cd backend
./mvnw test
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-Duser.timezone=Asia/Kolkata"
```

*(Note: PostgreSQL 16 rejects legacy `Asia/Calcutta` timezone names, so passing `-Duser.timezone=Asia/Kolkata` or `UTC` ensures a clean JDBC handshake on Windows.)*

## Frontend Setup

```bash
cd frontend
npm install
npm run dev
```

## Database Setup

1. Start PostgreSQL with `pgvector` (e.g., via Docker):
   ```bash
   docker run -d --name hivecortex-db -e POSTGRES_DB=hivecortex -e POSTGRES_USER=<db_user> -e POSTGRES_PASSWORD=<db_password> -p 5432:5432 pgvector/pgvector:pg16
   ```
2. Flyway runs migrations `V1` through `V11` automatically on backend startup (including `CREATE EXTENSION IF NOT EXISTS vector;` and the `vector(768)` HNSW index in `V9`).

## Running Locally

1. Start PostgreSQL (`hivecortex-db` on port `5432`).
2. Load `.env` and start the backend on port `8080`.
3. Start the frontend (`npm run dev`) on port `5173`.
4. Visit `http://localhost:5173`, register an account, and create a project.

## API Overview

All endpoints are under `/api/v1`:
- **Auth & Health:** `/api/v1/health`, `/api/v1/auth/register`, `/api/v1/auth/login`, `/api/v1/auth/me`
- **Core PM:** `/api/v1/projects`, `/api/v1/projects/{id}/members`, `/api/v1/projects/{id}/epics|sprints|milestones|tasks`, `/api/v1/tasks/{id}/comments`, `/api/v1/tasks/{id}/dependencies`, `/api/v1/projects/{id}/dependency-graph`
- **Intelligence:** `/api/v1/projects/{id}/dashboard|health-score|workload|risks|root-cause|scope-creep`
- **AI Pipelines:** `/api/v1/projects/{id}/ai/plan`, `/api/v1/projects/{id}/documents`, `/api/v1/projects/{id}/brain/query`, `/api/v1/projects/{id}/meetings`, `/api/v1/projects/{id}/simulate`, `/api/v1/projects/{id}/retrospective`

## Testing

- **Backend:** `./mvnw test` — **109** unit & integration tests (covering auth/RBAC matrix, cycle detection, critical path, health score, workload, PDF/text chunking, RAG citations, meeting `REQUIRES_NEW` change application, what-if simulation, retrospectives, and multi-role E2E journey).
- **Frontend:** `npm run lint` (`oxlint`) and `npm run build` (`vite build`).

## Deployment

Production configuration is ready via [`backend/src/main/resources/application-prod.yml`](./backend/src/main/resources/application-prod.yml) and [`frontend/.env.production.example`](./frontend/.env.production.example):
- **Frontend:** Vercel (`VITE_API_BASE_URL` pointing to the deployed backend).
- **Backend:** Render/Railway with `SPRING_PROFILES_ACTIVE=prod` and environment variables (`DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGIN`, `GEMINI_API_KEY`).
- **Database:** Hosted PostgreSQL with `pgvector` enabled.

See [`ARCHITECTURE.md`](./ARCHITECTURE.md) §12 for the full deployment architecture.

## Project Structure

```
Hive-Cortex/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/hivecortex/{ai,config,controller,dto,entity,exception,repository,service}
│       └── main/resources/{application.yml,application-prod.yml,db/migration/V1..V11}
├── frontend/
│   ├── .env.production.example
│   └── src/{api,components,context,pages}
├── .env.example
├── ARCHITECTURE.md
├── ROADMAP.md
└── README.md
```

## Implemented vs Planned

- **Implemented:**
  - Core PM entities, Kanban board, filtering/search, comments, RBAC (`PROJECT_MANAGER`, `DEVELOPER`, `STAKEHOLDER`), JWT security
  - Dependency modeling, cycle detection, interactive React Flow dependency graph, and Critical Path calculation
  - Deterministic Health Score, Workload Analysis, Scope Creep Detection, Root-Cause Investigation, and Risk Radar UI
  - AI Project Builder (plain-language idea → reviewable/editable draft → approval)
  - Project Brain RAG (PDFBox + UTF-8 extraction, boundary-aware chunking, `gemini-embedding-001` 768-dim `pgvector` HNSW search, cited Q&A)
  - Meeting Transcript Analysis & Change Review (`REQUIRES_NEW` per-change isolation)
  - What-If Simulation (deterministic graph propagation + AI narration)
  - Retrospective Reports (aggregated sprint/project metrics + persisted history)
  - Responsive/accessible UI pass, 109-test backend suite, security hardening, and `prod` Spring profile
- **Planned (Remaining):**
  - Production cloud deployment (Vercel + Render/Railway + hosted PostgreSQL)
  - Demo data, screenshots, and walkthrough polish

## Limitations

- Single-team scope — not designed for multi-tenant/organization-level usage.
- AI-generated content depends on Gemini API availability and quota; the deterministic core continues to function if the AI layer is unavailable.
- Vector search is tuned for small-to-moderate document collections, not enterprise-scale document repositories.
- Built and tested by a single developer; test coverage prioritizes core and authorization flows over exhaustive edge cases.

## Learning Outcomes

Through this project: full-stack architecture with a clean separation of frontend/backend/AI/database concerns; JWT-based authentication and role-based authorization; relational schema design including graph-shaped data (dependencies); retrieval-augmented generation with vector databases; designing AI features around deterministic-core/AI-explains and human-approval patterns rather than letting an LLM freely mutate data; and managing a multi-week solo project using AI-assisted ("vibe") coding responsibly and incrementally.

## Author

**Vipanshi**  
Computer Science Engineering Student | AI/ML Enthusiast | Developer
- **GitHub:** [Vipanshi-gthb](https://github.com/Vipanshi-gthb)
- **LinkedIn:** [Vipanshi Chaturvedi](https://www.linkedin.com/in/vipanshi-chaturvedi-b068593b9/)
- **Email:** [vipanshi24@gmail.com](mailto:vipanshi24@gmail.com)com/in/vipanshi-chaturvedi-b068593b9/
