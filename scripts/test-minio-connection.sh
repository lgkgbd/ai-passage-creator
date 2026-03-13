#!/bin/bash

# MinIO 连接测试脚本

echo "======================================"
echo "MinIO 连接测试"
echo "======================================"
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# API 基础 URL
API_BASE="http://localhost:8567/api/s3"

# 测试函数
test_api() {
    local name=$1
    local method=$2
    local url=$3
    local data=$4
    
    echo -n "测试：$name ... "
    
    if [ "$method" == "GET" ]; then
        response=$(curl -s -w "\n%{http_code}" "$url")
    elif [ "$method" == "POST" ]; then
        response=$(curl -s -w "\n%{http_code}" -X POST "$url" $data)
    elif [ "$method" == "DELETE" ]; then
        response=$(curl -s -w "\n%{http_code}" -X DELETE "$url")
    fi
    
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | head -n -1)
    
    if [ "$http_code" == "200" ]; then
        echo -e "${GREEN}✓ 成功${NC}"
        return 0
    else
        echo -e "${RED}✗ 失败 (HTTP $http_code)${NC}"
        echo "响应：$body"
        return 1
    fi
}

# 检查应用是否运行
echo "检查应用状态..."
if ! curl -s http://localhost:8567/api/health/ > /dev/null 2>&1; then
    echo -e "${RED}✗ 应用未运行，请先启动应用${NC}"
    exit 1
fi
echo -e "${GREEN}✓ 应用运行正常${NC}"
echo ""

# 生成测试桶名
TEST_BUCKET="test-bucket-$(date +%s)"
echo "测试桶名称：$TEST_BUCKET"
echo ""

# 测试列表
echo "======================================"
echo "开始测试"
echo "======================================"
echo ""

# 1. 创建桶
test_api "创建桶" "POST" "$API_BASE/bucket/create?bucketName=$TEST_BUCKET"
if [ $? -ne 0 ]; then
    echo -e "${RED}✗ 桶创建失败，后续测试跳过${NC}"
    exit 1
fi

# 2. 列出桶
test_api "列出所有桶" "GET" "$API_BASE/bucket/list"

# 3. 获取桶信息
test_api "获取桶信息" "GET" "$API_BASE/bucket/info?bucketName=$TEST_BUCKET"

# 4. 创建测试文件
TEST_FILE="/tmp/test-$(date +%s).txt"
echo "测试内容" > "$TEST_FILE"

# 5. 上传对象
test_api "上传对象" "POST" "$API_BASE/object/upload?bucketName=$TEST_BUCKET&objectName=test.txt" \
    "-F \"file=@$TEST_FILE\""

# 6. 列出对象
test_api "列出对象" "GET" "$API_BASE/object/list?bucketName=$TEST_BUCKET"

# 7. 获取对象信息
test_api "获取对象信息" "GET" "$API_BASE/object/info?bucketName=$TEST_BUCKET&objectName=test.txt"

# 8. 获取对象 URL
test_api "获取对象 URL" "GET" "$API_BASE/object/url?bucketName=$TEST_BUCKET&objectName=test.txt"

# 9. 下载对象
DOWNLOAD_FILE="/tmp/downloaded-$(date +%s).txt"
test_api "下载对象" "GET" "$API_BASE/object/download?bucketName=$TEST_BUCKET&objectName=test.txt&downloadPath=$DOWNLOAD_FILE"

# 验证下载内容
if [ -f "$DOWNLOAD_FILE" ]; then
    echo -n "验证下载内容 ... "
    if diff -q "$TEST_FILE" "$DOWNLOAD_FILE" > /dev/null 2>&1; then
        echo -e "${GREEN}✓ 内容一致${NC}"
    else
        echo -e "${RED}✗ 内容不一致${NC}"
    fi
    rm -f "$DOWNLOAD_FILE"
fi

# 10. 删除对象
test_api "删除对象" "DELETE" "$API_BASE/object/delete?bucketName=$TEST_BUCKET&objectName=test.txt"

# 11. 删除桶
test_api "删除桶" "DELETE" "$API_BASE/bucket/delete?bucketName=$TEST_BUCKET"

# 清理测试文件
rm -f "$TEST_FILE"

echo ""
echo "======================================"
echo "测试完成"
echo "======================================"
echo ""

# 统计结果
echo -e "${YELLOW}提示:${NC}"
echo "1. 如果所有测试通过，说明 MinIO 连接配置正确"
echo "2. 如果有测试失败，请查看 TROUBLESHOOTING_UNKNOWN_HOST.md 文档"
echo "3. 确保 MinIO 服务已启动：docker-compose -f docker-compose-minio.yml ps"
echo ""
