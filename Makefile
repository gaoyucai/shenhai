SHELL := /bin/bash
BASE_URL ?= http://localhost:8085

.PHONY: run stop build health api-check upload-test form-test dev-check db-cleanup

build:
	mvn -q -DskipTests clean package

run:
	pkill -f 'spring-boot:run' || true; \
	sleep 1; \
	mvn -q -DskipTests spring-boot:run -Dspring-boot.run.profiles=dev > /tmp/shenhai-app.log 2>&1 & echo $$!; \
	for i in {1..60}; do curl -sS $(BASE_URL)/api/health >/dev/null && break || sleep 1; done; \
	curl -sS $(BASE_URL)/api/health | jq .

stop:
	pkill -f 'spring-boot:run' || true

health:
	curl -sS $(BASE_URL)/api/health | jq .

api-check:
	BASE_URL=$(BASE_URL) bash scripts/api_smoke_test.sh

upload-test:
	BASE_URL=$(BASE_URL) bash scripts/api_upload_test.sh

form-test:
	BASE_URL=$(BASE_URL) bash scripts/api_form_test.sh

dev-check: build run api-check upload-test form-test
	@echo "All dev checks done."

db-cleanup:
	@echo "Dropping unused tables on MySQL (admin_audit_logs, system_settings, translations)..."
	@mysql -uroot -prootpass -e "CREATE DATABASE IF NOT EXISTS halltech DEFAULT CHARSET utf8mb4;" >/dev/null 2>&1 || true
	@mysql -uroot -prootpass halltech < scripts/db_cleanup.sql
	@echo "DB cleanup completed."

db-verify:
	@echo "Verifying tables are dropped..."
	@docker run --rm --network host -e MYSQL_PWD=rootpass mysql:8 bash -lc "mysql -uroot -h127.0.0.1 -Nse 'SELECT table_name FROM information_schema.tables WHERE table_schema=\'halltech\' AND table_name IN (\'admin_audit_logs\',\'system_settings\',\'translations\');'" | tee /tmp/db_verify.out
	@[ ! -s /tmp/db_verify.out ] && echo "OK: tables not found" || (echo "Unexpected tables still present:" && cat /tmp/db_verify.out && exit 1)
