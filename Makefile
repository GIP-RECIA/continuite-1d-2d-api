.PHONY: test test-back test-front mock mock-6e mock-non-6e

test: test-back test-front

test-back:
	./mvnw clean verify

test-front:
	yarn install --immutable
	yarn lint
	yarn build

# Lance l'appli en mode mock (pas de vrai CAS, pas de vrai PrimOT) - par defaut, scenario 6e.
mock: mock-6e

# Scenario "eleve de 6e" (uid reel du LDAP de test, filiere 6EME) - estEnSixieme doit renvoyer true.
mock-6e:
	./mvnw spring-boot:run -Dspring-boot.run.profiles=mock,mock-primot,mock-no-cas,local -Dspring-boot.run.arguments="--app.mock.uid=F1700joj"

# Scenario "eleve pas en 6e" (uid reel du LDAP de test, filiere 3EME) - doit renvoyer 403.
mock-non-6e:
	./mvnw spring-boot:run -Dspring-boot.run.profiles=mock,mock-primot,mock-no-cas,local -Dspring-boot.run.arguments="--app.mock.uid=F1700j9a"
