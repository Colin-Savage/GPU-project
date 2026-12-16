# Deploy the S3 frontend and Docker Compose backend behind CloudFront

This guide describes a split-origin deployment for this repository:

- CloudFront serves the Angular build from a **private S3 bucket**.
- CloudFront sends `/api/*` requests to the EC2 instance running Docker Compose.
- The EC2 Nginx container routes `/api/*` to the Spring Boot container.
- PostgreSQL remains on the Docker network and is not exposed to the internet.

This split matters: uploading Angular files to S3 only updates the static site. It does not configure S3 or CloudFront to forward API requests to the backend.

## Request architecture

```mermaid
flowchart LR
    Browser -->|HTTPS / login, JS, CSS| CF[CloudFront]
    CF -->|Default behavior| S3[Private S3 origin / Angular files]
    Browser -->|HTTPS /api/*| CF
    CF -->|HTTP to EC2 origin port 4200| NGINX[EC2 Docker frontend Nginx]
    NGINX -->|Docker network :8081, strips /api prefix| API[Spring Boot backend]
    API --> DB[(PostgreSQL container)]
```

The repository's Nginx config uses `proxy_pass http://backend:8081/;`; the trailing slash removes the matched `/api/` prefix. For example, `/api/auth/login` is forwarded to Spring as `/auth/login`. See [GPU-ui/nginx.conf](GPU-ui/nginx.conf).

## 1. Prepare the EC2 instance

1. Use a stable origin address. Prefer an Application Load Balancer (ALB) or an Elastic IP with a DNS name. An automatically assigned EC2 public IPv4 address can change after a stop/start and break the CloudFront origin.
2. In the repository root on EC2, configure `.env` with production values. Use a strong unique database password and a random JWT signing secret of at least 32 bytes. Do not commit `.env` or paste secret values into logs or support requests.
3. Start the stack from the repository root:

   ```sh
   docker compose up --build -d
   docker compose ps
   ```

4. Confirm the containers are healthy/running. From the EC2 instance, test the API through the local Nginx port (the compose default host port is 4200):

   ```sh
   curl -i http://127.0.0.1:4200/api/public/status
   ```

   This should return promptly. A `401` on a protected endpoint such as `/api/instruments` is expected without a token; a 504 is not.
5. Confirm the same test from a machine that can reach the EC2 origin:

   ```sh
   curl -i http://EC2_ORIGIN_DNS_OR_IP:4200/api/public/status
   ```

   Do not proceed to CloudFront until the origin test works. If only the local test works, check the EC2 security group, network ACL, route table, host firewall, and Docker port mapping.

### Network access and port exposure

The compose file maps host ports 4200 (Nginx), 8081 (Spring Boot), and 5432 (PostgreSQL). For this architecture:

- Allow port **4200** from CloudFront origin-facing IP ranges, or preferably make an ALB the public origin and allow the EC2 target port only from the ALB security group.
- Do not allow PostgreSQL port **5432** from the public internet.
- Avoid public access to backend port **8081**. CloudFront should reach Nginx/ALB, and Nginx should reach Spring over Docker's private network. Restrict or remove the host mapping for 8081 when direct host access is no longer needed.
- If using the AWS-managed CloudFront origin-facing prefix list in a security group, select the prefix list for the correct AWS partition/region and account for its security-group rule quota. Verify the rule is attached to the security group actually used by the origin/ALB.

For CloudFront to use the EC2 Nginx origin on port 4200, set the origin's protocol to **HTTP only** (or configure TLS on an origin port and use HTTPS only). Viewer connections remain HTTPS to CloudFront; origin protocol is a separate setting.

## 2. Configure CloudFront origins

In the CloudFront distribution, configure two origins:

### Static origin

- Origin domain: the S3 **REST endpoint** for the bucket, not the S3 website endpoint, when using Origin Access Control (OAC).
- Create/attach an OAC using signed requests (recommended).
- Keep the bucket private and update its bucket policy to allow reads from this distribution through that OAC. Follow the AWS console's generated policy rather than making the bucket public.
- Use the default cache behavior for the static site. For a single-page Angular app, deep links such as `/login` must resolve to `/index.html`. Prefer a viewer-request rewrite that sends extensionless UI routes to `/index.html` while explicitly excluding `/api/*`. CloudFront custom error responses for S3 403/404 are another option, but can also mask API-origin 403/404 responses at distribution level; test API errors carefully if using them.

### API origin

- Origin domain: the ALB DNS name, or the stable public DNS name / Elastic IP of the EC2 host running the Nginx container.
- Origin port: **4200** if using the current Compose mapping, or the configured Nginx/ALB listener port.
- Origin protocol policy: HTTP only for the current plain-HTTP Nginx listener; HTTPS only if TLS is configured at the origin.
- Do not use the CloudFront distribution's own domain as the origin; that creates a routing loop.

## 3. Add the `/api/*` behavior

Create an **ordered cache behavior** for `/api/*` and place it above the default behavior:

- Origin: the API/EC2 (or ALB) origin, not S3.
- Viewer protocol policy: Redirect HTTP to HTTPS.
- Allowed HTTP methods: GET, HEAD, OPTIONS, PUT, POST, PATCH, DELETE (or the narrowest set required by the app; login and registration require POST).
- Cache policy: `CachingDisabled` while debugging and normally for authenticated/user-specific APIs unless a carefully designed cache policy is used.
- Origin request policy: forward `Authorization`, `Content-Type`, and other headers required by the API. A managed policy such as **AllViewerExceptHostHeader** is a straightforward starting point for a same-origin API; it forwards viewer headers/cookies/query strings except the Host header, which CloudFront sets for the origin. Do not forward or cache credentials in a way that stores user-specific responses.
- Ensure OPTIONS is allowed and handled if browser preflight requests are used. With same-origin `/api` requests, CORS usually is not needed for the browser-to-CloudFront hop.
- Do not set an origin path that adds a prefix. The app expects the request URI `/api/...` to reach Nginx unchanged; Nginx removes `/api/` when proxying to Spring.

Check behavior ordering carefully: `/api/*` must match before the default `*` behavior. CloudFront caches behavior and origin configuration; deployments can take several minutes to reach `Deployed` status.

## 4. Publish frontend updates and invalidate cache

From `GPU-ui/`, build the Angular production files with `ng build`, then upload the **contents** of the browser output directory, not the enclosing directories, to the S3 bucket root. In this repository the output is `GPU-ui/dist/GPU-ui/browser/`.

After upload, create a CloudFront invalidation for at least:

- `/index.html`
- `/` and, if necessary, `/*` to clear cached bundles during initial setup/debugging

Hashed JS/CSS bundles can generally remain cached; the newly uploaded `index.html` points to the new bundle names. Wait for the invalidation and distribution deployment to complete. Confirm the browser is loading the new frontend build, including the `[api-diagnostic]` console messages added by the frontend interceptor.

## 5. End-to-end verification

Run tests in this order:

1. On EC2: `curl -i http://127.0.0.1:4200/api/public/status`.
2. From outside EC2: `curl -i http://EC2_ORIGIN_DNS_OR_IP:4200/api/public/status` (or use the ALB URL/health check).
3. Through CloudFront: `curl -i https://YOUR_DISTRIBUTION_DOMAIN/api/public/status`.
4. Check the browser devtools Network tab and Console while loading `/login` and submitting a test login. The frontend diagnostic logs show API path, status, and elapsed time, not credentials or request bodies.

For the current distribution, the observed API behavior has returned `X-Cache: Error from cloudfront` and HTTP 504 after about 30 seconds for `/api/public/status`, `/api/instruments`, and `/api/auth/login`. That pattern means the problem is before successful Spring handling, most likely CloudFront's API origin connection/response, origin security-group path, wrong origin port/protocol, or wrong behavior target. Re-uploading S3 files cannot fix that API path.

## 6. Diagnose a 504

Use the first failed hop to narrow it down:

| Test/result | Likely issue | Where to inspect |
| --- | --- | --- |
| `127.0.0.1:4200` fails on EC2 | Compose, frontend container, proxy, backend, or DB startup | `docker compose ps`; `docker compose logs --tail=200 frontend backend postgres` |
| Local test works, external EC2/ALB test fails | Network ingress or origin listener | EC2/ALB security groups, NACL, route, host firewall, port mapping, ALB target health |
| External origin test works, CloudFront returns 504 | CloudFront origin/behavior configuration or CloudFront-to-origin network permission | `/api/*` behavior origin, port/protocol, origin-facing ingress, distribution status, CloudFront standard logs |
| CloudFront returns 403/404 quickly | Behavior, method, origin path, or application route | CloudFront behavior, S3/OAC policy, Nginx and Spring route logs |
| Nginx logs the request and a 5xx | The request reached EC2; inspect proxy/backend | `docker compose logs --tail=200 frontend backend` and Nginx access timing fields |

Nginx logs include upstream address/status and connection/response timing. Retrieve them on EC2 with:

```sh
docker compose logs --tail=200 frontend backend
```

If CloudFront returns a 504 but there is **no corresponding Nginx access entry**, the request did not reach the Nginx origin; focus on the CloudFront behavior, origin address/port/protocol, and network ingress. If Nginx logs `upstream_status=-` or an upstream connect error, Nginx could not connect to Spring. If Spring logs the request, use its request/status logs to investigate application/database delay. CloudFront's `X-Amz-Cf-Id` response header is useful when correlating with AWS support/logs.

## 7. Operational and security notes

- Keep production `.env` values secret; rotate any production credentials or keys that have been shared in source control, chats, or logs.
- Use a production-strength `JWT_SHARED_SECRET`, database credentials, least-privilege security groups, and backups for the Postgres volume.
- Do not use the compose development defaults in production. In particular, verify the DB password, JWT secret, and mail/provider keys are supplied from a secure secret store.
- Add TLS for the origin where required by your threat model; CloudFront HTTPS to viewers does not itself encrypt an HTTP connection from CloudFront to EC2.
- CloudFront/S3 distribution configuration is outside this repository. This guide describes the required AWS setup, but does not deploy or edit those AWS resources.
