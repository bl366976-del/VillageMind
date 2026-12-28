# C72 runtime bootstrap (Linux x86_64; 28 Dec 2026 UTC)
The development computer restarted without earlier temporary dependencies. This directory reconstructed the exact official runtime used by C71:
- Minecraft Java 26.4.1 client SHA1 c51ee711a01fe08367403248f57ab6be85b372ac; server SHA1 20079a472e74225dc17f924ae69eb7710b372f58; release metadata SHA1 2e78ccd27d8b41f8450ba452a9d47689ee544578.
- Temurin25.0.5.1+2, SHA256 760f91b22c3efc9bd1b64ff950598231be82928cc807e30691a0e7a2995a62c0.
- Fabric Loader 0.20.1 and Fabric API 0.169.5+26.4.1, GameTest 4.0.55+24b2efa96b and Client GameTest 6.0.26+fae1020b6b; official Maven SHA1 checks documented in SHA1-FABRIC.txt.
- Every selected client library verified against Mojang JSON. All 42 server nested JARs verified against SHA256 listed inside the official server bundle. Integrity success recorded in setup.log, downloads.json; runtime archives are NOT packaged for redistribution.
- Recreate from clean directory with bootstrap.sh, setup.py, SHA1-FABRIC.txt and pinned adoptium.json. Additional captured metadata files retained as provenance. bootstrap.sh syntax checked; initial setup.py executed successfully and verification repeated.
- Shared classpath: client.jar:libs/*:api-jars/*:loader.jar:<project candidate JAR>.
- Native run: ./run-server.sh <candidate.jar> <new-run-directory> <qa.jar> [...]; logs, exact input hashes, report.xml, exit.
- Shared flock slots: ./run-slot.sh server|client command ...; max 3 and 1 respectively. Never edit a shell script while an active execution is reading it.
- Initial diagnostic native C71 smoke XML had 20 green cases, but the wrapper was altered live (flock introduction), corrupting shell continuation offset/exit 127. This was NOT an approved clean native run. Root performs separate regression against immutable runner.
