# Dockerfile Standard

Each application has a Maven multi-stage Dockerfile using Java 17 and a non-root runtime user. The build context is the backend root and the Dockerfile is selected for that module. These files are deployment preparation; no image build was executed.
