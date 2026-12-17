# Gitea -> Jenkins webhook setup

1. In Jenkins, install/enable the **Gitea** plugin. For organization/repository discovery and multibranch jobs, also install **Pipeline: Multibranch**.
2. In **Manage Jenkins -> System**, configure the Gitea server URL. Set the Jenkins root URL under **Manage Jenkins -> System** / Jenkins Location; it must be reachable from Gitea.
3. Create/open the BaselTrack Pipeline job. Enable the Gitea push trigger provided by the installed Gitea plugin/job type. For multibranch, configure the Gitea organization/repository source and webhook management.
4. In Gitea, open the BaselTrack repository -> **Settings -> Webhooks -> Add Webhook -> Gitea**.
5. Target URL: `https://YOUR_JENKINS_HOST/gitea-webhook/post`
6. POST Content Type: `application/json`.
7. Select **Push Events** (not every event unless you need them).
8. Set a webhook secret if supported by your Jenkins/plugin setup and configure matching verification. Do not paste the secret into the repository or Jenkinsfile.
9. Save, then use Gitea's **Test Delivery**. Check delivery status and Jenkins build history.
10. Push a harmless documentation commit to the intended branch and confirm Jenkins starts from the webhook.

Notes:
- The endpoint path is the Gitea Jenkins plugin endpoint `/gitea-webhook/post`; use the exact Jenkins base URL and HTTPS where possible.
- If Jenkins is only reachable inside a private network, Gitea must still be able to reach it. Use an approved reverse proxy/VPN or a webhook relay; a webhook cannot reach an inaccessible private address by magic.
- Webhook receipt and build triggering are separate: the plugin endpoint receives the event, while the job's Gitea push trigger decides whether to schedule a build.
