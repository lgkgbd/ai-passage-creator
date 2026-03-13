#!/bin/bash

# MinIO 快速配置脚本

echo "======================================"
echo "MinIO 快速配置脚本"
echo "======================================"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 默认配置
DEFAULT_ENDPOINT="http://localhost:9000"
DEFAULT_ACCESS_KEY="minioadmin"
DEFAULT_SECRET_KEY="minioadmin"
DEFAULT_REGION="us-east-1"
DEFAULT_BUCKET="default"

echo ""
echo "请配置 MinIO 参数 (直接回车使用默认值):"
echo ""

# 读取用户输入
read -p "MinIO 端点 [$DEFAULT_ENDPOINT]: " ENDPOINT
ENDPOINT=${ENDPOINT:-$DEFAULT_ENDPOINT}

read -p "访问密钥 (用户名) [$DEFAULT_ACCESS_KEY]: " ACCESS_KEY
ACCESS_KEY=${ACCESS_KEY:-$DEFAULT_ACCESS_KEY}

read -p "密钥 (密码) [$DEFAULT_SECRET_KEY]: " SECRET_KEY
SECRET_KEY=${SECRET_KEY:-$DEFAULT_SECRET_KEY}

read -p "区域 [$DEFAULT_REGION]: " REGION
REGION=${REGION:-$DEFAULT_REGION}

read -p "默认桶名称 [$DEFAULT_BUCKET]: " BUCKET
BUCKET=${BUCKET:-$DEFAULT_BUCKET}

echo ""
echo "======================================"
echo "配置信息:"
echo "======================================"
echo "端点：$ENDPOINT"
echo "访问密钥：$ACCESS_KEY"
echo "区域：$REGION"
echo "默认桶名称：$BUCKET"
echo "======================================"
echo ""

# 询问是否继续
read -p "是否继续配置？(y/n): " CONFIRM
if [ "$CONFIRM" != "y" ] && [ "$CONFIRM" != "Y" ]; then
    echo "配置已取消"
    exit 0
fi

# 备份原配置文件
CONFIG_FILE="src/main/resources/application.yml"
if [ -f "$CONFIG_FILE" ]; then
    cp "$CONFIG_FILE" "${CONFIG_FILE}.bak.$(date +%Y%m%d%H%M%S)"
    echo -e "${YELLOW}已备份原配置文件${NC}"
fi

# 更新配置文件
echo ""
echo "正在更新配置文件..."

# 检查是否存在 minio 配置段
if grep -q "^minio:" "$CONFIG_FILE"; then
    # 更新现有配置
    sed -i.bak "s|endpoint:.*|endpoint: $ENDPOINT|g" "$CONFIG_FILE"
    sed -i.bak "s|accessKey:.*|accessKey: $ACCESS_KEY|g" "$CONFIG_FILE"
    sed -i.bak "s|secretKey:.*|secretKey: $SECRET_KEY|g" "$CONFIG_FILE"
    sed -i.bak "s|region:.*|region: $REGION|g" "$CONFIG_FILE"
    sed -i.bak "s|bucket:.*|bucket: $BUCKET|g" "$CONFIG_FILE"
    rm -f "${CONFIG_FILE}.bak"
    echo -e "${GREEN}✓ 配置已更新${NC}"
else
    # 添加新的配置段
    cat >> "$CONFIG_FILE" << EOF

# MinIO (S3 兼容) 配置
minio:
  endpoint: $ENDPOINT
  accessKey: $ACCESS_KEY
  secretKey: $SECRET_KEY
  region: $REGION
  bucket: $BUCKET
EOF
    echo -e "${GREEN}✓ 已添加 MinIO 配置${NC}"
fi

echo ""
echo "======================================"
echo "配置完成!"
echo "======================================"
echo ""
echo "下一步:"
echo "1. 启动 MinIO 服务器 (如果还未启动)"
echo "   docker run -d -p 9000:9000 -p 9001:9001 \\"
echo "     -e MINIO_ROOT_USER=$ACCESS_KEY \\"
echo "     -e MINIO_ROOT_PASSWORD=$SECRET_KEY \\"
echo "     --name minio minio/minio server /data --console-address \":9001\""
echo ""
echo "2. 访问 MinIO 控制台"
echo "   $ENDPOINT 的管理界面通常在: ${ENDPOINT/9000/9001}"
echo ""
echo "3. 启动应用"
echo "   mvn spring-boot:run"
echo ""
echo "4. 测试配置"
echo "   curl -X POST \"http://localhost:8567/api/s3/bucket/create?bucketName=$BUCKET\""
echo ""
echo -e "${YELLOW}提示：生产环境请使用环境变量或配置中心管理敏感信息${NC}"
echo ""
