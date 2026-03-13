#!/bin/bash

# MinIO Client (mc) 安装和配置脚本

echo "======================================"
echo "MinIO Client (mc) 安装和配置"
echo "======================================"
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 检测操作系统
OS="$(uname -s)"
case "$OS" in
    Darwin)
        OS_NAME="macOS"
        ;;
    Linux)
        OS_NAME="Linux"
        ;;
    MINGW*|CYGWIN*|MSYS*)
        OS_NAME="Windows"
        ;;
    *)
        echo -e "${RED}不支持的操作系统：$OS${NC}"
        exit 1
        ;;
esac

echo "检测到操作系统：${GREEN}$OS_NAME${NC}"
echo ""

# 检查是否已安装 mc
if command -v mc &> /dev/null; then
    echo -e "${GREEN}✓ mc 已安装${NC}"
    mc --version
    echo ""
else
    echo -e "${YELLOW}⚠ mc 未安装${NC}"
    echo ""
    
    # 安装 mc
    echo "开始安装 mc..."
    
    case "$OS_NAME" in
        macOS)
            echo "使用 Homebrew 安装..."
            if command -v brew &> /dev/null; then
                brew install minio/stable/minio-client
            else
                echo -e "${RED}错误：Homebrew 未安装${NC}"
                echo "请先安装 Homebrew: /bin/bash -c \"\$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)\""
                exit 1
            fi
            ;;
        
        Linux)
            echo "下载 Linux 版本..."
            wget -q https://dl.min.io/client/mc/release/linux-amd64/mc -O /tmp/mc
            if [ $? -eq 0 ]; then
                chmod +x /tmp/mc
                sudo mv /tmp/mc /usr/local/bin/mc
                echo -e "${GREEN}✓ mc 安装成功${NC}"
            else
                echo -e "${RED}✗ 下载失败${NC}"
                exit 1
            fi
            ;;
        
        Windows)
            echo -e "${YELLOW}Windows 用户请手动下载:${NC}"
            echo "https://dl.min.io/client/mc/release/windows-amd64/mc.exe"
            echo ""
            echo "下载后移动到系统路径 (如 C:\\Windows\\System32\\)"
            exit 1
            ;;
    esac
fi

echo ""
echo "======================================"
echo "配置 MinIO 别名"
echo "======================================"
echo ""

# 默认配置
DEFAULT_ENDPOINT="http://localhost:9000"
DEFAULT_ADMIN_USER="admin"
DEFAULT_ADMIN_PASS="12345678"

echo "MinIO 连接信息:"
echo "端点：$DEFAULT_ENDPOINT"
echo "管理员：$DEFAULT_ADMIN_USER"
echo ""

# 检查是否已配置
if mc alias list | grep -q "myminio"; then
    echo -e "${GREEN}✓ myminio 别名已配置${NC}"
    echo ""
    
    # 询问是否重新配置
    read -p "是否重新配置？(y/n): " RECONFIG
    if [ "$RECONFIG" != "y" ] && [ "$RECONFIG" != "Y" ]; then
        echo "使用现有配置"
    else
        mc alias remove myminio
        mc alias set myminio $DEFAULT_ENDPOINT $DEFAULT_ADMIN_USER $DEFAULT_ADMIN_PASS
        echo -e "${GREEN}✓ 别名配置已更新${NC}"
    fi
else
    echo -e "${YELLOW}配置 myminio 别名...${NC}"
    mc alias set myminio $DEFAULT_ENDPOINT $DEFAULT_ADMIN_USER $DEFAULT_ADMIN_PASS
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ 别名配置成功${NC}"
    else
        echo -e "${RED}✗ 别名配置失败${NC}"
        exit 1
    fi
fi

echo ""
echo "======================================"
echo "测试连接"
echo "======================================"
echo ""

echo "测试 MinIO 连接..."
mc admin info myminio > /dev/null 2>&1

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ MinIO 连接成功${NC}"
    echo ""
    
    # 显示 MinIO 信息
    mc admin info myminio | head -10
else
    echo -e "${RED}✗ MinIO 连接失败${NC}"
    echo ""
    echo "可能原因:"
    echo "1. MinIO 服务未启动"
    echo "2. 端点地址错误"
    echo "3. 用户名或密码错误"
    echo ""
    echo "请检查 MinIO 服务状态:"
    echo "  docker ps | grep minio"
    echo ""
    exit 1
fi

echo ""
echo "======================================"
echo "安装完成"
echo "======================================"
echo ""

echo -e "${GREEN}✓ MinIO Client 安装和配置完成${NC}"
echo ""
echo "常用命令:"
echo "  mc --help                    # 查看帮助"
echo "  mc admin user list myminio   # 列出用户"
echo "  mc admin policy list myminio # 列出策略"
echo "  mc ls myminio                # 列出桶"
echo ""
echo "下一步:"
echo "1. 启动应用：mvn spring-boot:run"
echo "2. 测试用户管理 API:"
echo "   curl -X POST \"http://localhost:8567/api/s3/user/create?userName=testuser\""
echo ""
echo -e "${YELLOW}提示:${NC}"
echo "如需修改配置，请编辑："
echo "  ~/.mc/config.json"
echo "或使用命令:"
echo "  mc alias set myminio http://your-minio:9000 username password"
echo ""
