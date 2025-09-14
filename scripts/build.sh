#!/bin/bash

# FastWeb构建脚本
# 用于构建和打包FastWeb应用

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 打印带颜色的消息
print_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查命令是否存在
check_command() {
    if ! command -v $1 &> /dev/null; then
        print_error "$1 命令不存在，请先安装"
        exit 1
    fi
}

# 项目根目录
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$PROJECT_ROOT"

print_info "开始构建FastWeb项目..."
print_info "项目根目录: $PROJECT_ROOT"

# 检查必要的命令
print_info "检查构建环境..."
check_command "java"
check_command "mvn"

# 显示Java版本
JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
print_info "Java版本: $JAVA_VERSION"

# 显示Maven版本
MVN_VERSION=$(mvn -version | head -n 1)
print_info "Maven版本: $MVN_VERSION"

# 清理旧的构建文件
print_info "清理旧的构建文件..."
mvn clean -q

# 编译项目
print_info "编译项目..."
if mvn compile -q; then
    print_info "编译成功"
else
    print_error "编译失败"
    exit 1
fi

# 运行测试（如果需要）
if [[ "${SKIP_TESTS:-false}" != "true" ]]; then
    print_info "运行测试..."
    if mvn test -q; then
        print_info "测试通过"
    else
        print_warn "测试失败，但继续构建"
    fi
else
    print_warn "跳过测试"
fi

# 打包项目
print_info "打包项目..."
if mvn package -DskipTests=true -q; then
    print_info "打包成功"
else
    print_error "打包失败"
    exit 1
fi

# 检查生成的JAR文件
JAR_FILE=$(find fastweb-server/fastweb-app/target -name "*.jar" ! -name "*sources.jar" ! -name "*javadoc.jar" | head -n 1)
if [[ -f "$JAR_FILE" ]]; then
    JAR_SIZE=$(ls -lh "$JAR_FILE" | awk '{print $5}')
    print_info "生成的JAR文件: $JAR_FILE (大小: $JAR_SIZE)"
else
    print_error "未找到生成的JAR文件"
    exit 1
fi

# 构建Docker镜像（可选）
if [[ "${BUILD_DOCKER:-false}" == "true" ]]; then
    check_command "docker"
    
    print_info "构建Docker镜像..."
    DOCKER_TAG="${DOCKER_TAG:-fastweb:latest}"
    
    if docker build -t "$DOCKER_TAG" .; then
        print_info "Docker镜像构建成功: $DOCKER_TAG"
        
        # 显示镜像信息
        docker images | grep fastweb | head -n 1
    else
        print_error "Docker镜像构建失败"
        exit 1
    fi
fi

# 生成构建报告
print_info "生成构建报告..."
BUILD_TIME=$(date '+%Y-%m-%d %H:%M:%S')
BUILD_REPORT="build-report.txt"

cat > "$BUILD_REPORT" << EOF
FastWeb构建报告
===============

构建时间: $BUILD_TIME
Java版本: $JAVA_VERSION
Maven版本: $MVN_VERSION
JAR文件: $JAR_FILE
JAR大小: $JAR_SIZE

构建状态: 成功
EOF

print_info "构建报告已生成: $BUILD_REPORT"

print_info "FastWeb项目构建完成！"
print_info ""
print_info "下一步操作:"
print_info "1. 本地运行: java -jar $JAR_FILE"
print_info "2. Docker运行: docker-compose up -d"
print_info "3. 访问应用: http://localhost:8080"
print_info "4. API文档: http://localhost:8080/doc.html"