#!/bin/bash

# FastWeb部署脚本
# 用于部署FastWeb应用到不同环境

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

print_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

print_step() {
    echo -e "${BLUE}[STEP]${NC} $1"
}

# 检查命令是否存在
check_command() {
    if ! command -v $1 &> /dev/null; then
        print_error "$1 命令不存在，请先安装"
        exit 1
    fi
}

# 等待服务启动
wait_for_service() {
    local service_name=$1
    local health_url=$2
    local max_attempts=${3:-30}
    local attempt=1
    
    print_info "等待 $service_name 服务启动..."
    
    while [ $attempt -le $max_attempts ]; do
        if curl -f -s "$health_url" > /dev/null 2>&1; then
            print_info "$service_name 服务已启动"
            return 0
        fi
        
        print_info "等待 $service_name 启动... ($attempt/$max_attempts)"
        sleep 5
        ((attempt++))
    done
    
    print_error "$service_name 服务启动超时"
    return 1
}

# 显示帮助信息
show_help() {
    cat << EOF
FastWeb部署脚本

用法: $0 [OPTIONS] COMMAND

命令:
  dev         开发环境部署
  prod        生产环境部署
  stop        停止服务
  restart     重启服务
  status      查看服务状态
  logs        查看服务日志
  clean       清理环境

选项:
  -h, --help     显示帮助信息
  -e, --env      指定环境 (dev/prod)
  -d, --detach   后台运行

示例:
  $0 dev                 # 部署到开发环境
  $0 prod --detach       # 后台部署到生产环境
  $0 restart             # 重启服务
  $0 logs fastweb-app    # 查看应用日志
EOF
}

# 项目根目录
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$PROJECT_ROOT"

# 解析命令行参数
ENVIRONMENT=""
DETACH_MODE=""
COMMAND=""

while [[ $# -gt 0 ]]; do
    case $1 in
        -h|--help)
            show_help
            exit 0
            ;;
        -e|--env)
            ENVIRONMENT="$2"
            shift 2
            ;;
        -d|--detach)
            DETACH_MODE="-d"
            shift
            ;;
        dev|prod|stop|restart|status|logs|clean)
            COMMAND="$1"
            shift
            ;;
        *)
            print_error "未知参数: $1"
            show_help
            exit 1
            ;;
    esac
done

if [[ -z "$COMMAND" ]]; then
    print_error "请指定命令"
    show_help
    exit 1
fi

# 检查必要的命令
check_command "docker"
check_command "docker-compose"

# 执行命令
case $COMMAND in
    dev)
        print_step "部署到开发环境"
        ENVIRONMENT="dev"
        
        # 检查是否需要构建
        if [[ ! -f "fastweb-server/fastweb-app/target/fastweb-app-1.0.0.jar" ]]; then
            print_info "JAR文件不存在，开始构建..."
            ./scripts/build.sh
        fi
        
        # 设置开发环境变量
        export SPRING_PROFILES_ACTIVE=dev
        
        # 启动服务
        print_info "启动开发环境服务..."
        docker-compose up $DETACH_MODE
        
        if [[ -n "$DETACH_MODE" ]]; then
            # 等待服务启动
            sleep 10
            wait_for_service "FastWeb应用" "http://localhost:8080/actuator/health"
            
            print_info "开发环境部署完成！"
            print_info "应用地址: http://localhost:8080"
            print_info "API文档: http://localhost:8080/doc.html"
            print_info "MinIO控制台: http://localhost:9001"
        fi
        ;;
        
    prod)
        print_step "部署到生产环境"
        ENVIRONMENT="prod"
        
        # 检查JAR文件
        if [[ ! -f "fastweb-server/fastweb-app/target/fastweb-app-1.0.0.jar" ]]; then
            print_error "生产环境JAR文件不存在，请先构建项目"
            exit 1
        fi
        
        # 设置生产环境变量
        export SPRING_PROFILES_ACTIVE=prod
        
        # 启动服务
        print_info "启动生产环境服务..."
        docker-compose -f docker-compose.yml up $DETACH_MODE
        
        if [[ -n "$DETACH_MODE" ]]; then
            # 等待服务启动
            sleep 15
            wait_for_service "FastWeb应用" "http://localhost:8080/actuator/health"
            
            print_info "生产环境部署完成！"
            print_info "应用地址: http://localhost:8080"
        fi
        ;;
        
    stop)
        print_step "停止服务"
        docker-compose down
        print_info "服务已停止"
        ;;
        
    restart)
        print_step "重启服务"
        docker-compose restart
        
        # 等待应用重启
        sleep 10
        wait_for_service "FastWeb应用" "http://localhost:8080/actuator/health"
        print_info "服务已重启"
        ;;
        
    status)
        print_step "查看服务状态"
        docker-compose ps
        
        print_info ""
        print_info "服务健康检查:"
        
        # 检查各服务状态
        services=("fastweb-app:8080" "mysql:3306" "redis:6379" "minio:9000")
        for service in "${services[@]}"; do
            name=${service%:*}
            port=${service#*:}
            if nc -z localhost $port 2>/dev/null; then
                print_info "✓ $name 服务正常 (端口 $port)"
            else
                print_error "✗ $name 服务异常 (端口 $port)"
            fi
        done
        ;;
        
    logs)
        SERVICE_NAME=${1:-fastweb-app}
        print_step "查看 $SERVICE_NAME 服务日志"
        docker-compose logs -f --tail=100 $SERVICE_NAME
        ;;
        
    clean)
        print_step "清理环境"
        print_warn "这将删除所有容器、镜像和数据卷，是否继续？(y/N)"
        read -r response
        
        if [[ "$response" =~ ^[Yy]$ ]]; then
            # 停止并删除容器
            docker-compose down -v --remove-orphans
            
            # 删除镜像
            docker rmi fastweb:latest 2>/dev/null || true
            
            # 删除未使用的数据卷
            docker volume prune -f
            
            print_info "环境清理完成"
        else
            print_info "取消清理操作"
        fi
        ;;
        
    *)
        print_error "未知命令: $COMMAND"
        show_help
        exit 1
        ;;
esac