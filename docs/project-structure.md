# Project Structure

The repository is a monorepo.

```text
loho-trpg-console/
  backend/                 Spring Boot API
  frontend/                React TypeScript web app
  infra/
    nginx/                 Development reverse proxy config
  docs/                    Design and architecture notes
  docker-compose.yml       Local full-stack development stack
  docker-compose.prod.example.yml
```

## Backend Package Direction

Backend code is organized by domain.

```text
com.loho.trpgconsole
  auth
  member
  item
  talent
  character
  gmcurrency
  inventory
  trade
  auction
  session
  notification
  request
  common
```

Each domain can own its controller, application service, entity, repository,
DTOs, and tests.
