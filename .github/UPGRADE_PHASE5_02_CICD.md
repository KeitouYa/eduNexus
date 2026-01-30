# Phase 5: Docker + CI/CD - Part 2: GitHub Actions 配置

> 本文档是 Phase 5 的第 2 部分，包含 GitHub Actions 工作流和部署配置

---

## 5.6 GitHub Actions 工作流

### .github/workflows/ci.yml

```yaml
name: CI Pipeline

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

env:
  REGISTRY: ghcr.io
  IMAGE_NAME: ${{ github.repository }}

jobs:
  # ============================================
  # 前端测试和构建
  # ============================================
  frontend:
    name: Frontend CI
    runs-on: ubuntu-latest
    defaults:
      run:
        working-directory: ./frontend

    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Setup Node.js
        uses: actions/setup-node@v4
        with:
          node-version: '20'
          cache: 'npm'
          cache-dependency-path: frontend/package-lock.json

      - name: Install dependencies
        run: npm ci

      - name: Run linter
        run: npm run lint

      - name: Run type check
        run: npx tsc --noEmit

      - name: Run tests
        run: npm run test --if-present

      - name: Build
        run: npm run build
        env:
          VITE_API_BASE_URL: /api

      - name: Upload build artifacts
        uses: actions/upload-artifact@v4
        with:
          name: frontend-dist
          path: frontend/dist
          retention-days: 7

  # ============================================
  # 后端测试和构建
  # ============================================
  backend:
    name: Backend CI
    runs-on: ubuntu-latest
    defaults:
      run:
        working-directory: ./EducationOnlineDemo

    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Setup Java
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: 'maven'

      - name: Run tests
        run: mvn test -B

      - name: Build JAR
        run: mvn package -DskipTests -B

      - name: Upload JAR artifact
        uses: actions/upload-artifact@v4
        with:
          name: backend-jar
          path: EducationOnlineDemo/target/*.jar
          retention-days: 7

  # ============================================
  # Docker 镜像构建
  # ============================================
  docker-build:
    name: Build Docker Images
    runs-on: ubuntu-latest
    needs: [frontend, backend]
    if: github.event_name == 'push' && github.ref == 'refs/heads/main'
    permissions:
      contents: read
      packages: write

    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up Docker Buildx
        uses: docker/setup-buildx-action@v3

      - name: Login to GitHub Container Registry
        uses: docker/login-action@v3
        with:
          registry: ${{ env.REGISTRY }}
          username: ${{ github.actor }}
          password: ${{ secrets.GITHUB_TOKEN }}

      - name: Extract metadata (Frontend)
        id: meta-frontend
        uses: docker/metadata-action@v5
        with:
          images: ${{ env.REGISTRY }}/${{ env.IMAGE_NAME }}-frontend
          tags: |
            type=sha,prefix=
            type=raw,value=latest

      - name: Build and push Frontend
        uses: docker/build-push-action@v5
        with:
          context: ./frontend
          push: true
          tags: ${{ steps.meta-frontend.outputs.tags }}
          labels: ${{ steps.meta-frontend.outputs.labels }}
          cache-from: type=gha
          cache-to: type=gha,mode=max
          build-args: |
            VITE_API_BASE_URL=/api

      - name: Extract metadata (Backend)
        id: meta-backend
        uses: docker/metadata-action@v5
        with:
          images: ${{ env.REGISTRY }}/${{ env.IMAGE_NAME }}-backend
          tags: |
            type=sha,prefix=
            type=raw,value=latest

      - name: Build and push Backend
        uses: docker/build-push-action@v5
        with:
          context: ./EducationOnlineDemo
          push: true
          tags: ${{ steps.meta-backend.outputs.tags }}
          labels: ${{ steps.meta-backend.outputs.labels }}
          cache-from: type=gha
          cache-to: type=gha,mode=max
```

---

## 5.7 部署工作流

### .github/workflows/deploy.yml

```yaml
name: Deploy to Production

on:
  workflow_dispatch:
    inputs:
      environment:
        description: 'Deployment environment'
        required: true
        default: 'production'
        type: choice
        options:
          - staging
          - production

env:
  REGISTRY: ghcr.io
  IMAGE_NAME: ${{ github.repository }}

jobs:
  deploy:
    name: Deploy to ${{ github.event.inputs.environment }}
    runs-on: ubuntu-latest
    environment: ${{ github.event.inputs.environment }}

    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Setup SSH
        uses: webfactory/ssh-agent@v0.8.0
        with:
          ssh-private-key: ${{ secrets.SSH_PRIVATE_KEY }}

      - name: Add host to known_hosts
        run: |
          mkdir -p ~/.ssh
          ssh-keyscan -H ${{ secrets.SERVER_HOST }} >> ~/.ssh/known_hosts

      - name: Create .env file
        run: |
          cat << EOF > .env
          MYSQL_ROOT_PASSWORD=${{ secrets.MYSQL_ROOT_PASSWORD }}
          MYSQL_DATABASE=${{ secrets.MYSQL_DATABASE }}
          MYSQL_USER=${{ secrets.MYSQL_USER }}
          MYSQL_PASSWORD=${{ secrets.MYSQL_PASSWORD }}
          JWT_SECRET=${{ secrets.JWT_SECRET }}
          AWS_ACCESS_KEY_ID=${{ secrets.AWS_ACCESS_KEY_ID }}
          AWS_SECRET_ACCESS_KEY=${{ secrets.AWS_SECRET_ACCESS_KEY }}
          AWS_REGION=${{ secrets.AWS_REGION }}
          S3_BUCKET_NAME=${{ secrets.S3_BUCKET_NAME }}
          SPRING_PROFILES_ACTIVE=prod
          VITE_API_BASE_URL=/api
          EOF

      - name: Copy files to server
        run: |
          scp -r docker-compose.yml .env ${{ secrets.SERVER_USER }}@${{ secrets.SERVER_HOST }}:~/edunexus/

      - name: Deploy on server
        run: |
          ssh ${{ secrets.SERVER_USER }}@${{ secrets.SERVER_HOST }} << 'ENDSSH'
            cd ~/edunexus

            # Login to GitHub Container Registry
            echo ${{ secrets.GITHUB_TOKEN }} | docker login ghcr.io -u ${{ github.actor }} --password-stdin

            # Pull latest images
            docker compose pull

            # Stop and remove old containers
            docker compose down

            # Start new containers
            docker compose up -d

            # Clean up old images
            docker image prune -f

            # Show status
            docker compose ps
          ENDSSH

      - name: Health check
        run: |
          sleep 30
          curl -f http://${{ secrets.SERVER_HOST }}/health || exit 1
          curl -f http://${{ secrets.SERVER_HOST }}/api/actuator/health || exit 1
```

---

## 5.8 环境变量配置

### .env.example (项目根目录)

```env
# MySQL
MYSQL_ROOT_PASSWORD=your_root_password
MYSQL_DATABASE=education
MYSQL_USER=edu_user
MYSQL_PASSWORD=your_password

# JWT
JWT_SECRET=your_jwt_secret_key_at_least_32_characters

# AWS S3
AWS_ACCESS_KEY_ID=your_aws_access_key
AWS_SECRET_ACCESS_KEY=your_aws_secret_key
AWS_REGION=ap-northeast-1
S3_BUCKET_NAME=edunexus-files

# Spring
SPRING_PROFILES_ACTIVE=prod

# Frontend
VITE_API_BASE_URL=/api
```

### GitHub Secrets 配置清单

| Secret 名称 | 说明 |
|-------------|------|
| `SERVER_HOST` | 部署服务器 IP/域名 |
| `SERVER_USER` | SSH 用户名 |
| `SSH_PRIVATE_KEY` | SSH 私钥 |
| `MYSQL_ROOT_PASSWORD` | MySQL root 密码 |
| `MYSQL_DATABASE` | 数据库名 |
| `MYSQL_USER` | 数据库用户 |
| `MYSQL_PASSWORD` | 数据库密码 |
| `JWT_SECRET` | JWT 签名密钥 |
| `AWS_ACCESS_KEY_ID` | AWS 访问密钥 |
| `AWS_SECRET_ACCESS_KEY` | AWS 秘密密钥 |
| `AWS_REGION` | AWS 区域 |
| `S3_BUCKET_NAME` | S3 存储桶名 |

---

## 5.9 验收标准

| 序号 | 验收项 | 验收方法 | 预期结果 |
|------|--------|----------|----------|
| 1 | 前端镜像构建 | `docker build frontend/` | 成功构建，无错误 |
| 2 | 后端镜像构建 | `docker build EducationOnlineDemo/` | 成功构建，无错误 |
| 3 | Compose 启动 | `docker compose up -d` | 所有服务启动成功 |
| 4 | 健康检查 | 访问 /health 端点 | 返回 200 |
| 5 | CI 流水线 | Push 代码触发 | 测试和构建通过 |
| 6 | CD 部署 | 手动触发部署 | 服务成功更新 |
| 7 | 容器日志 | `docker compose logs` | 无错误日志 |

---

## 5.10 测试验证步骤

```bash
# 1. 本地构建测试
cd eduNexus

# 构建前端镜像
docker build -t edunexus-frontend:test ./frontend

# 构建后端镜像
docker build -t edunexus-backend:test ./EducationOnlineDemo

# 2. 使用 Docker Compose 启动
cp .env.example .env
# 编辑 .env 填入实际配置

docker compose up -d

# 3. 检查服务状态
docker compose ps
docker compose logs -f

# 4. 验证服务
curl http://localhost/health           # 前端健康检查
curl http://localhost:8080/actuator/health  # 后端健康检查

# 5. 停止服务
docker compose down

# 6. 清理
docker compose down -v  # 包括删除数据卷
docker system prune -f
```

---

## 5.11 预计文件变更

```
新增文件:
├── frontend/
│   ├── Dockerfile
│   └── nginx.conf
├── EducationOnlineDemo/
│   └── Dockerfile
├── docker-compose.yml
├── docker-compose.dev.yml
├── .env.example
├── .dockerignore
└── .github/
    └── workflows/
        ├── ci.yml
        └── deploy.yml
```

### .dockerignore (项目根目录)

```
# Git
.git
.gitignore

# Node
**/node_modules
**/.npm

# Build outputs
**/dist
**/build
**/target

# IDE
.idea
.vscode
*.iml

# Logs
*.log

# Environment
.env
.env.local
.env.*.local

# OS
.DS_Store
Thumbs.db
```

---

## 5.12 常见问题排查

| 问题 | 可能原因 | 解决方案 |
|------|----------|----------|
| 镜像构建失败 | 依赖下载超时 | 配置镜像源或使用代理 |
| 容器启动失败 | 端口被占用 | 检查端口占用，修改映射 |
| 数据库连接失败 | 网络配置错误 | 确保使用 Docker 网络名 |
| 健康检查失败 | 服务启动慢 | 增加 start_period 时间 |
| CI 构建慢 | 缓存未命中 | 检查缓存配置 |
| 部署失败 | SSH 连接问题 | 检查密钥和 known_hosts |

---

**返回**: [Phase 5 Docker 配置](./UPGRADE_PHASE5_01_DOCKER.md)
