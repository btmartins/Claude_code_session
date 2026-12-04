# ops-dashboard

- Spring Boot 3.2 (Java 17) REST API under `/api` (Spring JDBC + Flyway, no JPA) and a vanilla JS dashboard in `src/main/resources/static/` (no build step, charts are inline SVG).
- Run: `docker compose up -d db && ./mvnw spring-boot:run`; without Docker: `SPRING_PROFILES_ACTIVE=demo ./mvnw spring-boot:run` (in-memory H2). App on http://localhost:8080.
- Test: `./mvnw test` (JUnit 5, H2, MockMvc) and `npm test` (Jest + jsdom). Both must stay green.
- "Today" is pinned to 2026-09-21 in `ClockConfig.java`; default ranges are the last 30 days ending today.
- Frontend code lives in `initApp(document, fetchImpl)` in `app.js` so it runs in the browser and in Jest.
- Every element id in `index.html` must be registered in `REGISTERED_IDS` in `src/test/javascript/setup/loadApp.js`.
- Colours live in CSS variables in `style.css`; never hardcode colours in JavaScript.
- Tickets are in `docs/tickets/`; where a ticket and a chat disagree, the ticket file wins.
- No new npm or Maven dependencies without asking.
- pom.xml dependencies are frozen. Any change needs a CHG ticket.
