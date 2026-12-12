# Jenkins Pipeline Architecture

The Windows Jenkins pipeline performs:

1. Checkout.
2. Environment credential-file loading.
3. Maven clean verify.
4. Aggregate JaCoCo coverage gate.
5. JAR packaging.
6. Optional Podman build.
7. Optional registry push.
8. Optional development deployment.

Container, push and deployment parameters default to false.
