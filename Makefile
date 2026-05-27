COMPOSE_TEST = docker compose -p loho-trpg-console-test -f docker-compose.test.yml

.PHONY: test-up test-down test-reset test-logs test-ps talent-dry-run

test-up:
	$(COMPOSE_TEST) down --remove-orphans
	$(COMPOSE_TEST) up -d --build --wait
	@echo "Loho TRPG Console test stack is ready."
	@echo "Web through test Nginx: http://localhost:18088"
	@echo "Backend direct:         http://localhost:18080"
	@echo "Frontend direct:        http://localhost:15173"
	@echo "PostgreSQL test port:   localhost:15432"

test-down:
	$(COMPOSE_TEST) down --remove-orphans

test-reset:
	$(COMPOSE_TEST) down --volumes --remove-orphans

test-logs:
	$(COMPOSE_TEST) logs -f

test-ps:
	$(COMPOSE_TEST) ps

talent-dry-run:
	gradle -p backend talentCsvDryRun
